package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.ViewKanban
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.ViewKanban
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FirebaseAiCareerEngine
import com.example.data.RemotePulseRepository
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.model.OnboardingStage
import com.example.model.RemotePulseTab
import com.example.network.RemoteJobFeedService
import com.example.ui.components.TopPulseHeaderBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.JobDescriptionDetailSheet
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OutcomeFeedbackDialog
import com.example.ui.screens.RemoteFeedScreen
import com.example.ui.screens.ResumeCustomizerModalSheet
import com.example.ui.screens.ResumeStudioScreen
import com.example.ui.screens.TrackExternalJobDialog
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CanvasOffWhite
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.Coral700
import com.example.ui.theme.CoralBorder
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Mint500
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RemotePulseTheme
import com.example.ui.theme.WarmAmber500
import com.example.ui.viewmodel.RemotePulseUiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize App Check with optional debug secret BEFORE Firebase AI / Firestore usage
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            RemotePulseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PureWhite
                ) {
                    RemotePulseRootGate()
                }
            }
        }
    }
}

@Composable
private fun RemotePulseRootGate() {
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen()
    } else {
        key(user.uid) {
            AuthenticatedRemotePulseShell(
                userId = user.uid,
                displayName = user.displayName
            )
        }
    }
}

@Composable
private fun AuthenticatedRemotePulseShell(
    userId: String,
    displayName: String?
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: RemotePulseUiViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                RemotePulseUiViewModel(
                    repository = RemotePulseRepository(appContext),
                    aiEngine = FirebaseAiCareerEngine(),
                    jobFeedService = RemoteJobFeedService(),
                    currentUserId = userId,
                    userDisplayName = displayName
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toastMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (state.isInitialLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = Cobalt600)
                Text(
                    text = "Loading your remote workspace...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        }
        return
    }

    if (state.onboardingStage != OnboardingStage.NONE) {
        if (state.onboardingStage == OnboardingStage.RESUME_AND_EXTRA_SKILLS) {
            BackHandler {
                viewModel.reopenOnboardingSteps()
            }
        }
        OnboardingScreen(
            stage = state.onboardingStage,
            profile = state.profile,
            onSubmitTargetRoles = viewModel::submitTargetRolesOnboarding,
            onSkipTargetRoles = viewModel::skipTargetRolesOnboarding,
            onCompleteResumeAndExtras = viewModel::completeResumeAndExtraSkillsOnboarding,
            onSkipResumeForGenericFeed = viewModel::skipResumeOnboardingForGenericFeed,
            onBackToTargetRoles = viewModel::reopenOnboardingSteps,
            onNotifyToast = viewModel::notifyToast
        )
        return
    }

    // Sub-view & modal back navigation
    when {
        state.outcomeDialog.isOpen -> BackHandler { viewModel.dismissOutcomeDialog() }
        state.isManualAddModalOpen -> BackHandler { viewModel.closeManualAddModal() }
        state.customizerModal.isOpen -> BackHandler { viewModel.closeCustomizerModal() }
        state.selectedJobForDetail != null -> BackHandler { viewModel.closeJobDetail() }
        state.activeTab != RemotePulseTab.DISCOVER -> BackHandler { viewModel.switchTab(RemotePulseTab.DISCOVER) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val compactHeader = maxWidth < 460.dp

        Scaffold(
            containerColor = CanvasOffWhite,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopPulseHeaderBar(
                    appliedTodayCount = state.profile.appliedTodayCount,
                    dailyTarget = state.profile.dailyTarget,
                    compactHeader = compactHeader,
                    onSignOut = {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope
                        )
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    Surface(
                        color = PureWhite,
                        border = BorderStroke(0.8.dp, BorderHairline)
                    ) {
                        NavigationBar(
                            containerColor = PureWhite,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            RemotePulseTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.switchTab(tab) },
                                    icon = {
                                        TabBadgeIcon(
                                            tab = tab,
                                            selected = selected,
                                            jobsCount = state.jobs.size,
                                            trackerCount = state.trackedApps.size,
                                            hasResume = state.profile.resumeText.isNotBlank()
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = Cobalt700,
                                        indicatorColor = Cobalt600,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        RemotePulseTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.switchTab(tab) },
                                icon = {
                                    TabBadgeIcon(
                                        tab = tab,
                                        selected = selected,
                                        jobsCount = state.jobs.size,
                                        trackerCount = state.trackedApps.size,
                                        hasResume = state.profile.resumeText.isNotBlank()
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PureWhite,
                                    selectedTextColor = Cobalt700,
                                    indicatorColor = Cobalt600,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                ),
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (!state.errorBanner.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CoralSoft,
                            border = BorderStroke(1.dp, CoralBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = state.errorBanner!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Coral700,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = viewModel::dismissErrorBanner) {
                                    Text("Dismiss", color = Coral700)
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (state.activeTab) {
                            RemotePulseTab.DISCOVER -> RemoteFeedScreen(
                                state = state,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectRoleCategory = viewModel::selectRoleCategory,
                                onSelectMatchTier = viewModel::selectMatchTier,
                                onToggleTechFilter = viewModel::toggleTechFilter,
                                onResetFilters = viewModel::resetTargetRolesAndRefreshFeed,
                                onOpenJobDetail = viewModel::openJobDetail,
                                onOpenCustomizer = viewModel::openCustomizerModal,
                                onGoToResume = { viewModel.switchTab(RemotePulseTab.RESUME) },
                                onEditTargetRoles = viewModel::reopenOnboardingSteps,
                                onResetTargetRoles = viewModel::resetTargetRolesAndRefreshFeed,
                                onRefreshFeed = { viewModel.refreshRemoteJobs(showToast = true) }
                            )

                            RemotePulseTab.TRACKER -> TrackerScreen(
                                state = state,
                                onSelectStatusFilter = viewModel::setTrackerFilter,
                                onRetentionDaysChange = viewModel::updateRetentionDays,
                                onToggleAutoPurge = viewModel::toggleAutoPurge,
                                onPurgeStale = viewModel::purgeStaleAppsNow,
                                onOpenManualAddModal = viewModel::openManualAddModal,
                                onToggleRoundDone = viewModel::toggleRoundDone,
                                onSelectRound = viewModel::selectAppRound,
                                onReExtractLoop = viewModel::reExtractCompanyLoop,
                                onMarkPassed = viewModel::markOutcomePassed,
                                onMarkRejected = { app -> viewModel.markOutcomeRejected(app) },
                                onViewOutcomeFeedback = viewModel::viewStoredOutcomeFeedback,
                                onDeleteApp = viewModel::deleteTrackedApp
                            )

                            RemotePulseTab.RESUME -> ResumeStudioScreen(
                                state = state,
                                onSaveResume = viewModel::saveResumeTextToCloud,
                                onClearResume = viewModel::clearResumeFromCloud,
                                onSaveProfileSettings = viewModel::saveProfileSettingsToCloud,
                                onResetTargetRoles = viewModel::resetTargetRolesAndRefreshFeed,
                                onNotifyToast = viewModel::notifyToast
                            )
                        }
                    }
                }
            }
        }
    }

    val detailJob = state.selectedJobForDetail
    if (detailJob != null) {
        val isApplied = state.trackedApps.any {
            it.company.equals(detailJob.company, ignoreCase = true) &&
                it.role.equals(detailJob.title, ignoreCase = true)
        }
        JobDescriptionDetailSheet(
            job = detailJob,
            isApplied = isApplied,
            onOpenEditCvAndApply = { viewModel.openCustomizerModal(detailJob) },
            onDismiss = viewModel::closeJobDetail
        )
    }

    if (state.customizerModal.isOpen) {
        ResumeCustomizerModalSheet(
            modalState = state.customizerModal,
            profileExtraSkillsCsv = state.profile.versatilityTags,
            onToggleExtraSkill = viewModel::toggleCustomizerExtraSkill,
            onQuickTweakChange = viewModel::updateCustomizerQuickTweak,
            onResumeOutputChange = viewModel::updateCustomizerResumeOutput,
            onAiTailor = viewModel::aiTailorCurrentCv,
            onSaveTailoredCv = viewModel::saveTailoredCvOnly,
            onConfirmApplyAndTrack = viewModel::confirmApplyFromModal,
            onNotifyToast = viewModel::notifyToast,
            onDismiss = viewModel::closeCustomizerModal
        )
    }

    if (state.outcomeDialog.isOpen) {
        OutcomeFeedbackDialog(
            dialogState = state.outcomeDialog,
            onDismiss = viewModel::dismissOutcomeDialog
        )
    }

    if (state.isManualAddModalOpen) {
        TrackExternalJobDialog(
            onSubmit = viewModel::submitManualApplication,
            onDismiss = viewModel::closeManualAddModal
        )
    }
}

@Composable
private fun TabBadgeIcon(
    tab: RemotePulseTab,
    selected: Boolean,
    jobsCount: Int,
    trackerCount: Int,
    hasResume: Boolean
) {
    val icon = when (tab) {
        RemotePulseTab.DISCOVER -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
        RemotePulseTab.TRACKER -> if (selected) Icons.Rounded.ViewKanban else Icons.Outlined.ViewKanban
        RemotePulseTab.RESUME -> if (selected) Icons.Rounded.Description else Icons.Outlined.Description
    }
    BadgedBox(
        badge = {
            when (tab) {
                RemotePulseTab.DISCOVER -> Badge(containerColor = Cobalt600, contentColor = PureWhite) {
                    Text("$jobsCount")
                }
                RemotePulseTab.TRACKER -> Badge(containerColor = CobaltSoft, contentColor = Cobalt700) {
                    Text("$trackerCount")
                }
                RemotePulseTab.RESUME -> Badge(
                    containerColor = if (hasResume) Mint500 else WarmAmber500
                )
            }
        }
    ) {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
