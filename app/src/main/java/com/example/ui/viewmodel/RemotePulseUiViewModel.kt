package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseAiCareerEngine
import com.example.data.JobMatchingEngine
import com.example.data.RemotePulseRepository
import com.example.data.UiPlaceholderCatalog
import com.example.model.ApplicationStatus
import com.example.model.BaseResumeDoc
import com.example.model.CandidateProfileUi
import com.example.model.CustomizerModalUiState
import com.example.model.ExperienceLevel
import com.example.model.InterviewRoundDoc
import com.example.model.JobApplicationDoc
import com.example.model.MatchTierOption
import com.example.model.OnboardingStage
import com.example.model.OutcomeDialogUiState
import com.example.model.RemoteJobUi
import com.example.model.RemotePulseTab
import com.example.model.RemotePulseUiState
import com.example.model.RoleCategoryOption
import com.example.model.TrackedApplicationUi
import com.example.model.TrackedRoundUi
import com.example.model.UserProfileDoc
import com.example.network.RemoteJobFeedService
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "RemotePulseVM"

class RemotePulseUiViewModel(
    private val repository: RemotePulseRepository,
    private val aiEngine: FirebaseAiCareerEngine,
    private val jobFeedService: RemoteJobFeedService,
    private val currentUserId: String,
    private val userDisplayName: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemotePulseUiState())
    val uiState: StateFlow<RemotePulseUiState> = _uiState.asStateFlow()

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 12)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private val rawFeedJobs = MutableStateFlow<List<RemoteJobUi>>(UiPlaceholderCatalog.curatedRemoteCatalog)
    private val extractingAppIds = MutableStateFlow<Set<String>>(emptySet())
    private val selectedRoundsByApp = MutableStateFlow<Map<String, Int>>(emptyMap())

    private var autoDismissExecuted = false
    private var onboardingInitialized = false

    init {
        bootstrapWorkspace()
        observeCloudState()
        refreshRemoteJobs(showToast = false)
    }

    private fun bootstrapWorkspace() {
        viewModelScope.launch {
            val res = repository.ensureUserProfile(currentUserId, userDisplayName)
            res.onFailure { err ->
                _uiState.update { it.copy(errorBanner = err.localizedMessage ?: "Failed to load user workspace.") }
            }
        }
    }

    private fun observeCloudState() {
        viewModelScope.launch {
            combine(
                repository.observeUserProfile(currentUserId),
                repository.observeResumes(currentUserId),
                repository.observeApplications(currentUserId),
                rawFeedJobs,
                extractingAppIds
            ) { profileDoc, resumes, apps, feedJobs, extractingIds ->
                buildDerivedState(profileDoc, resumes, apps, feedJobs, extractingIds)
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing cloud workspace", root)
                _uiState.update {
                    it.copy(
                        isInitialLoading = false,
                        errorBanner = root.message ?: "Unable to sync workspace data."
                    )
                }
            }.collect { derived ->
                _uiState.update { derived }
            }
        }
    }

    private fun buildDerivedState(
        profileDoc: UserProfileDoc?,
        resumes: List<BaseResumeDoc>,
        apps: List<JobApplicationDoc>,
        feedJobs: List<RemoteJobUi>,
        extractingIds: Set<String>
    ): RemotePulseUiState {
        val current = _uiState.value
        val primaryResume = resumes.firstOrNull { it.primaryResume } ?: resumes.firstOrNull()
        val resumeText = primaryResume?.rawText.orEmpty()
        val resumeSkills = primaryResume?.extractedSkills?.ifEmpty {
            JobMatchingEngine.extractSkills(resumeText)
        } ?: emptyList()

        val targetRoles = profileDoc?.targetRoles ?: emptyList()
        val extraSkillsList = profileDoc?.versatilityTags ?: emptyList()
        val extraNotes = profileDoc?.technicalVersatility.orEmpty()
        val retentionDays = (profileDoc?.retentionDays ?: 30L).toInt().coerceIn(1, 365)
        val autoPurge = profileDoc?.autoDeleteOld == true
        val dailyTarget = (profileDoc?.dailyGoal ?: 5L).toInt().coerceIn(1, 50)

        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val appliedToday = apps.count { it.appliedDateKey == todayKey }

        val displayName = profileDoc?.workspaceName?.takeIf { it.isNotBlank() }
            ?: userDisplayName?.takeIf { it.isNotBlank() }
            ?: "Candidate"
        val initials = displayName.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifBlank { "RP" }

        val lowDemand = JobMatchingEngine.hasLowDemandingSkills(resumeSkills, extraSkillsList)
        val expLevel = ExperienceLevel.fromRaw(primaryResume?.experienceLevel ?: profileDoc?.preferredExperienceLevel)

        val rankedJobs = JobMatchingEngine.rankJobs(
            rawJobs = feedJobs,
            targetRoles = targetRoles,
            resumeText = resumeText,
            resumeSkills = resumeSkills,
            extraSkills = extraSkillsList
        )

        val nowMs = System.currentTimeMillis()
        val roundSelectionSnapshot = selectedRoundsByApp.value
        val trackedUi = apps.map { doc ->
            val daysAgo = if (doc.appliedAtEpochMs > 0L) {
                ((nowMs - doc.appliedAtEpochMs) / 86_400_000L).toInt().coerceAtLeast(0)
            } else 0

            val roundsUi = doc.rounds.mapIndexed { idx, r ->
                TrackedRoundUi(
                    title = r.title.ifBlank { "Round ${idx + 1}" },
                    status = r.status,
                    order = r.roundOrder.toInt().takeIf { it > 0 } ?: (idx + 1),
                    done = r.done || r.status == "COMPLETED" || r.status == "PASSED",
                    insightTip = r.insightTip.ifBlank { aiEngine.genericTipForStage(r.title) },
                    notes = r.notes
                )
            }

            val defaultSelected = roundsUi.indexOfFirst { !it.done }.let { if (it >= 0) it else roundsUi.lastIndex.coerceAtLeast(0) }
            val chosenIndex = (roundSelectionSnapshot[doc.id] ?: defaultSelected).coerceIn(0, roundsUi.lastIndex.coerceAtLeast(0))

            val mappedStatus = when (doc.outcomeStatus) {
                "PASSED" -> ApplicationStatus.PASSED
                "REJECTED" -> ApplicationStatus.REJECTED
                else -> when (doc.activeRoundStatus) {
                    "START_ASSESSMENT" -> ApplicationStatus.START_ASSESSMENT
                    "COMPLETED" -> ApplicationStatus.COMPLETED
                    "PASSED" -> ApplicationStatus.PASSED
                    "REJECTED" -> ApplicationStatus.REJECTED
                    else -> ApplicationStatus.IN_PROGRESS
                }
            }

            TrackedApplicationUi(
                id = doc.id,
                company = doc.companyName,
                role = doc.jobTitle,
                url = doc.jobUrl,
                status = mappedStatus,
                appliedDaysAgo = daysAgo,
                appliedDateKey = doc.appliedDateKey,
                extractionType = if (doc.roundTitlesExtracted) "Company Loop Extracted" else "Sequential Rounds",
                roundTitlesExtracted = doc.roundTitlesExtracted,
                totalCompanyRounds = doc.totalCompanyRounds.toInt().coerceAtLeast(roundsUi.size),
                rounds = roundsUi,
                selectedRoundIndex = chosenIndex,
                tailoredSummaryUsed = if (doc.tailoredResumeId.isNotBlank()) "Custom CV saved & attached" else "Standard submission",
                outcomeStatus = doc.outcomeStatus,
                outcomeFeedback = doc.outcomeFeedback,
                failedRoundTitle = doc.failedRoundTitle,
                isExtractingLoop = doc.id in extractingIds
            )
        }

        // Auto-dismiss stale applications when configured
        if (autoPurge && !autoDismissExecuted && trackedUi.isNotEmpty()) {
            val staleIds = trackedUi.filter { it.appliedDaysAgo > retentionDays }.map { it.id }
            if (staleIds.isNotEmpty()) {
                autoDismissExecuted = true
                viewModelScope.launch {
                    repository.dismissStaleApplications(currentUserId, staleIds)
                        .onSuccess { removed ->
                            if (removed > 0) {
                                _toastMessages.tryEmit("Auto-dismissed $removed application(s) older than $retentionDays days.")
                            }
                        }
                }
            } else {
                autoDismissExecuted = true
            }
        }

        // Determine initial onboarding step once profile doc loads
        val nextOnboardingStage = if (!onboardingInitialized && profileDoc != null) {
            onboardingInitialized = true
            when {
                !profileDoc.onboardingCompleted -> OnboardingStage.TARGET_ROLES
                primaryResume == null && extraSkillsList.isEmpty() -> OnboardingStage.RESUME_AND_EXTRA_SKILLS
                else -> OnboardingStage.NONE
            }
        } else {
            current.onboardingStage
        }

        val profileUi = CandidateProfileUi(
            name = displayName,
            initials = initials,
            headline = buildString {
                append(expLevel.label)
                if (targetRoles.isNotEmpty()) {
                    append(" • ")
                    append(targetRoles.take(2).joinToString(" / "))
                } else {
                    append(" • Remote Explorer")
                }
            },
            targetRoles = targetRoles,
            onboardingCompleted = profileDoc?.onboardingCompleted == true,
            baseResumeId = primaryResume?.id.orEmpty(),
            resumeFileName = primaryResume?.fileName ?: "Not uploaded",
            resumeText = resumeText,
            extractedSkills = resumeSkills,
            experienceLevel = expLevel,
            versatilityTags = extraSkillsList.joinToString(", "),
            versatilityNotes = extraNotes,
            dailyTarget = dailyTarget,
            appliedTodayCount = appliedToday,
            retentionDays = retentionDays,
            autoPurgeOnLoad = autoPurge,
            hasLowDemandingSkills = lowDemand
        )

        return current.copy(
            isInitialLoading = false,
            onboardingStage = nextOnboardingStage,
            profile = profileUi,
            jobs = rankedJobs,
            trackedApps = trackedUi
        )
    }

    // =====================================================================
    // Step 2 & 3: Onboarding Flow (Target Roles -> Resume + Extra Skills)
    // =====================================================================

    fun submitTargetRolesOnboarding(selectedRoles: List<String>) {
        viewModelScope.launch {
            repository.saveTargetRoles(currentUserId, selectedRoles)
            _uiState.update { it.copy(onboardingStage = OnboardingStage.RESUME_AND_EXTRA_SKILLS) }
        }
    }

    fun skipTargetRolesOnboarding() {
        viewModelScope.launch {
            repository.saveTargetRoles(currentUserId, emptyList())
            _uiState.update { it.copy(onboardingStage = OnboardingStage.RESUME_AND_EXTRA_SKILLS) }
            _toastMessages.tryEmit("Target roles skipped — you can customize them anytime.")
        }
    }

    fun completeResumeAndExtraSkillsOnboarding(
        resumeText: String,
        fileName: String,
        extraSkillsCsv: String,
        extraNotes: String
    ) {
        viewModelScope.launch {
            val skillsList = JobMatchingEngine.parseCommaSkills(extraSkillsCsv)
            if (resumeText.isNotBlank()) {
                val res = repository.savePrimaryResume(currentUserId, resumeText, fileName)
                if (res.isFailure) {
                    _toastMessages.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to save resume.")
                    return@launch
                }
            }
            repository.saveExtraSkillsAndPreferences(
                userId = currentUserId,
                extraSkills = skillsList,
                extraNotes = extraNotes,
                markOnboarded = true
            ).onSuccess {
                _uiState.update { it.copy(onboardingStage = OnboardingStage.NONE) }
                _toastMessages.tryEmit("Profile ready! Jobs ranked by target roles & skills.")
            }.onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Could not save extra skills.")
            }
        }
    }

    fun skipResumeOnboardingForGenericFeed() {
        viewModelScope.launch {
            repository.saveExtraSkillsAndPreferences(
                userId = currentUserId,
                extraSkills = JobMatchingEngine.parseCommaSkills(_uiState.value.profile.versatilityTags),
                extraNotes = _uiState.value.profile.versatilityNotes,
                markOnboarded = true
            )
            _uiState.update { it.copy(onboardingStage = OnboardingStage.NONE) }
            _toastMessages.tryEmit("Showing accessible remote roles. Upload a resume anytime to unlock full match scoring.")
        }
    }

    fun reopenOnboardingSteps() {
        _uiState.update { it.copy(onboardingStage = OnboardingStage.TARGET_ROLES) }
    }

    // =====================================================================
    // Step 4 & 5: Feed Surfing, Filtering & Full JD Detail
    // =====================================================================

    fun switchTab(tab: RemotePulseTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun refreshRemoteJobs(showToast: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingJobs = true) }
            val jobs = jobFeedService.fetchSurfedRemoteJobs(UiPlaceholderCatalog.curatedRemoteCatalog)
            rawFeedJobs.value = jobs
            _uiState.update { it.copy(isRefreshingJobs = false) }
            if (showToast) {
                _toastMessages.tryEmit("Surfed ${jobs.size} remote opportunities across domains.")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectRoleCategory(option: RoleCategoryOption) {
        _uiState.update { it.copy(roleCategory = option) }
    }

    fun selectMatchTier(option: MatchTierOption) {
        _uiState.update { it.copy(matchTier = option) }
    }

    fun toggleTechFilter(tech: String) {
        _uiState.update { state ->
            val next = if (tech in state.selectedTechFilters) {
                state.selectedTechFilters - tech
            } else {
                state.selectedTechFilters + tech
            }
            state.copy(selectedTechFilters = next)
        }
    }

    fun resetFilters() {
        resetTargetRolesAndRefreshFeed()
    }

    fun resetTargetRolesAndRefreshFeed() {
        viewModelScope.launch {
            _uiState.update { current ->
                val extraSkillsList = JobMatchingEngine.parseCommaSkills(current.profile.versatilityTags)
                val reRanked = JobMatchingEngine.rankJobs(
                    rawJobs = rawFeedJobs.value,
                    targetRoles = emptyList(),
                    resumeText = current.profile.resumeText,
                    resumeSkills = current.profile.extractedSkills,
                    extraSkills = extraSkillsList
                )
                current.copy(
                    isRefreshingJobs = true,
                    searchQuery = "",
                    roleCategory = RoleCategoryOption.ALL,
                    matchTier = MatchTierOption.ALL,
                    selectedTechFilters = emptySet(),
                    profile = current.profile.copy(targetRoles = emptyList()),
                    jobs = reRanked
                )
            }

            val saveResult = repository.saveTargetRoles(currentUserId, emptyList())
            val jobs = jobFeedService.fetchSurfedRemoteJobs(UiPlaceholderCatalog.curatedRemoteCatalog)
            rawFeedJobs.value = jobs
            _uiState.update { it.copy(isRefreshingJobs = false) }

            saveResult.onSuccess {
                _toastMessages.tryEmit("Target roles & domain filters reset. Showing jobs matched to your resume & extra skills.")
            }.onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Failed to reset target roles.")
            }
        }
    }

    fun openJobDetail(job: RemoteJobUi) {
        _uiState.update { it.copy(selectedJobForDetail = job) }
    }

    fun closeJobDetail() {
        _uiState.update { it.copy(selectedJobForDetail = null) }
    }

    // =====================================================================
    // Step 6: Ready-to-Edit CV Customizer Modal (with Extra Skills + AI)
    // =====================================================================

    fun openCustomizerModal(job: RemoteJobUi) {
        val profile = _uiState.value.profile
        val extraSkills = JobMatchingEngine.parseCommaSkills(profile.versatilityTags)
        val preselected = (job.extraMatchedTags + extraSkills.filter { skill ->
            job.fullDescription.contains(skill, ignoreCase = true)
        }).toSet()

        val initialDraft = buildImmediateEditableCvDraft(
            baseResume = profile.resumeText,
            job = job,
            selectedExtras = preselected.toList(),
            quickTweak = ""
        )

        val previewLoop = aiEngine.fallbackCompanyLoop(job.company, job.title)

        _uiState.update {
            it.copy(
                selectedJobForDetail = null,
                customizerModal = CustomizerModalUiState(
                    isOpen = true,
                    job = job,
                    selectedExtraSkills = preselected,
                    rationaleText = if (profile.resumeText.isBlank()) {
                        "Draft starter CV ready to edit. Toggle your extra skills or tap AI Tailor to customize it for ${job.company}."
                    } else {
                        "Your base CV is loaded and ready for manual editing. Toggle extra skills or run AI Tailor to align with ${job.company}'s JD."
                    },
                    roundsPreview = previewLoop.rounds.map { r -> r.title },
                    loopSourceTag = previewLoop.sourceLabel,
                    quickTweakText = "",
                    tailoredResumeText = initialDraft
                )
            )
        }
    }

    fun toggleCustomizerExtraSkill(skill: String) {
        _uiState.update { state ->
            val currentModal = state.customizerModal
            val nextSet = if (skill in currentModal.selectedExtraSkills) {
                currentModal.selectedExtraSkills - skill
            } else {
                currentModal.selectedExtraSkills + skill
            }
            val job = currentModal.job
            val updatedText = if (job != null && !currentModal.isAiTailoring) {
                injectOrSyncExtraSkillsInDraft(currentModal.tailoredResumeText, nextSet.toList())
            } else {
                currentModal.tailoredResumeText
            }
            state.copy(
                customizerModal = currentModal.copy(
                    selectedExtraSkills = nextSet,
                    tailoredResumeText = updatedText
                )
            )
        }
    }

    fun updateCustomizerQuickTweak(text: String) {
        _uiState.update { state ->
            state.copy(customizerModal = state.customizerModal.copy(quickTweakText = text))
        }
    }

    fun updateCustomizerResumeOutput(text: String) {
        _uiState.update { state ->
            state.copy(customizerModal = state.customizerModal.copy(tailoredResumeText = text))
        }
    }

    fun aiTailorCurrentCv() {
        val modal = _uiState.value.customizerModal
        val job = modal.job ?: return
        val profile = _uiState.value.profile
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    customizerModal = it.customizerModal.copy(
                        isAiTailoring = true,
                        aiErrorMessage = null
                    )
                )
            }

            val result = aiEngine.tailorCvForJob(
                baseResumeText = profile.resumeText.ifBlank { modal.tailoredResumeText },
                selectedExtraSkills = modal.selectedExtraSkills.toList(),
                extraContextNotes = profile.versatilityNotes,
                manualQuickTweak = modal.quickTweakText,
                job = job
            )

            result.onSuccess { tailored ->
                _uiState.update { state ->
                    state.copy(
                        customizerModal = state.customizerModal.copy(
                            isAiTailoring = false,
                            rationaleText = tailored.rationale,
                            tailoredResumeText = tailored.fullTailoredCv,
                            aiErrorMessage = null
                        )
                    )
                }
                _toastMessages.tryEmit("AI tailored your CV for ${job.company}. Feel free to tweak manually!")
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        customizerModal = state.customizerModal.copy(
                            isAiTailoring = false,
                            aiErrorMessage = err.localizedMessage ?: "AI tailoring failed."
                        )
                    )
                }
            }
        }
    }

    fun saveTailoredCvOnly() {
        val modal = _uiState.value.customizerModal
        val job = modal.job ?: return
        val profile = _uiState.value.profile
        if (modal.tailoredResumeText.isBlank()) {
            _toastMessages.tryEmit("CV editor cannot be empty before saving.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(customizerModal = it.customizerModal.copy(isSavingDraft = true)) }
            repository.saveTailoredResume(
                userId = currentUserId,
                baseResumeId = profile.baseResumeId,
                job = job,
                highlightedSkills = (job.matchedTags + modal.selectedExtraSkills).distinct(),
                tailoredSummary = modal.rationaleText,
                bridgeNote = modal.selectedExtraSkills.joinToString(", "),
                fullText = modal.tailoredResumeText
            ).onSuccess { savedId ->
                _uiState.update {
                    it.copy(
                        customizerModal = it.customizerModal.copy(
                            isSavingDraft = false,
                            savedTailoredId = savedId
                        )
                    )
                }
                _toastMessages.tryEmit("Tailored CV saved to your cloud workspace!")
            }.onFailure { err ->
                _uiState.update { it.copy(customizerModal = it.customizerModal.copy(isSavingDraft = false)) }
                _toastMessages.tryEmit(err.localizedMessage ?: "Failed to save CV.")
            }
        }
    }

    fun closeCustomizerModal() {
        _uiState.update { it.copy(customizerModal = CustomizerModalUiState()) }
    }

    // =====================================================================
    // Step 7: Apply & Extract Company Process Steps Parallely
    // =====================================================================

    fun confirmApplyFromModal() {
        val modal = _uiState.value.customizerModal
        val job = modal.job ?: return
        val profile = _uiState.value.profile

        viewModelScope.launch {
            _uiState.update { it.copy(customizerModal = it.customizerModal.copy(isSubmittingApply = true)) }

            // Save latest CV snapshot if non-blank
            var tailoredId = modal.savedTailoredId
            if (modal.tailoredResumeText.isNotBlank() && tailoredId == null) {
                tailoredId = repository.saveTailoredResume(
                    userId = currentUserId,
                    baseResumeId = profile.baseResumeId,
                    job = job,
                    highlightedSkills = (job.matchedTags + modal.selectedExtraSkills).distinct(),
                    tailoredSummary = modal.rationaleText,
                    bridgeNote = modal.selectedExtraSkills.joinToString(", "),
                    fullText = modal.tailoredResumeText
                ).getOrNull()
            }

            // Seed initial stages immediately so Tracker reflects the application instantly
            val initialSeed = aiEngine.fallbackCompanyLoop(job.company, job.title)
            val initialRounds = initialSeed.rounds.mapIndexed { idx, step ->
                InterviewRoundDoc(
                    title = step.title,
                    status = if (idx == 0) "IN_PROGRESS" else "YET_TO_START",
                    roundOrder = (idx + 1).toLong(),
                    done = false,
                    insightTip = step.insightTip
                )
            }

            val created = repository.createTrackedApplication(
                userId = currentUserId,
                jobId = job.id,
                jobTitle = job.title,
                companyName = job.company,
                jobUrl = job.url,
                sourceName = job.source,
                remoteScope = job.location,
                salaryText = job.compensation,
                tailoredResumeId = tailoredId,
                matchScore = job.previewMatchScore,
                rounds = initialRounds,
                roundTitlesExtracted = initialSeed.roundsExtracted
            )

            created.onSuccess { appId ->
                _uiState.update {
                    it.copy(
                        customizerModal = CustomizerModalUiState(),
                        activeTab = RemotePulseTab.TRACKER
                    )
                }
                _toastMessages.tryEmit("Applied to ${job.company}! Extracting company hiring loop in background...")
                extractCompanyProcessInParallel(
                    appId = appId,
                    companyName = job.company,
                    jobTitle = job.title,
                    jobUrl = job.url
                )
            }.onFailure { err ->
                _uiState.update { it.copy(customizerModal = it.customizerModal.copy(isSubmittingApply = false)) }
                _toastMessages.tryEmit(err.localizedMessage ?: "Failed to track application.")
            }
        }
    }

    private fun extractCompanyProcessInParallel(
        appId: String,
        companyName: String,
        jobTitle: String,
        jobUrl: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            extractingAppIds.update { it + appId }
            try {
                val siteSnippetDeferred = async {
                    jobFeedService.fetchCompanySiteSnippet(jobUrl, companyName)
                }
                val snippet = siteSnippetDeferred.await()
                val extracted = aiEngine.extractCompanyHiringProcess(
                    companyName = companyName,
                    jobTitle = jobTitle,
                    jobUrl = jobUrl,
                    siteSnippet = snippet
                )
                val roundDocs = extracted.rounds.mapIndexed { idx, step ->
                    InterviewRoundDoc(
                        title = step.title,
                        status = if (idx == 0) "IN_PROGRESS" else "YET_TO_START",
                        roundOrder = (idx + 1).toLong(),
                        done = false,
                        insightTip = step.insightTip
                    )
                }
                if (roundDocs.isNotEmpty()) {
                    repository.updateApplicationRounds(
                        userId = currentUserId,
                        applicationId = appId,
                        rounds = roundDocs,
                        activeRoundTitle = roundDocs.first().title,
                        activeRoundStatus = "IN_PROGRESS",
                        roundTitlesExtracted = extracted.roundsExtracted,
                        outcomeStatus = "ACTIVE"
                    )
                    _toastMessages.tryEmit(
                        "Synced ${extracted.totalCompanyRounds} exact rounds & prep insights for $companyName."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Background company loop extraction failed: ${e.message}")
            } finally {
                extractingAppIds.update { it - appId }
            }
        }
    }

    fun reExtractCompanyLoop(app: TrackedApplicationUi) {
        extractCompanyProcessInParallel(
            appId = app.id,
            companyName = app.company,
            jobTitle = app.role,
            jobUrl = app.url
        )
    }

    // =====================================================================
    // Step 7, 8, 9: Tracker Stage Done Toggles, Dismissal & Outcome Feedback
    // =====================================================================

    fun setTrackerFilter(status: ApplicationStatus) {
        _uiState.update { it.copy(trackerFilter = status) }
    }

    fun selectAppRound(appId: String, roundIdx: Int) {
        selectedRoundsByApp.update { it + (appId to roundIdx) }
        _uiState.update { state ->
            state.copy(
                trackedApps = state.trackedApps.map { app ->
                    if (app.id == appId && roundIdx in app.rounds.indices) {
                        app.copy(selectedRoundIndex = roundIdx)
                    } else app
                }
            )
        }
    }

    fun toggleRoundDone(app: TrackedApplicationUi, roundIdx: Int) {
        if (roundIdx !in app.rounds.indices) return
        viewModelScope.launch {
            val updatedRounds = app.rounds.mapIndexed { idx, round ->
                if (idx == roundIdx) {
                    val nextDone = !round.done
                    round.copy(
                        done = nextDone,
                        status = if (nextDone) "COMPLETED" else "IN_PROGRESS"
                    )
                } else round
            }

            val nextPendingIdx = updatedRounds.indexOfFirst { !it.done }
            val allDone = nextPendingIdx == -1
            val activeRound = if (allDone) updatedRounds.last() else updatedRounds[nextPendingIdx]
            val activeStatus = if (allDone) "COMPLETED" else "IN_PROGRESS"

            val firestoreRounds = updatedRounds.mapIndexed { idx, r ->
                val resolvedStatus = when {
                    r.done -> "COMPLETED"
                    idx == nextPendingIdx -> "IN_PROGRESS"
                    else -> "YET_TO_START"
                }
                InterviewRoundDoc(
                    title = r.title,
                    status = resolvedStatus,
                    roundOrder = (idx + 1).toLong(),
                    done = r.done,
                    insightTip = r.insightTip,
                    notes = r.notes
                )
            }

            repository.updateApplicationRounds(
                userId = currentUserId,
                applicationId = app.id,
                rounds = firestoreRounds,
                activeRoundTitle = activeRound.title,
                activeRoundStatus = activeStatus,
                roundTitlesExtracted = app.roundTitlesExtracted,
                outcomeStatus = if (allDone && app.outcomeStatus == "ACTIVE") "ACTIVE" else app.outcomeStatus
            ).onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Could not update round.")
            }
        }
    }

    fun markOutcomePassed(app: TrackedApplicationUi) {
        viewModelScope.launch {
            val completedRounds = app.rounds.mapIndexed { idx, r ->
                InterviewRoundDoc(
                    title = r.title,
                    status = "PASSED",
                    roundOrder = (idx + 1).toLong(),
                    done = true,
                    insightTip = r.insightTip,
                    notes = r.notes
                )
            }

            _uiState.update {
                it.copy(
                    outcomeDialog = OutcomeDialogUiState(
                        isOpen = true,
                        company = app.company,
                        role = app.role,
                        passed = true,
                        stageTitle = app.rounds.lastOrNull()?.title ?: "Final Round",
                        feedbackText = "",
                        isGeneratingFeedback = true
                    )
                )
            }

            val feedbackResult = aiEngine.generateOutcomeFeedback(
                companyName = app.company,
                roleTitle = app.role,
                passed = true,
                stageTitle = app.rounds.lastOrNull()?.title ?: "Final Round",
                completedCount = app.rounds.size,
                totalRounds = app.totalCompanyRounds
            )
            val feedbackText = feedbackResult.getOrElse {
                aiEngine.fallbackOutcomeFeedback(app.company, app.role, true, "Final Round")
            }

            repository.recordApplicationOutcome(
                userId = currentUserId,
                applicationId = app.id,
                outcomeStatus = "PASSED",
                activeRoundTitle = app.rounds.lastOrNull()?.title ?: "Offer",
                activeRoundStatus = "PASSED",
                failedRoundTitle = null,
                feedback = feedbackText,
                rounds = completedRounds
            )

            _uiState.update {
                it.copy(
                    outcomeDialog = it.outcomeDialog.copy(
                        isGeneratingFeedback = false,
                        feedbackText = feedbackText
                    )
                )
            }
        }
    }

    fun markOutcomeRejected(app: TrackedApplicationUi, failedStageIdx: Int = app.selectedRoundIndex) {
        val safeIdx = failedStageIdx.coerceIn(0, app.rounds.lastIndex.coerceAtLeast(0))
        val failedTitle = app.rounds.getOrNull(safeIdx)?.title ?: "Interview Stage"
        val doneCount = app.rounds.count { it.done }

        viewModelScope.launch {
            val updatedRounds = app.rounds.mapIndexed { idx, r ->
                InterviewRoundDoc(
                    title = r.title,
                    status = if (idx == safeIdx) "REJECTED" else if (r.done) "COMPLETED" else "YET_TO_START",
                    roundOrder = (idx + 1).toLong(),
                    done = r.done,
                    insightTip = r.insightTip,
                    notes = r.notes
                )
            }

            _uiState.update {
                it.copy(
                    outcomeDialog = OutcomeDialogUiState(
                        isOpen = true,
                        company = app.company,
                        role = app.role,
                        passed = false,
                        stageTitle = failedTitle,
                        feedbackText = "",
                        isGeneratingFeedback = true
                    )
                )
            }

            val feedbackResult = aiEngine.generateOutcomeFeedback(
                companyName = app.company,
                roleTitle = app.role,
                passed = false,
                stageTitle = failedTitle,
                completedCount = doneCount,
                totalRounds = app.totalCompanyRounds
            )
            val feedbackText = feedbackResult.getOrElse {
                aiEngine.fallbackOutcomeFeedback(app.company, app.role, false, failedTitle)
            }

            repository.recordApplicationOutcome(
                userId = currentUserId,
                applicationId = app.id,
                outcomeStatus = "REJECTED",
                activeRoundTitle = failedTitle,
                activeRoundStatus = "REJECTED",
                failedRoundTitle = failedTitle,
                feedback = feedbackText,
                rounds = updatedRounds
            )

            _uiState.update {
                it.copy(
                    outcomeDialog = it.outcomeDialog.copy(
                        isGeneratingFeedback = false,
                        feedbackText = feedbackText
                    )
                )
            }
        }
    }

    fun viewStoredOutcomeFeedback(app: TrackedApplicationUi) {
        _uiState.update {
            it.copy(
                outcomeDialog = OutcomeDialogUiState(
                    isOpen = true,
                    company = app.company,
                    role = app.role,
                    passed = app.outcomeStatus == "PASSED",
                    stageTitle = app.failedRoundTitle.ifBlank { app.rounds.lastOrNull()?.title ?: "Final Round" },
                    feedbackText = app.outcomeFeedback.ifBlank {
                        aiEngine.fallbackOutcomeFeedback(
                            app.company,
                            app.role,
                            app.outcomeStatus == "PASSED",
                            app.failedRoundTitle.ifBlank { "Interview Stage" }
                        )
                    },
                    isGeneratingFeedback = false
                )
            )
        }
    }

    fun dismissOutcomeDialog() {
        _uiState.update { it.copy(outcomeDialog = OutcomeDialogUiState()) }
    }

    fun updateRetentionDays(days: Int) {
        val clamped = days.coerceIn(1, 365)
        viewModelScope.launch {
            repository.saveExtraSkillsAndPreferences(
                userId = currentUserId,
                extraSkills = JobMatchingEngine.parseCommaSkills(_uiState.value.profile.versatilityTags),
                extraNotes = _uiState.value.profile.versatilityNotes,
                retentionDays = clamped
            )
        }
    }

    fun toggleAutoPurge(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveExtraSkillsAndPreferences(
                userId = currentUserId,
                extraSkills = JobMatchingEngine.parseCommaSkills(_uiState.value.profile.versatilityTags),
                extraNotes = _uiState.value.profile.versatilityNotes,
                autoDeleteOld = enabled
            )
            if (enabled) purgeStaleAppsNow()
        }
    }

    fun purgeStaleAppsNow() {
        val limit = _uiState.value.profile.retentionDays
        val staleIds = _uiState.value.trackedApps
            .filter { it.appliedDaysAgo > limit }
            .map { it.id }
        if (staleIds.isEmpty()) {
            _toastMessages.tryEmit("No applications older than $limit days.")
            return
        }
        viewModelScope.launch {
            repository.dismissStaleApplications(currentUserId, staleIds)
                .onSuccess { count ->
                    _toastMessages.tryEmit("Dismissed $count application(s) older than $limit days.")
                }.onFailure { err ->
                    _toastMessages.tryEmit(err.localizedMessage ?: "Failed to dismiss old applications.")
                }
        }
    }

    fun deleteTrackedApp(appId: String) {
        viewModelScope.launch {
            repository.deleteApplication(currentUserId, appId)
                .onSuccess { _toastMessages.tryEmit("Application dismissed from tracker.") }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to delete.") }
        }
    }

    fun openManualAddModal() {
        _uiState.update { it.copy(isManualAddModalOpen = true) }
    }

    fun closeManualAddModal() {
        _uiState.update { it.copy(isManualAddModalOpen = false) }
    }

    fun submitManualApplication(
        company: String,
        role: String,
        url: String,
        fallbackRoundsCount: Int
    ) {
        val count = fallbackRoundsCount.coerceIn(1, 10)
        val initialRounds = (1..count).map { idx ->
            InterviewRoundDoc(
                title = "Round $idx",
                status = if (idx == 1) "IN_PROGRESS" else "YET_TO_START",
                roundOrder = idx.toLong(),
                done = false,
                insightTip = aiEngine.genericTipForStage("Round $idx")
            )
        }
        viewModelScope.launch {
            repository.createTrackedApplication(
                userId = currentUserId,
                jobId = "manual-${System.currentTimeMillis()}",
                jobTitle = role.trim(),
                companyName = company.trim(),
                jobUrl = url.trim(),
                sourceName = "External Site",
                remoteScope = "Remote",
                salaryText = "",
                tailoredResumeId = null,
                matchScore = 0,
                rounds = initialRounds,
                roundTitlesExtracted = false
            ).onSuccess { appId ->
                _uiState.update { it.copy(isManualAddModalOpen = false) }
                _toastMessages.tryEmit("Added ${company.trim()} — extracting company rounds in parallel...")
                extractCompanyProcessInParallel(appId, company.trim(), role.trim(), url.trim())
            }.onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Could not add application.")
            }
        }
    }

    // =====================================================================
    // Resume & Profile Studio Edits
    // =====================================================================

    fun saveResumeTextToCloud(rawText: String, fileName: String) {
        if (rawText.isBlank()) {
            _toastMessages.tryEmit("Paste or upload your resume text first.")
            return
        }
        viewModelScope.launch {
            repository.savePrimaryResume(currentUserId, rawText, fileName)
                .onSuccess {
                    _toastMessages.tryEmit("Master resume saved & job rankings updated!")
                }.onFailure { err ->
                    _toastMessages.tryEmit(err.localizedMessage ?: "Failed to save resume.")
                }
        }
    }

    fun clearResumeFromCloud() {
        viewModelScope.launch {
            repository.deletePrimaryResume(currentUserId)
                .onSuccess { _toastMessages.tryEmit("Base resume cleared.") }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to clear resume.") }
        }
    }

    fun saveProfileSettingsToCloud(
        targetRoles: List<String>,
        extraSkillsCsv: String,
        extraNotes: String,
        dailyTarget: Int
    ) {
        viewModelScope.launch {
            val skills = JobMatchingEngine.parseCommaSkills(extraSkillsCsv)
            repository.saveTargetRoles(currentUserId, targetRoles)
            repository.saveExtraSkillsAndPreferences(
                userId = currentUserId,
                extraSkills = skills,
                extraNotes = extraNotes,
                dailyGoal = dailyTarget,
                markOnboarded = true
            ).onSuccess {
                _toastMessages.tryEmit("Target roles, extra skills & daily target saved!")
            }.onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Failed to save profile settings.")
            }
        }
    }

    fun dismissErrorBanner() {
        _uiState.update { it.copy(errorBanner = null) }
    }

    fun notifyToast(message: String) {
        _toastMessages.tryEmit(message)
    }

    private fun buildImmediateEditableCvDraft(
        baseResume: String,
        job: RemoteJobUi,
        selectedExtras: List<String>,
        quickTweak: String
    ): String {
        val base = baseResume.trim().ifBlank { UiPlaceholderCatalog.resumeFormatTemplate }
        val extrasSection = if (selectedExtras.isNotEmpty()) {
            "\n\nTRANSFERABLE & EXTRA SKILLS FOR ${job.company.uppercase()}:\n• ${selectedExtras.joinToString(" • ")}"
        } else ""
        val tweakLine = if (quickTweak.isNotBlank()) {
            "\n\nCUSTOM ROLE HIGHLIGHTS (${job.title}):\n• ${quickTweak.trim()}"
        } else ""
        return "APPLICATION FOR: ${job.title.uppercase()} AT ${job.company.uppercase()}\n\n$base$extrasSection$tweakLine"
    }

    private fun injectOrSyncExtraSkillsInDraft(
        currentDraft: String,
        selectedExtras: List<String>
    ): String {
        val marker = "\n\nSELECTED EXTRA SKILLS HIGHLIGHTED:"
        val cleaned = currentDraft.substringBefore(marker).trimEnd()
        return if (selectedExtras.isEmpty()) cleaned
        else "$cleaned$marker\n• ${selectedExtras.joinToString(" • ")}"
    }
}
