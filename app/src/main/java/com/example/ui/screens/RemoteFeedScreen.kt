package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JobMatchingEngine
import com.example.data.UiPlaceholderCatalog
import com.example.model.JobPriorityTier
import com.example.model.MatchTierOption
import com.example.model.RemoteJobUi
import com.example.model.RemotePulseUiState
import com.example.model.RoleCategoryOption
import com.example.ui.components.GlassPanelCard
import com.example.ui.components.MatchScoreBadge
import com.example.ui.components.MissingResumeWarningBanner
import com.example.ui.components.MonoTagChipRow
import com.example.ui.components.PriorityTierPill
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Indigo300
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Sky300
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import java.util.Locale

@Composable
fun RemoteFeedScreen(
    state: RemotePulseUiState,
    onSearchChange: (String) -> Unit,
    onSelectRoleCategory: (RoleCategoryOption) -> Unit,
    onSelectMatchTier: (MatchTierOption) -> Unit,
    onToggleTechFilter: (String) -> Unit,
    onResetFilters: () -> Unit,
    onOpenJobDetail: (RemoteJobUi) -> Unit,
    onOpenCustomizer: (RemoteJobUi) -> Unit,
    onGoToResume: () -> Unit,
    onEditTargetRoles: () -> Unit,
    onResetTargetRoles: () -> Unit,
    onRefreshFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasResume = state.profile.resumeText.isNotBlank()
    val hasExtraSkills = state.profile.versatilityTags.isNotBlank()

    // Preserve Step 4's strict 3-tier priority ordering:
    // 1. TARGET_ROLE -> 2. SKILL_MATCH -> 3. GENERIC_ENTRY (least-skill accessible roles)
    val filteredJobs = remember(
        state.jobs,
        state.searchQuery,
        state.roleCategory,
        state.matchTier,
        state.selectedTechFilters
    ) {
        val q = state.searchQuery.trim().lowercase(Locale.US)
        state.jobs.filter { job ->
            val catOk = state.roleCategory == RoleCategoryOption.ALL || job.category == state.roleCategory.key
            val tierOk = when (state.matchTier) {
                MatchTierOption.ALL -> true
                MatchTierOption.TARGET_ROLES -> job.priorityTier == JobPriorityTier.TARGET_ROLE
                MatchTierOption.SKILLS_AND_EXTRA -> job.priorityTier == JobPriorityTier.SKILL_MATCH
                MatchTierOption.GENERIC_ACCESSIBLE -> job.priorityTier == JobPriorityTier.GENERIC_ENTRY
            }
            val chipsOk = state.selectedTechFilters.isEmpty() ||
                state.selectedTechFilters.all { chip ->
                    job.tags.any { it.equals(chip, ignoreCase = true) || it.contains(chip, ignoreCase = true) }
                }
            val searchOk = q.isBlank() ||
                job.title.lowercase(Locale.US).contains(q) ||
                job.company.lowercase(Locale.US).contains(q) ||
                job.summary.lowercase(Locale.US).contains(q) ||
                job.fullDescription.lowercase(Locale.US).contains(q) ||
                job.tags.any { it.lowercase(Locale.US).contains(q) }
            catOk && tierOk && chipsOk && searchOk
        }
    }

    val bestMatchJob = remember(state.jobs) {
        state.jobs.firstOrNull()
    }

    val appliedSignatures = remember(state.trackedApps) {
        state.trackedApps.map { "${it.company.lowercase(Locale.US)}::${it.role.lowercase(Locale.US)}" }.toSet()
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 820.dp
        val isTwoColGrid = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1140.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!hasResume) {
                item {
                    MissingResumeWarningBanner(onGoToResume = onGoToResume)
                }
            } else if (state.profile.hasLowDemandingSkills) {
                item {
                    LowDemandingSkillsGuidanceBanner(onGoToResume = onGoToResume)
                }
            }

            // Top Row: Priority Spotlight + Candidate Profile Card
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        BestMatchSpotlightCard(
                            hasProfileSignals = hasResume || hasExtraSkills || state.profile.targetRoles.isNotEmpty(),
                            bestJob = bestMatchJob,
                            alreadyApplied = bestMatchJob?.let {
                                "${it.company.lowercase(Locale.US)}::${it.title.lowercase(Locale.US)}" in appliedSignatures
                            } == true,
                            onGoToResume = onGoToResume,
                            onOpenDetail = { bestMatchJob?.let(onOpenJobDetail) },
                            onCustomize = { bestMatchJob?.let(onOpenCustomizer) },
                            modifier = Modifier.weight(2f)
                        )
                        CandidateProfileQuotaCard(
                            state = state,
                            onGoToResume = onGoToResume,
                            onEditTargetRoles = onEditTargetRoles,
                            onResetTargetRoles = onResetTargetRoles,
                            onRefreshFeed = onRefreshFeed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        BestMatchSpotlightCard(
                            hasProfileSignals = hasResume || hasExtraSkills || state.profile.targetRoles.isNotEmpty(),
                            bestJob = bestMatchJob,
                            alreadyApplied = bestMatchJob?.let {
                                "${it.company.lowercase(Locale.US)}::${it.title.lowercase(Locale.US)}" in appliedSignatures
                            } == true,
                            onGoToResume = onGoToResume,
                            onOpenDetail = { bestMatchJob?.let(onOpenJobDetail) },
                            onCustomize = { bestMatchJob?.let(onOpenCustomizer) }
                        )
                        CandidateProfileQuotaCard(
                            state = state,
                            onGoToResume = onGoToResume,
                            onEditTargetRoles = onEditTargetRoles,
                            onResetTargetRoles = onResetTargetRoles,
                            onRefreshFeed = onRefreshFeed
                        )
                    }
                }
            }

            // Multi-Filter Engine Bar
            item {
                MultiFilterEngineBar(
                    searchQuery = state.searchQuery,
                    selectedCategory = state.roleCategory,
                    selectedTier = state.matchTier,
                    selectedTechFilters = state.selectedTechFilters,
                    onSearchChange = onSearchChange,
                    onSelectRoleCategory = onSelectRoleCategory,
                    onSelectMatchTier = onSelectMatchTier,
                    onToggleTechFilter = onToggleTechFilter,
                    onResetFilters = onResetFilters
                )
            }

            // Ranking Priority Summary Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Showing ${filteredJobs.size} remote opportunities (Targets -> Skills -> Accessible)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate400
                    )
                }
            }

            // Jobs Grid / Empty State
            if (filteredJobs.isEmpty()) {
                item {
                    GlassPanelCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = "No matching jobs",
                                tint = Slate500,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No remote jobs match those exact filters",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Try clearing a tech stack chip or switching Match Tier back to All Ranked Jobs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                            Button(
                                onClick = onResetFilters,
                                colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Reset Filters")
                            }
                        }
                    }
                }
            } else if (isTwoColGrid) {
                val rows = filteredJobs.chunked(2)
                items(rows.size) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { job ->
                            RemoteJobCard(
                                job = job,
                                showScore = hasResume || hasExtraSkills || state.profile.targetRoles.isNotEmpty(),
                                isApplied = "${job.company.lowercase(Locale.US)}::${job.title.lowercase(Locale.US)}" in appliedSignatures,
                                onOpenDetail = { onOpenJobDetail(job) },
                                onCustomize = { onOpenCustomizer(job) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(filteredJobs.size, key = { filteredJobs[it].id }) { idx ->
                    val job = filteredJobs[idx]
                    RemoteJobCard(
                        job = job,
                        showScore = hasResume || hasExtraSkills || state.profile.targetRoles.isNotEmpty(),
                        isApplied = "${job.company.lowercase(Locale.US)}::${job.title.lowercase(Locale.US)}" in appliedSignatures,
                        onOpenDetail = { onOpenJobDetail(job) },
                        onCustomize = { onOpenCustomizer(job) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LowDemandingSkillsGuidanceBanner(
    onGoToResume: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Sky400.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, Sky400.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = Sky300,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Accessible Roles Elevated for Your Profile",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Sky300
                )
                Text(
                    text = "Since your resume currently lists fewer high-demand technical tags, generic least-skill remote jobs are boosted right after your target/skill matches. Add Extra Skills anytime to unlock cross-domain roles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate300
                )
            }
            TextButton(
                onClick = onGoToResume,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Add Skills", color = Sky300, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun BestMatchSpotlightCard(
    hasProfileSignals: Boolean,
    bestJob: RemoteJobUi?,
    alreadyApplied: Boolean,
    onGoToResume: () -> Unit,
    onOpenDetail: () -> Unit,
    onCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("best_match_spotlight_card")
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Slate900, Color(0xFF0A241E))
                    )
                )
                .padding(18.dp)
        ) {
            if (bestJob == null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "SETUP NEEDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = Amber400
                    )
                    Text(
                        text = "Add Target Roles or Resume to Rank Remote Opportunities",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Button(
                        onClick = onGoToResume,
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Open Resume & Skills")
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Emerald500.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = Emerald300,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (hasProfileSignals) {
                                            "#1 TOP RANKED (${bestJob.previewMatchScore}%)"
                                        } else {
                                            "ACCESSIBLE START ROLE"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Emerald300
                                    )
                                }
                            }
                            PriorityTierPill(tier = bestJob.priorityTier)
                        }
                        Text(
                            text = bestJob.compensation,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Emerald400
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = bestJob.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Text(
                            text = "${bestJob.company} • ${bestJob.location} • via ${bestJob.source}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Indigo300
                        )
                    }

                    Text(
                        text = bestJob.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate300
                    )

                    HorizontalDivider(color = Slate800)

                    val spotlightTags = (bestJob.matchedTags + bestJob.extraMatchedTags).ifEmpty { bestJob.tags }
                    MonoTagChipRow(
                        tags = spotlightTags,
                        highlightColor = Emerald300,
                        highlightContainer = Emerald500.copy(alpha = 0.15f),
                        highlightBorder = Emerald500.copy(alpha = 0.35f),
                        prefix = if (bestJob.matchedTags.isNotEmpty() || bestJob.extraMatchedTags.isNotEmpty()) "✓ " else ""
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenDetail,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Slate700),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Slate900,
                                contentColor = Slate200
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("best_match_jd_button")
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Full JD", style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = onCustomize,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (alreadyApplied) Slate800 else Emerald500,
                                contentColor = if (alreadyApplied) Emerald400 else Slate950
                            ),
                            border = if (alreadyApplied) BorderStroke(1.dp, Emerald500.copy(alpha = 0.4f)) else null,
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                                .testTag("best_match_customize_button")
                        ) {
                            Icon(
                                imageVector = if (alreadyApplied) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (alreadyApplied) "Applied • Re-Edit CV" else "Edit CV & Apply",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CandidateProfileQuotaCard(
    state: RemotePulseUiState,
    onGoToResume: () -> Unit,
    onEditTargetRoles: () -> Unit,
    onResetTargetRoles: () -> Unit,
    onRefreshFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extraPills = remember(state.profile.versatilityTags) {
        JobMatchingEngine.parseCommaSkills(state.profile.versatilityTags)
    }

    GlassPanelCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CANDIDATE PROFILE",
                style = MaterialTheme.typography.labelSmall,
                color = Indigo400
            )
            TextButton(
                onClick = onGoToResume,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = Slate400)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", style = MaterialTheme.typography.labelMedium, color = Slate400)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Indigo500.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, Indigo500.copy(alpha = 0.45f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = state.profile.initials,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Indigo300
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.profile.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = state.profile.headline,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Target Roles:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = Slate400
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.profile.targetRoles.isNotEmpty()) {
                    TextButton(
                        onClick = onResetTargetRoles,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("reset_target_roles_button")
                    ) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            color = Amber400
                        )
                    }
                }
                TextButton(
                    onClick = onEditTargetRoles,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (state.profile.targetRoles.isEmpty()) "+ Set Targets" else "Update",
                        style = MaterialTheme.typography.labelMedium,
                        color = Emerald400
                    )
                }
            }
        }

        if (state.profile.targetRoles.isEmpty()) {
            Text(
                text = "Skipped — ranking by resume & extra skills.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500
            )
        } else {
            MonoTagChipRow(
                tags = state.profile.targetRoles,
                highlightColor = Emerald300,
                highlightContainer = Emerald500.copy(alpha = 0.14f),
                highlightBorder = Emerald500.copy(alpha = 0.35f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Extra Cross-Domain Skills:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = Slate400
            )
            TextButton(
                onClick = onGoToResume,
                modifier = Modifier.height(48.dp)
            ) {
                Text("+ Edit Skills", style = MaterialTheme.typography.labelMedium, color = Indigo400)
            }
        }

        if (extraPills.isEmpty()) {
            Text(
                text = "No extra cross-domain skills added yet.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500
            )
        } else {
            MonoTagChipRow(tags = extraPills)
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Slate800)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Today's Applications",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
                Text(
                    text = "${state.profile.appliedTodayCount} of ${state.profile.dailyTarget} Daily Goal",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            OutlinedButton(
                onClick = onRefreshFeed,
                enabled = !state.isRefreshingJobs,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Slate700),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Slate800,
                    contentColor = Slate200
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("resurf_web_button")
            ) {
                if (state.isRefreshingJobs) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Indigo400)
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp), tint = Indigo400)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isRefreshingJobs) "Surfing..." else "Re-Surf Web",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultiFilterEngineBar(
    searchQuery: String,
    selectedCategory: RoleCategoryOption,
    selectedTier: MatchTierOption,
    selectedTechFilters: Set<String>,
    onSearchChange: (String) -> Unit,
    onSelectRoleCategory: (RoleCategoryOption) -> Unit,
    onSelectMatchTier: (MatchTierOption) -> Unit,
    onToggleTechFilter: (String) -> Unit,
    onResetFilters: () -> Unit
) {
    var categoryExpanded by remember { mutableStateOf(false) }
    var tierExpanded by remember { mutableStateOf(false) }

    GlassPanelCard {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    "Search roles, companies (Google, Stripe, GitLab), or skills...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Slate500
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Slate400)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Slate950,
                unfocusedContainerColor = Slate950,
                focusedBorderColor = Indigo500,
                unfocusedBorderColor = Slate800,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("job_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                OutlinedButton(
                    onClick = { categoryExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate800),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Slate950,
                        contentColor = Slate200
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(selectedCategory.label, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Rounded.ExpandMore, contentDescription = "Select role category", modifier = Modifier.size(16.dp))
                }
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                    modifier = Modifier.background(Slate900)
                ) {
                    RoleCategoryOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label, color = Color.White) },
                            onClick = {
                                onSelectRoleCategory(option)
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            Box {
                OutlinedButton(
                    onClick = { tierExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate800),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Slate950,
                        contentColor = Slate200
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(selectedTier.label, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Rounded.ExpandMore, contentDescription = "Select match tier", modifier = Modifier.size(16.dp))
                }
                DropdownMenu(
                    expanded = tierExpanded,
                    onDismissRequest = { tierExpanded = false },
                    modifier = Modifier.background(Slate900)
                ) {
                    MatchTierOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label, color = Color.White) },
                            onClick = {
                                onSelectMatchTier(option)
                                tierExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onResetFilters,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Slate700.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Slate800.copy(alpha = 0.8f),
                    contentColor = Slate300
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("reset_filters_button")
            ) {
                Text("Reset", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Rounded.Memory, contentDescription = null, tint = Indigo400, modifier = Modifier.size(15.dp))
            Text(
                text = "Domain & Skill Filters:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = Slate400
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UiPlaceholderCatalog.coreTechChips.forEach { tech ->
                val active = tech in selectedTechFilters
                FilterChip(
                    selected = active,
                    onClick = { onToggleTechFilter(tech) },
                    label = {
                        Text(
                            text = tech,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Slate950,
                        labelColor = Slate300,
                        selectedContainerColor = Indigo600,
                        selectedLabelColor = Color.White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = Slate800,
                        selectedBorderColor = Indigo500
                    ),
                    modifier = Modifier.testTag("tech_chip_${tech.lowercase().replace("/", "_").replace(" ", "_")}")
                )
            }
        }
    }
}

@Composable
private fun RemoteJobCard(
    job: RemoteJobUi,
    showScore: Boolean,
    isApplied: Boolean,
    onOpenDetail: () -> Unit,
    onCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanelCard(modifier = modifier.testTag("job_card_${job.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PriorityTierPill(tier = job.priorityTier)
                Text(
                    text = "${job.company} • ${job.location} • ${job.postedDaysAgo}d ago",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = Indigo400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (showScore) {
                MatchScoreBadge(score = job.previewMatchScore, tier = job.priorityTier)
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Slate800
                ) {
                    Text(
                        text = if (job.skillDemandCount <= 3) "Accessible" else "Open",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate300,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = job.summary,
            style = MaterialTheme.typography.bodySmall,
            color = Slate300,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        if (job.extraMatchedTags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Unlocked via Extra Skills: ${job.extraMatchedTags.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = Amber300
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        MonoTagChipRow(
            tags = job.tags,
            highlightedTags = (job.matchedTags + job.extraMatchedTags).toSet()
        )

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Slate800)
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.compensation,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Slate200
                )
                Text(
                    text = "via ${job.source}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Slate500
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetail,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate700),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Slate950,
                        contentColor = Slate200
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("job_detail_button_${job.id}")
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Full JD", style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = onCustomize,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isApplied) Emerald500.copy(alpha = 0.16f) else Indigo600,
                        contentColor = if (isApplied) Emerald300 else Color.White
                    ),
                    border = if (isApplied) BorderStroke(1.dp, Emerald500.copy(alpha = 0.35f)) else null,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("job_customize_button_${job.id}")
                ) {
                    Icon(
                        imageVector = if (isApplied) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isApplied) "Tracked • Edit CV" else "Edit CV & Apply",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}
