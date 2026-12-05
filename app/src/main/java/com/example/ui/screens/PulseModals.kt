package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JobMatchingEngine
import com.example.model.CustomizerModalUiState
import com.example.model.OutcomeDialogUiState
import com.example.model.RemoteJobUi
import com.example.ui.components.MatchScoreBadge
import com.example.ui.components.MonoTagChipRow
import com.example.ui.components.PriorityTierPill
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.Cobalt500
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.Coral700
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Mint500
import com.example.ui.theme.Mint600
import com.example.ui.theme.Mint700
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.Violet600
import com.example.ui.theme.Violet700
import com.example.ui.theme.VioletBorder
import com.example.ui.theme.VioletSoft
import com.example.ui.theme.WarmAmber600
import com.example.ui.theme.WarmAmber700
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberSoft

/**
 * Step 5: Full structured Job Description Modal Sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDescriptionDetailSheet(
    job: RemoteJobUi,
    isApplied: Boolean,
    onOpenEditCvAndApply: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
        contentColor = InkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PriorityTierPill(tier = job.priorityTier)
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = "${job.company} • ${job.location} • ${job.compensation}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = Cobalt700
                    )
                    Text(
                        text = "Source: ${job.source} • Posted ${job.postedDaysAgo}d ago",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close job description", tint = InkMuted)
                    }
                    MatchScoreBadge(score = job.previewMatchScore, tier = job.priorityTier)
                }
            }

            HorizontalDivider(color = BorderHairline)

            // Full Overview
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Description, contentDescription = null, tint = Cobalt600, modifier = Modifier.size(16.dp))
                Text("JOB OVERVIEW", style = MaterialTheme.typography.labelSmall, color = Cobalt600)
            }
            Text(
                text = job.fullDescription.ifBlank { job.summary },
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            if (job.responsibilities.isNotEmpty()) {
                Text("KEY RESPONSIBILITIES", style = MaterialTheme.typography.labelSmall, color = Mint700)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceMuted,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        job.responsibilities.forEach { bullet ->
                            Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                }
            }

            if (job.requirements.isNotEmpty()) {
                Text("REQUIREMENTS & QUALIFICATIONS", style = MaterialTheme.typography.labelSmall, color = WarmAmber700)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceMuted,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        job.requirements.forEach { bullet ->
                            Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }
                    }
                }
            }

            if (job.matchedTags.isNotEmpty()) {
                Text("Matched Resume Skills:", style = MaterialTheme.typography.labelMedium, color = Mint700)
                MonoTagChipRow(
                    tags = job.matchedTags,
                    highlightColor = Mint700,
                    highlightContainer = MintSoft,
                    highlightBorder = MintBorder,
                    prefix = "✓ "
                )
            }

            if (job.extraMatchedTags.isNotEmpty()) {
                Text("Bridgeable via Extra Skills:", style = MaterialTheme.typography.labelMedium, color = WarmAmber700)
                MonoTagChipRow(
                    tags = job.extraMatchedTags,
                    highlightColor = WarmAmber700,
                    highlightContainer = WarmAmberSoft,
                    highlightBorder = WarmAmberBorder,
                    prefix = "+ "
                )
            }

            if (job.missingTags.isNotEmpty()) {
                Text("Additional Role Keywords:", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                MonoTagChipRow(tags = job.missingTags)
            }

            HorizontalDivider(color = BorderHairline)

            if (job.url.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.url)))
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceMuted, contentColor = InkPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Open Original Job Link", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                }
            }

            Button(
                onClick = onOpenEditCvAndApply,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Cobalt600, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("jd_open_cv_editor_button")
            ) {
                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isApplied) "Open Editable CV (Tracked)" else "Customize Ready-to-Edit CV & Apply",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

/**
 * Step 6: Ready-to-Edit CV Screen with Extra Skill Toggles, AI Tailoring, Cloud Save & Apply
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResumeCustomizerModalSheet(
    modalState: CustomizerModalUiState,
    profileExtraSkillsCsv: String,
    onToggleExtraSkill: (String) -> Unit,
    onQuickTweakChange: (String) -> Unit,
    onResumeOutputChange: (String) -> Unit,
    onAiTailor: () -> Unit,
    onSaveTailoredCv: () -> Unit,
    onConfirmApplyAndTrack: () -> Unit,
    onNotifyToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val job = modalState.job ?: return
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var jdPreviewExpanded by remember { mutableStateOf(false) }

    val availableExtras = remember(profileExtraSkillsCsv, job.tags) {
        (JobMatchingEngine.parseCommaSkills(profileExtraSkillsCsv) + job.tags)
            .distinctBy { it.lowercase() }
            .take(16)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
        contentColor = InkPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Modal Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CobaltSoft
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = Cobalt600,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ready-to-Edit CV • ${job.company}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                        Text(
                            text = "${job.title} • ${job.previewMatchScore}% Fit",
                            style = MaterialTheme.typography.bodySmall,
                            color = Cobalt700
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close CV editor", tint = InkMuted)
                }
            }

            // Collapsible Target JD Preview
            Surface(
                onClick = { jdPreviewExpanded = !jdPreviewExpanded },
                shape = RoundedCornerShape(12.dp),
                color = SurfaceMuted,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Target Job Description (${job.tags.joinToString(", ")})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (jdPreviewExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle job description preview",
                            tint = InkMuted
                        )
                    }
                    if (jdPreviewExpanded) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = job.fullDescription.ifBlank { job.summary },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            // Extra Skills Toggles
            Text(
                text = "1. TOGGLE EXTRA SKILLS TO INJECT INTO CV",
                style = MaterialTheme.typography.labelSmall,
                color = Cobalt700
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                availableExtras.forEach { skill ->
                    val selected = modalState.selectedExtraSkills.any { it.equals(skill, ignoreCase = true) }
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleExtraSkill(skill) },
                        label = { Text(skill, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceMuted,
                            labelColor = InkSecondary,
                            selectedContainerColor = WarmAmberSoft,
                            selectedLabelColor = WarmAmber700
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BorderHairline,
                            selectedBorderColor = WarmAmberBorder
                        )
                    )
                }
            }

            // Strategy + AI Tailor Row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceMuted,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = modalState.rationaleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = modalState.quickTweakText,
                    onValueChange = onQuickTweakChange,
                    placeholder = { Text("Add specific project or tweak note...", color = InkSubtle) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceMuted,
                        unfocusedContainerColor = SurfaceMuted,
                        focusedBorderColor = Cobalt500,
                        unfocusedBorderColor = BorderHairline,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onAiTailor,
                    enabled = !modalState.isAiTailoring,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cobalt600,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("modal_retailor_button")
                ) {
                    if (modalState.isAiTailoring) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = PureWhite)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tailoring...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Tailor CV")
                    }
                }
            }

            if (!modalState.aiErrorMessage.isNullOrBlank()) {
                Text(
                    text = modalState.aiErrorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = Coral700
                )
            }

            HorizontalDivider(color = BorderHairline)

            // 2. Editable CV Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. EDITABLE CV FOR ${job.company.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Mint700
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(modalState.tailoredResumeText))
                            onNotifyToast("Tailored CV copied to clipboard!")
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceMuted, contentColor = InkPrimary),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onSaveTailoredCv,
                        enabled = !modalState.isSavingDraft,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MintBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MintSoft,
                            contentColor = Mint700
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("modal_save_cv_button")
                    ) {
                        if (modalState.isSavingDraft) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Mint700)
                        } else {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save CV", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            OutlinedTextField(
                value = modalState.tailoredResumeText,
                onValueChange = onResumeOutputChange,
                minLines = 10,
                maxLines = 16,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = InkPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceMuted,
                    unfocusedContainerColor = SurfaceMuted,
                    focusedBorderColor = Mint500,
                    unfocusedBorderColor = BorderHairline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("modal_tailored_resume_output")
            )

            // Company Loop Preview
            Surface(
                shape = RoundedCornerShape(12.dp),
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = Violet600, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Expected Rounds (Full Extraction Runs on Apply)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = VioletSoft,
                            border = BorderStroke(1.dp, VioletBorder)
                        ) {
                            Text(
                                text = modalState.loopSourceTag,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Violet700,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        modalState.roundsPreview.forEachIndexed { idx, roundTitle ->
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, BorderHairline)
                            ) {
                                Text(
                                    text = "${idx + 1}. $roundTitle",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (job.url.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.url)))
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceMuted, contentColor = InkPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Open Application Page", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                }
            }

            Surface(
                onClick = { if (!modalState.isSubmittingApply) onConfirmApplyAndTrack() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_apply_track_button")
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(Cobalt600, Mint600)))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (modalState.isSubmittingApply) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = PureWhite)
                            Text(
                                text = "Submitting & Starting Extraction...",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        } else {
                            Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Apply & Extract Company Loop",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Step 9: Congratulations or Positive Reaffirmation & Feedback Dialog
 */
