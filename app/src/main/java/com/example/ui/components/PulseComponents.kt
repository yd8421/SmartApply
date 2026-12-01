package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.JobPriorityTier
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald300
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Indigo300
import com.example.ui.theme.Indigo500
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Purple500
import com.example.ui.theme.Sky300
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

@Composable
fun TopPulseHeaderBar(
    appliedTodayCount: Int,
    dailyTarget: Int,
    compactHeader: Boolean,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Slate900.copy(alpha = 0.94f),
        border = BorderStroke(0.8.dp, Slate800),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Indigo500, Purple500, Emerald400)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Radar,
                        contentDescription = "SmartApply logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SmartApply",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = CircleShape,
                            color = Emerald500.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "REMOTE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = Emerald400,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (!compactHeader) {
                        Text(
                            text = "Priority Feed • Editable CV • Company Loop Tracker",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DailyQuotaPill(
                    appliedToday = appliedTodayCount,
                    dailyTarget = dailyTarget
                )
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Sign out",
                        tint = Slate400,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyQuotaPill(
    appliedToday: Int,
    dailyTarget: Int,
    modifier: Modifier = Modifier
) {
    val fraction = (appliedToday.toFloat() / dailyTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Slate950,
        border = BorderStroke(1.dp, Slate800),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "DAILY GOAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = Slate400
                )
                Text(
                    text = "$appliedToday / $dailyTarget",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = Emerald400
                )
            }
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Slate800)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(Indigo500, Emerald400)))
                )
            }
        }
    }
}

@Composable
fun PriorityTierPill(
    tier: JobPriorityTier,
    modifier: Modifier = Modifier
) {
    val (bg, border, fg) = when (tier) {
        JobPriorityTier.TARGET_ROLE -> Triple(
            Emerald500.copy(alpha = 0.16f),
            Emerald500.copy(alpha = 0.42f),
            Emerald300
        )
        JobPriorityTier.SKILL_MATCH -> Triple(
            Indigo500.copy(alpha = 0.18f),
            Sky400.copy(alpha = 0.4f),
            Sky300
        )
        JobPriorityTier.GENERIC_ENTRY -> Triple(
            Amber500.copy(alpha = 0.15f),
            Amber500.copy(alpha = 0.38f),
            Amber300
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Text(
            text = tier.badgeLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun MissingResumeWarningBanner(
    onGoToResume: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Amber500.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("missing_resume_banner")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber500.copy(alpha = 0.2f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Resume required warning",
                        tint = Amber400,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Upload Your Resume to Unlock Full Skill Ranking & CV Pre-fill",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Amber300
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "You haven't saved a resume yet. Accessible least-skill jobs are shown first; upload your resume & extra skills to unlock deeper matches.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Amber300.copy(alpha = 0.85f)
                    )
                }
            }
            Button(
                onClick = onGoToResume,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amber500,
                    contentColor = Slate950
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("missing_resume_upload_cta")
            ) {
                Text("Upload / Paste Resume & Extra Skills", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun GlassPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Slate700.copy(alpha = 0.6f),
    containerColor: Color = Slate900.copy(alpha = 0.9f),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun MatchScoreBadge(
    score: Int,
    tier: JobPriorityTier,
    modifier: Modifier = Modifier
) {
    val isTop = score >= 80 || tier == JobPriorityTier.TARGET_ROLE
    val bg = if (isTop) Emerald500.copy(alpha = 0.16f) else Amber500.copy(alpha = 0.16f)
    val border = if (isTop) Emerald500.copy(alpha = 0.4f) else Amber500.copy(alpha = 0.4f)
    val textColor = if (isTop) Emerald300 else Amber300
    val prefix = if (isTop) "★" else "⚡"

    Column(horizontalAlignment = Alignment.End, modifier = modifier) {
        Surface(
            shape = CircleShape,
            color = bg,
            border = BorderStroke(1.dp, border)
        ) {
            Text(
                text = "$prefix $score%",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = textColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = when (tier) {
                JobPriorityTier.TARGET_ROLE -> "Target Fit"
                JobPriorityTier.SKILL_MATCH -> "Skill Fit"
                JobPriorityTier.GENERIC_ENTRY -> "Accessible"
            },
            style = MaterialTheme.typography.labelSmall,
            color = Slate400
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonoTagChipRow(
    tags: List<String>,
    highlightedTags: Set<String> = emptySet(),
    highlightColor: Color = Indigo300,
    highlightContainer: Color = Indigo500.copy(alpha = 0.16f),
    highlightBorder: Color = Indigo500.copy(alpha = 0.35f),
    prefix: String = ""
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tags.forEach { tag ->
            val highlighted = highlightedTags.isEmpty() || highlightedTags.any {
                it.equals(tag, ignoreCase = true)
            }
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (highlighted) highlightContainer else Slate900,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (highlighted) highlightBorder else Slate800
                )
            ) {
                Text(
                    text = if (prefix.isNotEmpty()) "$prefix$tag" else tag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp
                    ),
                    color = if (highlighted) highlightColor else Slate300,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
