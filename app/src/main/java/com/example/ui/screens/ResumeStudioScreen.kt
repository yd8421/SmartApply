package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JobMatchingEngine
import com.example.data.UiPlaceholderCatalog
import com.example.model.RemotePulseUiState
import com.example.ui.components.GlassPanelCard
import com.example.ui.components.MonoTagChipRow
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.CobaltBorder
import com.example.ui.theme.CobaltSoft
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
import com.example.ui.theme.WarmAmber700
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberSoft

@Composable
fun ResumeStudioScreen(
    state: RemotePulseUiState,
    onSaveResume: (rawText: String, fileName: String) -> Unit,
    onClearResume: () -> Unit,
    onSaveProfileSettings: (targetRoles: List<String>, extraSkillsCsv: String, extraNotes: String, dailyTarget: Int) -> Unit,
    onResetTargetRoles: () -> Unit,
    onNotifyToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var resumeText by remember(state.profile.resumeText) { mutableStateOf(state.profile.resumeText) }
    var fileName by remember(state.profile.resumeFileName) {
        mutableStateOf(
            if (state.profile.resumeFileName == "Not uploaded") "Manual Entry" else state.profile.resumeFileName
        )
    }

    val selectedTargetRoles = remember(state.profile.targetRoles) {
        mutableStateListOf<String>().apply { addAll(state.profile.targetRoles) }
    }
    var customRoleInput by remember { mutableStateOf("") }
    var extraSkillsCsv by remember(state.profile.versatilityTags) { mutableStateOf(state.profile.versatilityTags) }
    var extraNotes by remember(state.profile.versatilityNotes) { mutableStateOf(state.profile.versatilityNotes) }
    var dailyTarget by remember(state.profile.dailyTarget) { mutableIntStateOf(state.profile.dailyTarget) }

    val wordCount = remember(resumeText) {
        val trimmed = resumeText.trim()
        if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).size
    }

    val liveExtractedSkills = remember(resumeText) {
        JobMatchingEngine.extractSkills(resumeText)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val loaded = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
        }.getOrNull()
        if (loaded.isNullOrBlank()) {
            onNotifyToast("Could not read text from selected file.")
        } else {
            resumeText = loaded.take(30_000)
            fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Uploaded Resume"
            onNotifyToast("Loaded resume file! Tap Save & Recalculate to sync.")
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 820.dp

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1140.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MasterResumeCard(
                            resumeText = resumeText,
                            fileName = fileName,
                            wordCount = wordCount,
                            extractedSkills = liveExtractedSkills,
                            hasLowDemandingSkills = state.profile.hasLowDemandingSkills,
                            onUploadClick = { filePicker.launch(arrayOf("text/plain", "text/markdown")) },
                            onClearResume = {
                                resumeText = ""
                                fileName = "Not uploaded"
                                onClearResume()
                            },
                            onLoadFormat = {
                                resumeText = UiPlaceholderCatalog.resumeFormatTemplate
                                fileName = "Resume_Format_Draft.txt"
                                onNotifyToast("Resume format inserted — fill in your details and tap Save & Recalculate.")
                            },
                            onResumeTextChange = { resumeText = it },
                            onSave = { onSaveResume(resumeText, fileName) },
                            modifier = Modifier.weight(1.6f)
                        )
                        TargetAndExtraSkillsCard(
                            selectedTargetRoles = selectedTargetRoles,
                            customRoleInput = customRoleInput,
                            onCustomRoleInputChange = { customRoleInput = it },
                            onToggleTargetRole = { role ->
                                if (role in selectedTargetRoles) selectedTargetRoles.remove(role)
                                else selectedTargetRoles.add(role)
                            },
                            onAddCustomRole = {
                                val trimmed = customRoleInput.trim()
                                if (trimmed.isNotBlank() && trimmed !in selectedTargetRoles) {
                                    selectedTargetRoles.add(trimmed)
                                }
                                customRoleInput = ""
                            },
                            extraSkillsCsv = extraSkillsCsv,
                            onExtraSkillsCsvChange = { extraSkillsCsv = it },
                            extraNotes = extraNotes,
                            onExtraNotesChange = { extraNotes = it },
                            dailyTarget = dailyTarget,
                            onDailyTargetChange = { dailyTarget = it.coerceIn(1, 50) },
                            onResetTargetRoles = {
                                selectedTargetRoles.clear()
                                onResetTargetRoles()
                            },
                            onSaveSettings = {
                                onSaveProfileSettings(
                                    selectedTargetRoles.toList(),
                                    extraSkillsCsv,
                                    extraNotes,
                                    dailyTarget
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        MasterResumeCard(
                            resumeText = resumeText,
                            fileName = fileName,
                            wordCount = wordCount,
                            extractedSkills = liveExtractedSkills,
                            hasLowDemandingSkills = state.profile.hasLowDemandingSkills,
                            onUploadClick = { filePicker.launch(arrayOf("text/plain", "text/markdown")) },
                            onClearResume = {
                                resumeText = ""
                                fileName = "Not uploaded"
                                onClearResume()
                            },
                            onLoadFormat = {
                                resumeText = UiPlaceholderCatalog.resumeFormatTemplate
                                fileName = "Resume_Format_Draft.txt"
                                onNotifyToast("Resume format inserted — fill in your details and tap Save & Recalculate.")
                            },
                            onResumeTextChange = { resumeText = it },
                            onSave = { onSaveResume(resumeText, fileName) }
                        )
                        TargetAndExtraSkillsCard(
                            selectedTargetRoles = selectedTargetRoles,
                            customRoleInput = customRoleInput,
                            onCustomRoleInputChange = { customRoleInput = it },
                            onToggleTargetRole = { role ->
                                if (role in selectedTargetRoles) selectedTargetRoles.remove(role)
                                else selectedTargetRoles.add(role)
                            },
                            onAddCustomRole = {
                                val trimmed = customRoleInput.trim()
                                if (trimmed.isNotBlank() && trimmed !in selectedTargetRoles) {
                                    selectedTargetRoles.add(trimmed)
                                }
                                customRoleInput = ""
                            },
                            extraSkillsCsv = extraSkillsCsv,
                            onExtraSkillsCsvChange = { extraSkillsCsv = it },
                            extraNotes = extraNotes,
                            onExtraNotesChange = { extraNotes = it },
                            dailyTarget = dailyTarget,
                            onDailyTargetChange = { dailyTarget = it.coerceIn(1, 50) },
                            onResetTargetRoles = {
                                selectedTargetRoles.clear()
                                onResetTargetRoles()
                            },
                            onSaveSettings = {
                                onSaveProfileSettings(
                                    selectedTargetRoles.toList(),
                                    extraSkillsCsv,
                                    extraNotes,
                                    dailyTarget
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MasterResumeCard(
    resumeText: String,
    fileName: String,
    wordCount: Int,
    extractedSkills: List<String>,
    hasLowDemandingSkills: Boolean,
    onUploadClick: () -> Unit,
    onClearResume: () -> Unit,
    onLoadFormat: () -> Unit,
    onResumeTextChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanelCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Description, contentDescription = null, tint = Mint600, modifier = Modifier.size(20.dp))
            Text("Your Resume", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Source: $fileName • Starts blank on sign-in. Paste your resume or insert the standard format below.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onUploadClick,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CobaltBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CobaltSoft,
                    contentColor = Cobalt700
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("upload_resume_txt_button")
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload .txt/.md", style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onClearResume,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CoralBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CoralSoft,
                    contentColor = Coral700
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("clear_resume_button")
            ) {
                Text("Clear", style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onLoadFormat,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = InkSecondary
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("insert_resume_format_button")
            ) {
                Text("Insert Resume Format", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = resumeText,
            onValueChange = onResumeTextChange,
            placeholder = {
                Text(
                    text = UiPlaceholderCatalog.resumeFormatTemplate,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = InkMuted
                    )
                )
            },
            minLines = 11,
            maxLines = 18,
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = InkPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = SurfaceMuted,
                focusedBorderColor = Cobalt600,
                unfocusedBorderColor = BorderHairline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("base_resume_textarea")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Extracted Resume Skills (${extractedSkills.size})",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = InkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (extractedSkills.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = WarmAmberSoft,
                border = BorderStroke(1.dp, WarmAmberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No recognized skills detected yet. Add at least 1 skill or extra cross-domain skill to boost job matches.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmAmber700,
                    modifier = Modifier.padding(10.dp)
                )
            }
        } else {
            MonoTagChipRow(
                tags = extractedSkills,
                highlightColor = Mint700,
                highlightContainer = MintSoft,
                highlightBorder = MintBorder
            )
            if (hasLowDemandingSkills) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Note: Accessible least-skill jobs are also prioritized in your feed.",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmAmber700
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$wordCount words",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
            Button(
                onClick = onSave,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Mint600,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_base_resume_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save & Recalculate", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetAndExtraSkillsCard(
    selectedTargetRoles: List<String>,
    customRoleInput: String,
    onCustomRoleInputChange: (String) -> Unit,
    onToggleTargetRole: (String) -> Unit,
    onAddCustomRole: () -> Unit,
    extraSkillsCsv: String,
    onExtraSkillsCsvChange: (String) -> Unit,
    extraNotes: String,
    onExtraNotesChange: (String) -> Unit,
    dailyTarget: Int,
    onDailyTargetChange: (Int) -> Unit,
    onResetTargetRoles: () -> Unit,
    onSaveSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeExtraSet = remember(extraSkillsCsv) {
        JobMatchingEngine.parseCommaSkills(extraSkillsCsv).map { it.lowercase() }.toSet()
    }

    GlassPanelCard(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CobaltSoft,
            border = BorderStroke(1.dp, CobaltBorder)
        ) {
            Text(
                text = "TARGETS & CROSS-DOMAIN SKILLS",
                style = MaterialTheme.typography.labelSmall,
                color = Cobalt700,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Target Roles (Priority #1)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onResetTargetRoles,
                enabled = selectedTargetRoles.isNotEmpty(),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("resume_reset_target_roles_button")
            ) {
                Text(
                    text = "Reset",
                    color = if (selectedTargetRoles.isNotEmpty()) WarmAmber700 else InkMuted,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        val roleChoices = remember(selectedTargetRoles) {
            (JobMatchingEngine.suggestedTargetRoles + selectedTargetRoles).distinct()
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            roleChoices.forEach { role ->
                val active = role in selectedTargetRoles
                FilterChip(
                    selected = active,
                    onClick = { onToggleTargetRole(role) },
                    label = { Text(role, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SurfaceMuted,
                        labelColor = InkSecondary,
                        selectedContainerColor = Mint600,
                        selectedLabelColor = PureWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = BorderHairline,
                        selectedBorderColor = Mint600
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = customRoleInput,
                onValueChange = onCustomRoleInputChange,
                placeholder = { Text("Custom target role...", color = InkMuted) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = SurfaceMuted,
                    focusedBorderColor = Cobalt600,
                    unfocusedBorderColor = BorderHairline,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary
                ),
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onAddCustomRole,
                enabled = customRoleInput.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite, contentColor = Cobalt700),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add custom target role", modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = BorderHairline)
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Extra Skills (Cross-Domain)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            JobMatchingEngine.suggestedExtraSkills.forEach { skill ->
                val active = skill.lowercase() in activeExtraSet
                FilterChip(
                    selected = active,
                    onClick = {
                        val list = JobMatchingEngine.parseCommaSkills(extraSkillsCsv).toMutableList()
                        if (active) list.removeAll { it.equals(skill, ignoreCase = true) }
                        else list.add(skill)
                        onExtraSkillsCsvChange(list.joinToString(", "))
                    },
                    label = { Text(skill, style = MaterialTheme.typography.labelSmall) },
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
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = extraSkillsCsv,
            onValueChange = onExtraSkillsCsvChange,
            label = { Text("Extra Skills (Comma-separated)") },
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
                .testTag("versatility_tags_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = extraNotes,
            onValueChange = onExtraNotesChange,
            label = { Text("Extra Context / Side Projects") },
            minLines = 3,
            maxLines = 6,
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
                .testTag("versatility_notes_textarea")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SurfaceMuted,
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Daily Application Goal", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                    Text("Target jobs per day", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onDailyTargetChange(dailyTarget - 1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease daily goal", tint = InkSecondary)
                    }
                    Text(
                        text = "$dailyTarget",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Mint700,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    IconButton(
                        onClick = { onDailyTargetChange(dailyTarget + 1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase daily goal", tint = InkSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onSaveSettings,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cobalt600,
                contentColor = PureWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("apply_versatility_button")
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save Profile & Re-Rank Jobs", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}
