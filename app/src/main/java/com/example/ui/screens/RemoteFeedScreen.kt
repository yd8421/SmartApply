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
import com.example.ui.theme.Azure600
import com.example.ui.theme.Azure700
import com.example.ui.theme.AzureBorder
import com.example.ui.theme.AzureSoft
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.CobaltBorder
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.Mint600
import com.example.ui.theme.Mint700
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WarmAmber700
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

            item {
                Text(
                    text = "Showing ${filteredJobs.size} remote opportunities (Targets -> Skills -> Accessible)",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted
                )
            }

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
                                tint = InkMuted,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No remote jobs match those filters",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary
                            )
                            Text(
                                text = "Clear a skill chip or tap Reset to refresh all ranked opportunities.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Button(
                                onClick = onResetFilters,
                                colors = ButtonDefaults.buttonColors(containerColor = Cobalt600, contentColor = PureWhite),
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
        color = AzureSoft,
        border = BorderStroke(1.dp, AzureBorder),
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
                tint = Azure600,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Accessible Roles Elevated",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Azure700
                )
                Text(
                    text = "Least-skill remote jobs are surfaced right after your matched roles. Add Extra Skills anytime for cross-domain roles.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
            TextButton(
                onClick = onGoToResume,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Add Skills", color = Cobalt700, style = MaterialTheme.typography.labelLarge)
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
        color = PureWhite,
        border = BorderStroke(1.dp, MintBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("best_match_spotlight_card")
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(PureWhite, MintSoft.copy(alpha = 0.7f))
                    )
                )
                .padding(18.dp)
        ) {
            if (bestJob == null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "SETUP NEEDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmber700
                    )
                    Text(
                        text = "Add Target Roles or Resume to Rank Remote Jobs",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary
                    )
                    Button(
                        onClick = onGoToResume,
                        colors = ButtonDefaults.buttonColors(containerColor = Cobalt600, contentColor = PureWhite),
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
                                color = MintSoft,
                                border = BorderStroke(1.dp, MintBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = Mint700,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (hasProfileSignals) {
                                            "#1 TOP MATCH (${bestJob.previewMatchScore}%)"
                                        } else {
                                            "ACCESSIBLE ROLE"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Mint700
                                    )
                                }
                            }
                            PriorityTierPill(tier = bestJob.priorityTier)
                        }
                        Text(
                            text = bestJob.compensation,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Mint700
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = bestJob.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkPrimary
                        )
                        Text(
                            text = "${bestJob.company} • ${bestJob.location} • via ${bestJob.source}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Cobalt700
                        )
                    }

                    Text(
                        text = bestJob.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    HorizontalDivider(color = BorderHairline)

                    val spotlightTags = (bestJob.matchedTags + bestJob.extraMatchedTags).ifEmpty { bestJob.tags }
                    MonoTagChipRow(
                        tags = spotlightTags,
                        highlightColor = Mint700,
                        highlightContainer = MintSoft,
                        highlightBorder = MintBorder,
                        prefix = if (bestJob.matchedTags.isNotEmpty() || bestJob.extraMatchedTags.isNotEmpty()) "✓ " else ""
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenDetail,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PureWhite,
                                contentColor = InkPrimary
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
                                containerColor = if (alreadyApplied) MintSoft else Mint600,
                                contentColor = if (alreadyApplied) Mint700 else PureWhite
                            ),
                            border = if (alreadyApplied) BorderStroke(1.dp, MintBorder) else null,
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
                color = Cobalt700
            )
            TextButton(
                onClick = onGoToResume,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = InkSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CobaltSoft,
                border = BorderStroke(1.dp, CobaltBorder),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = state.profile.initials,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Cobalt700
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.profile.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Text(
                    text = state.profile.headline,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Target Roles:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = InkSecondary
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
                            color = WarmAmber700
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
                        color = Mint700
                    )
                }
            }
        }

        if (state.profile.targetRoles.isEmpty()) {
            Text(
                text = "None set — ranking by resume & extra skills.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        } else {
            MonoTagChipRow(
                tags = state.profile.targetRoles,
                highlightColor = Mint700,
                highlightContainer = MintSoft,
                highlightBorder = MintBorder
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Extra Cross-Domain Skills:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = InkSecondary
            )
            TextButton(
                onClick = onGoToResume,
                modifier = Modifier.height(48.dp)
            ) {
                Text("+ Edit", style = MaterialTheme.typography.labelMedium, color = Cobalt700)
            }
        }

        if (extraPills.isEmpty()) {
            Text(
                text = "No extra skills added yet.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        } else {
            MonoTagChipRow(tags = extraPills)
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = BorderHairline)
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
                    color = InkMuted
                )
                Text(
                    text = "${state.profile.appliedTodayCount} of ${state.profile.dailyTarget} Daily Goal",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
            }
            OutlinedButton(
                onClick = onRefreshFeed,
                enabled = !state.isRefreshingJobs,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceMuted,
                    contentColor = InkPrimary
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("resurf_web_button")
            ) {
                if (state.isRefreshingJobs) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Cobalt600)
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp), tint = Cobalt600)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isRefreshingJobs) "Surfing..." else "Refresh Feed",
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
                    "Search remote roles, companies, or skills...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = InkMuted
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = SurfaceMuted,
                focusedBorderColor = Cobalt600,
                unfocusedBorderColor = BorderHairline,
                focusedTextColor = InkPrimary,
                unfocusedTextColor = InkPrimary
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
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceMuted,
                        contentColor = InkPrimary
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
                    modifier = Modifier.background(PureWhite)
                ) {
                    RoleCategoryOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label, color = InkPrimary) },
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
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceMuted,
                        contentColor = InkPrimary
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
                    modifier = Modifier.background(PureWhite)
                ) {
                    MatchTierOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label, color = InkPrimary) },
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
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = InkSecondary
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
            Icon(Icons.Rounded.Memory, contentDescription = null, tint = Cobalt600, modifier = Modifier.size(15.dp))
            Text(
                text = "Skill Filters:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = InkSecondary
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
                        containerColor = SurfaceMuted,
                        labelColor = InkSecondary,
                        selectedContainerColor = Cobalt600,
                        selectedLabelColor = PureWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = BorderHairline,
                        selectedBorderColor = Cobalt600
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
                    color = Cobalt700,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (showScore) {
                MatchScoreBadge(score = job.previewMatchScore, tier = job.priorityTier)
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceMuted,
                    border = BorderStroke(1.dp, BorderHairline)
                ) {
                    Text(
                        text = if (job.skillDemandCount <= 3) "Accessible" else "Open",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = job.summary,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        if (job.extraMatchedTags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Unlocked via Extra Skills: ${job.extraMatchedTags.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = WarmAmber700
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        MonoTagChipRow(
            tags = job.tags,
            highlightedTags = (job.matchedTags + job.extraMatchedTags).toSet()
        )

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = BorderHairline)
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
                    color = InkPrimary
                )
                Text(
                    text = "via ${job.source}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = InkMuted
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDetail,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhite,
                        contentColor = InkPrimary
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
                        containerColor = if (isApplied) MintSoft else Cobalt600,
                        contentColor = if (isApplied) Mint700 else PureWhite
                    ),
                    border = if (isApplied) BorderStroke(1.dp, MintBorder) else null,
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
