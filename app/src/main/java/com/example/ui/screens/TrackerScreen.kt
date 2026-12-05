package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ApplicationStatus
import com.example.model.RemotePulseUiState
import com.example.model.TrackedApplicationUi
import com.example.ui.components.GlassPanelCard
import com.example.ui.theme.Azure700
import com.example.ui.theme.AzureBorder
import com.example.ui.theme.AzureSoft
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.CobaltBorder
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.Coral600
import com.example.ui.theme.Coral700
import com.example.ui.theme.CoralBorder
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Mint600
import com.example.ui.theme.Mint700
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WarmAmber600
import com.example.ui.theme.WarmAmber700
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrackerScreen(
    state: RemotePulseUiState,
    onSelectStatusFilter: (ApplicationStatus) -> Unit,
    onRetentionDaysChange: (Int) -> Unit,
    onToggleAutoPurge: (Boolean) -> Unit,
    onPurgeStale: () -> Unit,
    onOpenManualAddModal: () -> Unit,
    onToggleRoundDone: (TrackedApplicationUi, Int) -> Unit,
    onSelectRound: (String, Int) -> Unit,
    onReExtractLoop: (TrackedApplicationUi) -> Unit,
    onMarkPassed: (TrackedApplicationUi) -> Unit,
    onMarkRejected: (TrackedApplicationUi) -> Unit,
    onViewOutcomeFeedback: (TrackedApplicationUi) -> Unit,
    onDeleteApp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val retention = state.profile.retentionDays
    val staleCount = remember(state.trackedApps, retention) {
        state.trackedApps.count { it.appliedDaysAgo > retention }
    }
    val filteredApps = remember(state.trackedApps, state.trackerFilter) {
        state.trackedApps.filter { app ->
            state.trackerFilter == ApplicationStatus.ALL || app.status == state.trackerFilter
        }
    }

    var daysText by remember(retention) { mutableStateOf(retention.toString()) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1140.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassPanelCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Layers, contentDescription = null, tint = Cobalt600, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Company Hiring Loop Tracker",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tracks exact company rounds, provides step-by-step insights, and dismisses stale applications after X days.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceMuted,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Coral600, modifier = Modifier.size(18.dp))
                                Text("Dismiss >", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                OutlinedTextField(
                                    value = daysText,
                                    onValueChange = { input ->
                                        val digits = input.filter(Char::isDigit).take(3)
                                        daysText = digits
                                        digits.toIntOrNull()?.let { onRetentionDaysChange(it) }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = PureWhite,
                                        unfocusedContainerColor = PureWhite,
                                        focusedBorderColor = Cobalt600,
                                        unfocusedBorderColor = BorderSubtle,
                                        focusedTextColor = InkPrimary,
                                        unfocusedTextColor = InkPrimary
                                    ),
                                    modifier = Modifier
                                        .width(68.dp)
                                        .testTag("retention_days_input")
                                )
                                Text("days", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                Spacer(modifier = Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = onPurgeStale,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CoralBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = CoralSoft,
                                        contentColor = Coral700
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("purge_old_apps_button")
                                ) {
                                    Text("Dismiss ($staleCount)", style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(30, 60, 90).forEach { preset ->
                                    val active = retention == preset
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            daysText = preset.toString()
                                            onRetentionDaysChange(preset)
                                        },
                                        label = { Text("${preset}d preset", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = PureWhite,
                                            labelColor = InkSecondary,
                                            selectedContainerColor = Cobalt600,
                                            selectedLabelColor = PureWhite
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = active,
                                            borderColor = BorderHairline,
                                            selectedBorderColor = Cobalt600
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = state.profile.autoPurgeOnLoad,
                                onCheckedChange = onToggleAutoPurge,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Cobalt600,
                                    uncheckedColor = InkMuted
                                )
                            )
                            Text(
                                text = "Auto-dismiss stale on load",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }

                        Button(
                            onClick = onOpenManualAddModal,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Cobalt600,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("track_external_job_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Track External Job", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ApplicationStatus.entries) { status ->
                        val active = state.trackerFilter == status
                        FilterChip(
                            selected = active,
                            onClick = { onSelectStatusFilter(status) },
                            label = {
                                Text(
                                    text = status.label,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PureWhite,
                                labelColor = InkSecondary,
                                selectedContainerColor = Cobalt600,
                                selectedLabelColor = PureWhite
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = BorderHairline,
                                selectedBorderColor = Cobalt600
                            )
                        )
                    }
                }
            }

            if (filteredApps.isEmpty()) {
                item {
                    GlassPanelCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Inbox, contentDescription = null, tint = InkMuted, modifier = Modifier.size(36.dp))
                            Text("No applications in this category", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(
                                text = "Apply from the Remote Feed or log an external role above to extract its hiring rounds.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredApps, key = { it.id }) { app ->
                    TrackedApplicationCard(
                        app = app,
                        retentionDays = retention,
                        onToggleRoundDone = { idx -> onToggleRoundDone(app, idx) },
                        onSelectRound = { idx -> onSelectRound(app.id, idx) },
                        onReExtract = { onReExtractLoop(app) },
                        onMarkPassed = { onMarkPassed(app) },
                        onMarkRejected = { onMarkRejected(app) },
                        onViewFeedback = { onViewOutcomeFeedback(app) },
                        onDelete = { onDeleteApp(app.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackedApplicationCard(
    app: TrackedApplicationUi,
    retentionDays: Int,
    onToggleRoundDone: (Int) -> Unit,
    onSelectRound: (Int) -> Unit,
    onReExtract: () -> Unit,
    onMarkPassed: () -> Unit,
    onMarkRejected: () -> Unit,
    onViewFeedback: () -> Unit,
    onDelete: () -> Unit
) {
    val isStale = app.appliedDaysAgo > retentionDays
    val doneCount = app.rounds.count { it.done }
    val selectedRound = app.rounds.getOrNull(app.selectedRoundIndex) ?: app.rounds.firstOrNull()

    val (statusLabel, statusTint, statusBorder) = when (app.outcomeStatus) {
        "PASSED" -> Triple("Passed / Offer", Mint700, MintBorder)
        "REJECTED" -> Triple("Didn't Pass", Coral700, CoralBorder)
        else -> Triple("$doneCount/${app.totalCompanyRounds} Rounds Done", Azure700, AzureBorder)
    }

    GlassPanelCard(
        borderColor = when {
            isStale -> CoralBorder
            app.outcomeStatus == "PASSED" -> MintBorder
            app.outcomeStatus == "REJECTED" -> WarmAmberBorder
            else -> BorderHairline
        },
        containerColor = if (isStale) CoralSoft.copy(alpha = 0.55f) else PureWhite,
        modifier = Modifier.testTag("tracked_app_card_${app.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = app.company,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (app.roundTitlesExtracted) CobaltSoft else SurfaceMuted,
                        border = BorderStroke(
                            1.dp,
                            if (app.roundTitlesExtracted) CobaltBorder else BorderHairline
                        )
                    ) {
                        Text(
                            text = app.extractionType,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (app.roundTitlesExtracted) Cobalt700 else InkMuted,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = app.role,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = buildString {
                            append("Applied ")
                            append(if (app.appliedDaysAgo == 0) "Today" else "${app.appliedDaysAgo}d ago")
                            if (isStale) append(" • Exceeds ${retentionDays}d limit")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isStale) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (isStale) Coral700 else InkMuted
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, statusBorder)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = statusTint,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onReExtract,
                    enabled = !app.isExtractingLoop,
                    modifier = Modifier.size(48.dp)
                ) {
                    if (app.isExtractingLoop) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Cobalt600)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Re-extract company rounds", tint = Cobalt600)
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_app_${app.id}")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Dismiss application", tint = InkMuted)
                }
            }
        }

        if (app.isExtractingLoop) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CobaltSoft,
                border = BorderStroke(1.dp, CobaltBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Cobalt600)
                    Text(
                        text = "Extracting interview loop & insights for ${app.company}...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Cobalt700
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceMuted,
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INTERVIEW STEPS (${app.totalCompanyRounds} ROUNDS)",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                    Text(
                        text = "Tap step for tip",
                        style = MaterialTheme.typography.labelSmall,
                        color = Cobalt700
                    )
                }

                app.rounds.forEachIndexed { idx, round ->
                    val isSelected = idx == app.selectedRoundIndex
                    val isFailed = round.status == "REJECTED"
                    val rowBg = when {
                        isFailed -> CoralSoft
                        isSelected -> CobaltSoft
                        round.done -> MintSoft
                        else -> PureWhite
                    }
                    val rowBorder = when {
                        isFailed -> CoralBorder
                        isSelected -> Cobalt600
                        round.done -> MintBorder
                        else -> BorderHairline
                    }

                    Surface(
                        onClick = { onSelectRound(idx) },
                        shape = RoundedCornerShape(10.dp),
                        color = rowBg,
                        border = BorderStroke(1.dp, rowBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("round_row_${app.id}_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = round.done,
                                onCheckedChange = { onToggleRoundDone(idx) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Mint600,
                                    uncheckedColor = InkMuted,
                                    checkmarkColor = PureWhite
                                ),
                                modifier = Modifier.testTag("round_checkbox_${app.id}_$idx")
                            )
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = if (round.done) Mint700 else Cobalt700
                            )
                            Text(
                                text = round.title,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    textDecoration = if (round.done) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (isFailed) Coral700 else if (round.done) Mint700 else InkPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    isFailed -> "FAILED"
                                    round.done -> "DONE"
                                    round.status == "IN_PROGRESS" -> "ACTIVE"
                                    else -> "NEXT"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = when {
                                    isFailed -> Coral700
                                    round.done -> Mint700
                                    round.status == "IN_PROGRESS" -> Azure700
                                    else -> InkMuted
                                }
                            )
                        }
                    }
                }

                if (selectedRound != null) {
                    HorizontalDivider(color = BorderHairline)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, CobaltBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = WarmAmber600,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Prep Insight • ${selectedRound.title}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Cobalt700
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = selectedRound.insightTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (app.outcomeStatus == "ACTIVE") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onMarkPassed,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintSoft,
                        contentColor = Mint700
                    ),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mark_passed_${app.id}")
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Passed Loop", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }

                OutlinedButton(
                    onClick = onMarkRejected,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CoralBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CoralSoft,
                        contentColor = Coral700
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mark_rejected_${app.id}")
                ) {
                    Icon(Icons.Rounded.HeartBroken, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Didn't Pass", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        } else {
            val isPassed = app.outcomeStatus == "PASSED"
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isPassed) MintSoft else WarmAmberSoft,
                border = BorderStroke(
                    1.dp,
                    if (isPassed) MintBorder else WarmAmberBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isPassed) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isPassed) Mint600 else WarmAmber600,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isPassed) "Loop Passed! Congratulations!" else "Feedback & Encouragement Ready",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isPassed) Mint700 else WarmAmber700
                        )
                    }
                    TextButton(
                        onClick = onViewFeedback,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("view_outcome_feedback_${app.id}")
                    ) {
                        Text(
                            text = "Read",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Cobalt700
                        )
                    }
                }
            }
        }
    }
}
