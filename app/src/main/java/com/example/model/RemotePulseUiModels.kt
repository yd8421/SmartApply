package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RemotePulseTab(val label: String) {
    DISCOVER("Remote Feed"),
    TRACKER("Tracker"),
    RESUME("Resume & Skills")
}

enum class OnboardingStage {
    NONE,
    TARGET_ROLES,
    RESUME_AND_EXTRA_SKILLS
}

enum class ExperienceLevel(val label: String) {
    ENTRY("Entry / Junior"),
    MID("Mid-Level"),
    SENIOR("Senior"),
    STAFF_LEAD("Staff / Lead"),
    EXECUTIVE("Principal / Exec");

    companion object {
        fun fromRaw(raw: String?): ExperienceLevel =
            entries.firstOrNull { it.name == raw } ?: MID
    }
}

enum class JobPriorityTier(val badgeLabel: String, val priorityOrder: Int) {
    TARGET_ROLE("Target Role Match", 0),
    SKILL_MATCH("Skill / Extra-Skill Match", 1),
    GENERIC_ENTRY("Accessible / Least-Skill Role", 2)
}

enum class RoleCategoryOption(val key: String, val label: String) {
    ALL("ALL", "All Domains"),
    AI_ML_AGENT("AI/ML/Agent", "AI / ML / Agent Developer"),
    GOLANG_BACKEND("Golang/Backend", "Backend & Systems (Go/Python)"),
    FULL_STACK_UI("Full-Stack/UI", "Full-Stack / Web & Mobile"),
    SERVER_DEVOPS("Server/DevOps", "Cloud / DevOps & SRE"),
    ACCESSIBLE_GENERAL("General/Support", "Entry / Support / QA / Ops")
}

enum class MatchTierOption(val key: String, val label: String) {
    ALL("ALL", "All Ranked Jobs"),
    TARGET_ROLES("TARGET_ROLES", "Target Role Matches"),
    SKILLS_AND_EXTRA("SKILLS_AND_EXTRA", "Skill & Extra-Skill Matches"),
    GENERIC_ACCESSIBLE("GENERIC_ACCESSIBLE", "Accessible / Least-Skill")
}

enum class ApplicationStatus(val label: String) {
    ALL("All Tracked"),
    IN_PROGRESS("In Progress"),
    START_ASSESSMENT("Start Assessment"),
    COMPLETED("Stages Complete"),
    PASSED("Passed / Offer"),
    REJECTED("Rejected")
}

// =====================================================================
// Firestore Persisted Models (1:1 parity with firestore.rules)
// =====================================================================

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    val userId: String = "",
    val workspaceName: String = "",
    val preferredExperienceLevel: String = ExperienceLevel.MID.name,
    val targetRoles: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    val technicalVersatility: String = "",
    val versatilityTags: List<String> = emptyList(),
    val preferredCategories: List<String> = emptyList(),
    val preferredJobTypes: List<String> = emptyList(),
    val preferredRegion: String = "Worldwide",
    val dailyGoal: Long = 5L,
    val retentionDays: Long = 30L,
    val autoDeleteOld: Boolean = false,
    val filtersConfigured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BaseResumeDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Master Resume",
    val fileName: String = "Manual Entry",
    val rawText: String = "",
    val experienceLevel: String = ExperienceLevel.MID.name,
    val extractedSkills: List<String> = emptyList(),
    val spectrumCategories: List<String> = emptyList(),
    val healthStatus: String = "READY",
    val auditIssues: List<String> = emptyList(),
    val summary: String = "",
    val primaryResume: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TailoredResumeDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val baseResumeId: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val jobUrl: String = "",
    val tailoredSummary: String = "",
    val highlightedSkills: List<String> = emptyList(),
    val customizedBullets: List<String> = emptyList(),
    val versatilityBridgeNote: String = "",
    val fullMarkdownText: String = "",
    val estimatedMatchScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InterviewRoundDoc(
    val title: String = "Round 1",
    val status: String = "IN_PROGRESS",
    val roundOrder: Long = 1L,
    val done: Boolean = false,
    val insightTip: String = "",
    val notes: String = ""
)

@Keep
@IgnoreExtraProperties
data class JobApplicationDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val jobUrl: String = "",
    val sourceName: String = "",
    val remoteScope: String = "",
    val salaryText: String = "",
    val tailoredResumeId: String = "",
    val matchScore: Long = 0L,
    val appliedDateKey: String = "",
    val appliedAtEpochMs: Long = 0L,
    val rounds: List<InterviewRoundDoc> = emptyList(),
    val totalCompanyRounds: Long = 1L,
    val activeRoundTitle: String = "Round 1",
    val activeRoundStatus: String = "IN_PROGRESS",
    val roundTitlesExtracted: Boolean = false,
    val outcomeStatus: String = "ACTIVE",
    val outcomeFeedback: String = "",
    val failedRoundTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// =====================================================================
