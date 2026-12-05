package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JobMatchingEngine
import com.example.data.UiPlaceholderCatalog
import com.example.model.CandidateProfileUi
import com.example.model.OnboardingStage
import com.example.ui.components.GlassPanelCard
import com.example.ui.components.SmartApplyBrandLockup
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CanvasOffWhite
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.CobaltBorder
import com.example.ui.theme.CobaltSoft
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
fun OnboardingScreen(
    stage: OnboardingStage,
    profile: CandidateProfileUi,
    onSubmitTargetRoles: (List<String>) -> Unit,
    onSkipTargetRoles: () -> Unit,
    onCompleteResumeAndExtras: (resumeText: String, fileName: String, extraSkillsCsv: String, extraNotes: String) -> Unit,
    onSkipResumeForGenericFeed: () -> Unit,
    onBackToTargetRoles: () -> Unit,
    onNotifyToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasOffWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SmartApplyBrandLockup(large = false, showSubtitle = false)

            when (stage) {
                OnboardingStage.TARGET_ROLES -> TargetRolesStepCard(
                    initialRoles = profile.targetRoles,
                    onSubmit = onSubmitTargetRoles,
                    onSkip = onSkipTargetRoles
                )

                OnboardingStage.RESUME_AND_EXTRA_SKILLS -> ResumeAndExtraSkillsStepCard(
                    profile = profile,
                    onComplete = onCompleteResumeAndExtras,
                    onSkipForGeneric = onSkipResumeForGenericFeed,
                    onBack = onBackToTargetRoles,
                    onNotifyToast = onNotifyToast
                )

                OnboardingStage.NONE -> Unit
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetRolesStepCard(
    initialRoles: List<String>,
    onSubmit: (List<String>) -> Unit,
    onSkip: () -> Unit
) {
    val selectedRoles = remember(initialRoles) {
        mutableStateListOf<String>().apply { addAll(initialRoles) }
    }
    var customRoleInput by remember { mutableStateOf("") }

    GlassPanelCard(borderColor = BorderHairline) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = CobaltSoft,
                border = BorderStroke(1.dp, CobaltBorder)
            ) {
                Text(
                    text = "STEP 1 OF 2 • OPTIONAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Cobalt700,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectedRoles.isNotEmpty()) {
                    TextButton(
                        onClick = { selectedRoles.clear() },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("onboarding_reset_target_roles_button")
                    ) {
                        Text("Reset", style = MaterialTheme.typography.labelLarge, color = WarmAmber700)
                    }
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("onboarding_roles_skip_button")
                ) {
                    Text("Skip", style = MaterialTheme.typography.labelLarge, color = InkSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.TrackChanges,
                contentDescription = null,
                tint = Cobalt600,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "Target remote roles",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Matching roles appear first in your feed, followed by skill matches and accessible roles.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        val allChoices = remember(selectedRoles.toList()) {
            (JobMatchingEngine.suggestedTargetRoles + selectedRoles).distinct()
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allChoices.forEach { role ->
                val isSelected = role in selectedRoles
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) selectedRoles.remove(role) else selectedRoles.add(role)
                    },
                    label = {
                        Text(
                            text = role,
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
                        selected = isSelected,
                        borderColor = BorderHairline,
                        selectedBorderColor = Cobalt600
                    ),
                    modifier = Modifier.testTag("target_role_chip_${role.take(12).lowercase().replace(" ", "_")}")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = customRoleInput,
                onValueChange = { customRoleInput = it },
                placeholder = { Text("Add custom role...", color = InkMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceMuted,
                    unfocusedContainerColor = SurfaceMuted,
                    focusedBorderColor = Cobalt600,
                    unfocusedBorderColor = BorderHairline,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("custom_target_role_input")
            )
            OutlinedButton(
                onClick = {
                    val trimmed = customRoleInput.trim()
                    if (trimmed.isNotBlank() && trimmed !in selectedRoles) {
                        selectedRoles.add(trimmed)
                    }
                    customRoleInput = ""
                },
                enabled = customRoleInput.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = Cobalt700
                ),
                modifier = Modifier.height(54.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add custom role", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = BorderHairline)
        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { onSubmit(selectedRoles.toList()) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cobalt600,
                contentColor = PureWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("onboarding_roles_continue_button")
        ) {
            Text(
                text = if (selectedRoles.isEmpty()) "Continue" else "Continue (${selectedRoles.size} Selected)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResumeAndExtraSkillsStepCard(
    profile: CandidateProfileUi,
    onComplete: (resumeText: String, fileName: String, extraSkillsCsv: String, extraNotes: String) -> Unit,
    onSkipForGeneric: () -> Unit,
    onBack: () -> Unit,
    onNotifyToast: (String) -> Unit
) {
    val context = LocalContext.current
    var resumeText by remember(profile.resumeText) { mutableStateOf(profile.resumeText) }
    var fileName by remember(profile.resumeFileName) {
        mutableStateOf(
            if (profile.resumeFileName == "Not uploaded") "Manual Entry" else profile.resumeFileName
        )
    }
    var extraSkillsCsv by remember(profile.versatilityTags) { mutableStateOf(profile.versatilityTags) }
    var extraNotes by remember(profile.versatilityNotes) { mutableStateOf(profile.versatilityNotes) }

    val selectedExtraSet = remember(extraSkillsCsv) {
        JobMatchingEngine.parseCommaSkills(extraSkillsCsv).map { it.lowercase() }.toSet()
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val loaded = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
        }.getOrNull()
        if (loaded.isNullOrBlank()) {
            onNotifyToast("Could not read text from selected file. Try .txt or .md, or paste directly.")
        } else {
            resumeText = loaded.take(30_000)
            fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Uploaded Resume"
            onNotifyToast("Resume loaded into editor!")
        }
    }

    GlassPanelCard(borderColor = BorderHairline) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to target roles", tint = InkSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Target Roles", color = InkSecondary)
            }
            Surface(
                shape = CircleShape,
                color = MintSoft,
                border = BorderStroke(1.dp, MintBorder)
            ) {
                Text(
                    text = "STEP 2 OF 2",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Mint700,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Crisp light gradient accent banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CobaltBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(CobaltSoft, MintSoft)))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Resume & Extra Skills",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Upload your resume and extra skills to unlock cross-domain roles and tailored CVs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Description, contentDescription = null, tint = Mint600, modifier = Modifier.size(18.dp))
                Text(
                    text = "Your Resume",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        resumeText = UiPlaceholderCatalog.resumeFormatTemplate
                        fileName = "Resume_Format_Draft.txt"
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhite,
                        contentColor = InkSecondary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Insert Format", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = { filePicker.launch(arrayOf("text/plain", "text/markdown")) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CobaltBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CobaltSoft,
                        contentColor = Cobalt700
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("onboarding_upload_file_button")
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload .txt/.md", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = resumeText,
            onValueChange = { resumeText = it },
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
            minLines = 7,
            maxLines = 12,
            textStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = InkPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = SurfaceMuted,
                focusedBorderColor = Cobalt600,
                unfocusedBorderColor = BorderHairline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_resume_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Cobalt600, modifier = Modifier.size(18.dp))
            Text(
                text = "Extra Skills (Cross-Domain)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Select extra skills you can apply with outside your primary domain:",
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            JobMatchingEngine.suggestedExtraSkills.forEach { skill ->
                val active = skill.lowercase() in selectedExtraSet
                FilterChip(
                    selected = active,
                    onClick = {
                        val current = JobMatchingEngine.parseCommaSkills(extraSkillsCsv).toMutableList()
                        if (active) {
                            current.removeAll { it.equals(skill, ignoreCase = true) }
                        } else {
                            current.add(skill)
                        }
                        extraSkillsCsv = current.joinToString(", ")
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
            onValueChange = { extraSkillsCsv = it },
            label = { Text("Extra Skills (Comma-separated)") },
            placeholder = { Text("e.g., Python, Technical Writing, QA Testing, React", color = InkMuted) },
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
                .testTag("onboarding_extra_skills_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = extraNotes,
            onValueChange = { extraNotes = it },
            label = { Text("Additional Context (Optional)") },
            placeholder = { Text("Side projects or transferable experience...", color = InkMuted) },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = SurfaceMuted,
                focusedBorderColor = Cobalt600,
                unfocusedBorderColor = BorderHairline,
                focusedTextColor = InkPrimary,
                unfocusedTextColor = InkPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (resumeText.isBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = WarmAmberSoft,
                border = BorderStroke(1.dp, WarmAmberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No resume yet — accessible least-skill remote jobs will be highlighted first until you add one.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmAmber700,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = BorderHairline)
        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                onComplete(resumeText, fileName, extraSkillsCsv, extraNotes)
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Mint600,
                contentColor = PureWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("onboarding_complete_button")
        ) {
            Text(
                text = "Save & Explore Jobs",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onSkipForGeneric,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = PureWhite,
                contentColor = InkSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("onboarding_skip_resume_button")
        ) {
            Text("Browse Accessible Jobs First", style = MaterialTheme.typography.labelMedium)
        }
    }
}
