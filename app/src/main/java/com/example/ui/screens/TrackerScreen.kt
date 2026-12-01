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
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Indigo300
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo600
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Rose300
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose500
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
            // Tracker Header & Configurable Auto-Dismiss Controls (Step 8)
            item {
                GlassPanelCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Layers, contentDescription = null, tint = Indigo400, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Company Hiring Loop Tracker",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tracks exact company interview rounds extracted in parallel after applying, surfaces stage prep insights, and dismisses stale applications after X days.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Slate950.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Slate800),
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
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Rose400, modifier = Modifier.size(18.dp))
                                Text("Dismiss >", style = MaterialTheme.typography.bodySmall, color = Slate300)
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
                                        focusedContainerColor = Slate900,
                                        unfocusedContainerColor = Slate900,
                                        focusedBorderColor = Indigo500,
                                        unfocusedBorderColor = Slate700,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .width(68.dp)
                                        .testTag("retention_days_input")
                                )
                                Text("days", style = MaterialTheme.typography.bodySmall, color = Slate400)
                                Spacer(modifier = Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = onPurgeStale,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Rose500.copy(alpha = 0.35f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Rose500.copy(alpha = 0.15f),
                                        contentColor = Rose300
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
                                            containerColor = Slate900,
                                            labelColor = Slate300,
                                            selectedContainerColor = Indigo600,
                                            selectedLabelColor = Color.White
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = active,
                                            borderColor = Slate800,
                                            selectedBorderColor = Indigo400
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
                                    checkedColor = Indigo500,
                                    uncheckedColor = Slate500
                                )
                            )
                            Text(
                                text = "Auto-dismiss stale on load",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate300
                            )
                        }

                        Button(
                            onClick = onOpenManualAddModal,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Indigo600,
                                contentColor = Color.White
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

            // Status Filter Pills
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
                                containerColor = Slate900,
                                labelColor = Slate300,
                                selectedContainerColor = Indigo600,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = Slate800,
                                selectedBorderColor = Indigo500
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
                            Icon(Icons.Rounded.Inbox, contentDescription = null, tint = Slate500, modifier = Modifier.size(36.dp))
                            Text("No applications in this category", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(
                                text = "Apply from the Remote Feed or log an external role above to auto-extract its hiring rounds.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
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
        "PASSED" -> Triple("Passed / Offer", Emerald300, Emerald500.copy(alpha = 0.45f))
        "REJECTED" -> Triple("Didn't Pass", Rose300, Rose500.copy(alpha = 0.45f))
        else -> Triple("$doneCount/${app.totalCompanyRounds} Rounds Done", Sky300, Sky400.copy(alpha = 0.38f))
    }

    GlassPanelCard(
        borderColor = when {
            isStale -> Rose500.copy(alpha = 0.45f)
            app.outcomeStatus == "PASSED" -> Emerald500.copy(alpha = 0.5f)
            app.outcomeStatus == "REJECTED" -> Amber500.copy(alpha = 0.4f)
            else -> Slate700.copy(alpha = 0.6f)
        },
        containerColor = if (isStale) Color(0xFF1A0F18) else Slate900.copy(alpha = 0.9f),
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
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (app.roundTitlesExtracted) Indigo500.copy(alpha = 0.16f) else Slate800,
                        border = BorderStroke(
                            1.dp,
                            if (app.roundTitlesExtracted) Indigo500.copy(alpha = 0.35f) else Slate700
                        )
                    ) {
                        Text(
                            text = app.extractionType,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (app.roundTitlesExtracted) Indigo300 else Slate400,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = app.role,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate300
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
                        color = if (isStale) Rose400 else Slate400
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Slate950,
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
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Indigo400)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Re-extract company rounds", tint = Indigo300)
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_app_${app.id}")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Dismiss application", tint = Slate400)
                }
            }
        }

        if (app.isExtractingLoop) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Indigo500.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Indigo500.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Indigo300)
                    Text(
                        text = "Extracting exact interview loop & public insights for ${app.company}...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Indigo300
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Exact Company Rounds Checklist + Tap-to-View Insights (Steps 7 & 8)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Slate950.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, Slate800),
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
                        text = "COMPANY INTERVIEW STEPS (${app.totalCompanyRounds} ROUNDS)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                    Text(
                        text = "Tap step for prep tip",
                        style = MaterialTheme.typography.labelSmall,
                        color = Indigo400
                    )
                }

                app.rounds.forEachIndexed { idx, round ->
                    val isSelected = idx == app.selectedRoundIndex
                    val isFailed = round.status == "REJECTED"
                    val rowBg = when {
                        isFailed -> Rose500.copy(alpha = 0.14f)
                        isSelected -> Indigo600.copy(alpha = 0.22f)
                        round.done -> Emerald500.copy(alpha = 0.1f)
                        else -> Slate900
                    }
                    val rowBorder = when {
                        isFailed -> Rose500.copy(alpha = 0.45f)
                        isSelected -> Indigo400
                        round.done -> Emerald500.copy(alpha = 0.35f)
                        else -> Slate800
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
                                    checkedColor = Emerald500,
                                    uncheckedColor = Slate500,
                                    checkmarkColor = Slate950
                                ),
                                modifier = Modifier.testTag("round_checkbox_${app.id}_$idx")
                            )
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = if (round.done) Emerald300 else Indigo300
                            )
                            Text(
                                text = round.title,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    textDecoration = if (round.done) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (isFailed) Rose300 else if (round.done) Emerald300 else Color.White,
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
                                    isFailed -> Rose300
                                    round.done -> Emerald400
                                    round.status == "IN_PROGRESS" -> Sky300
                                    else -> Slate500
                                }
                            )
                        }
                    }
                }

                if (selectedRound != null) {
                    HorizontalDivider(color = Slate800)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Indigo500.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Indigo500.copy(alpha = 0.3f)),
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
                                tint = Amber300,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Prep Insight • ${selectedRound.title}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Indigo300
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = selectedRound.insightTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate200
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Step 9: Outcome Actions (Passed Congratulations / Failed Positive Reaffirmation)
        if (app.outcomeStatus == "ACTIVE") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onMarkPassed,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald500.copy(alpha = 0.18f),
                        contentColor = Emerald300
                    ),
                    border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.45f)),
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
                    border = BorderStroke(1.dp, Rose500.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Rose500.copy(alpha = 0.12f),
                        contentColor = Rose300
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
                color = if (isPassed) Emerald500.copy(alpha = 0.12f) else Amber500.copy(alpha = 0.12f),
                border = BorderStroke(
                    1.dp,
                    if (isPassed) Emerald500.copy(alpha = 0.4f) else Amber500.copy(alpha = 0.4f)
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
                            tint = if (isPassed) Emerald400 else Amber300,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isPassed) "Loop Passed! Congratulations!" else "Feedback & Encouragement Ready",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isPassed) Emerald300 else Amber300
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
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