// Domain & Presentation Models
// =====================================================================

data class RemoteJobUi(
    val id: String,
    val title: String,
    val company: String,
    val source: String,
    val category: String,
    val location: String,
    val compensation: String,
    val postedDaysAgo: Int,
    val url: String,
    val summary: String,
    val fullDescription: String,
    val responsibilities: List<String>,
    val requirements: List<String>,
    val tags: List<String>,
    val skillDemandCount: Int = tags.size,
    val previewMatchScore: Int = 0,
    val priorityTier: JobPriorityTier = JobPriorityTier.GENERIC_ENTRY,
    val matchedTags: List<String> = emptyList(),
    val extraMatchedTags: List<String> = emptyList(),
    val missingTags: List<String> = emptyList()
)

data class TrackedRoundUi(
    val title: String,
    val status: String,
    val order: Int,
    val done: Boolean,
    val insightTip: String,
    val notes: String = ""
)

data class TrackedApplicationUi(
    val id: String,
    val company: String,
    val role: String,
    val url: String,
    val status: ApplicationStatus,
    val appliedDaysAgo: Int,
    val appliedDateKey: String,
    val extractionType: String,
    val roundTitlesExtracted: Boolean,
    val totalCompanyRounds: Int,
    val rounds: List<TrackedRoundUi>,
    val selectedRoundIndex: Int,
    val tailoredSummaryUsed: String,
    val outcomeStatus: String,
    val outcomeFeedback: String,
    val failedRoundTitle: String,
    val isExtractingLoop: Boolean = false
)

data class CandidateProfileUi(
    val name: String = "Candidate",
    val initials: String = "RP",
    val headline: String = "Remote Candidate Profile",
    val targetRoles: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    val baseResumeId: String = "primary",
    val resumeFileName: String = "Manual Entry",
    val resumeText: String = "",
    val extractedSkills: List<String> = emptyList(),
    val experienceLevel: ExperienceLevel = ExperienceLevel.MID,
    val versatilityTags: String = "",
    val versatilityNotes: String = "",
    val dailyTarget: Int = 5,
    val appliedTodayCount: Int = 0,
    val retentionDays: Int = 30,
    val autoPurgeOnLoad: Boolean = false,
    val hasLowDemandingSkills: Boolean = true
)

data class CustomizerModalUiState(
    val isOpen: Boolean = false,
    val job: RemoteJobUi? = null,
    val selectedExtraSkills: Set<String> = emptySet(),
    val rationaleText: String = "",
    val roundsPreview: List<String> = emptyList(),
    val loopSourceTag: String = "Company Hiring Loop",
    val quickTweakText: String = "",
    val tailoredResumeText: String = "",
    val isAiTailoring: Boolean = false,
    val isSavingDraft: Boolean = false,
    val isSubmittingApply: Boolean = false,
    val savedTailoredId: String? = null,
    val aiErrorMessage: String? = null
)

data class OutcomeDialogUiState(
    val isOpen: Boolean = false,
    val company: String = "",
    val role: String = "",
    val passed: Boolean = true,
    val stageTitle: String = "",
    val feedbackText: String = "",
    val isGeneratingFeedback: Boolean = false
)

data class RemotePulseUiState(
    val isInitialLoading: Boolean = true,
    val isRefreshingJobs: Boolean = false,
    val onboardingStage: OnboardingStage = OnboardingStage.NONE,
    val activeTab: RemotePulseTab = RemotePulseTab.DISCOVER,
    val profile: CandidateProfileUi = CandidateProfileUi(),
    val jobs: List<RemoteJobUi> = emptyList(),
    val selectedJobForDetail: RemoteJobUi? = null,
    val trackedApps: List<TrackedApplicationUi> = emptyList(),
    val searchQuery: String = "",
    val roleCategory: RoleCategoryOption = RoleCategoryOption.ALL,
    val matchTier: MatchTierOption = MatchTierOption.ALL,
    val selectedTechFilters: Set<String> = emptySet(),
    val trackerFilter: ApplicationStatus = ApplicationStatus.ALL,
    val customizerModal: CustomizerModalUiState = CustomizerModalUiState(),
    val outcomeDialog: OutcomeDialogUiState = OutcomeDialogUiState(),
    val isManualAddModalOpen: Boolean = false,
    val errorBanner: String? = null
)