@Composable
fun OutcomeFeedbackDialog(
    dialogState: OutcomeDialogUiState,
    onDismiss: () -> Unit
) {
    val passed = dialogState.passed
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        titleContentColor = InkPrimary,
        textContentColor = InkSecondary,
        icon = {
            Surface(
                shape = CircleShape,
                color = if (passed) MintSoft else WarmAmberSoft,
                border = BorderStroke(1.dp, if (passed) MintBorder else WarmAmberBorder)
            ) {
                Icon(
                    imageVector = if (passed) Icons.Rounded.EmojiEvents else Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = if (passed) Mint600 else WarmAmber600,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = if (passed) {
                    "Congratulations! You Passed ${dialogState.company}!"
                } else {
                    "Keep Going — You're Building Momentum"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (passed) {
                        "Role: ${dialogState.role}"
                    } else {
                        "Stage: ${dialogState.stageTitle} • ${dialogState.company}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (passed) Mint700 else Cobalt700
                )

                if (dialogState.isGeneratingFeedback) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Cobalt600)
                        Text(
                            text = if (passed) "Crafting your celebration note..." else "Preparing positive reaffirmation & next-step feedback...",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceMuted,
                        border = BorderStroke(
                            1.dp,
                            if (passed) MintBorder else WarmAmberBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = dialogState.feedbackText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (passed) Mint600 else Cobalt600,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("outcome_dialog_close_button")
            ) {
                Text(if (passed) "Celebrate!" else "Onward to Next Role")
            }
        }
    )
}

@Composable
fun TrackExternalJobDialog(
    onSubmit: (company: String, role: String, url: String, fallbackRoundsCount: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var company by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var fallbackCount by remember { mutableStateOf("4") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        titleContentColor = InkPrimary,
        textContentColor = InkSecondary,
        title = {
            Text(
                text = "Log External Company Application",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter any company name (e.g., Google, Stripe, GitLab, Shopify) and we'll extract its interview loop in parallel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Company Name *") },
                    placeholder = { Text("e.g., Google, Stripe, Anthropic", color = InkSubtle) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceMuted,
                        unfocusedContainerColor = SurfaceMuted,
                        focusedBorderColor = Cobalt500,
                        unfocusedBorderColor = BorderHairline,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_company_input")
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role Title *") },
                    placeholder = { Text("e.g., Backend Engineer, Technical Support", color = InkSubtle) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceMuted,
                        unfocusedContainerColor = SurfaceMuted,
                        focusedBorderColor = Cobalt500,
                        unfocusedBorderColor = BorderHairline,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_role_input")
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Job Posting URL (Optional)") },
                    placeholder = { Text("https://...", color = InkSubtle) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceMuted,
                        unfocusedContainerColor = SurfaceMuted,
                        focusedBorderColor = Cobalt500,
                        unfocusedBorderColor = BorderHairline,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fallbackCount,
                    onValueChange = { fallbackCount = it.filter(Char::isDigit).take(1) },
                    label = { Text("Fallback Rounds Count (2–8)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceMuted,
                        unfocusedContainerColor = SurfaceMuted,
                        focusedBorderColor = Cobalt500,
                        unfocusedBorderColor = BorderHairline,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        company,
                        role,
                        url,
                        (fallbackCount.toIntOrNull() ?: 4).coerceIn(2, 8)
                    )
                },
                enabled = company.isNotBlank() && role.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Cobalt600, contentColor = PureWhite),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("submit_manual_app_button")
            ) {
                Text("Extract Rounds & Track")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}
