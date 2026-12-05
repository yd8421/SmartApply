package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.JobPriorityTier
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.CobaltBorder
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Mint500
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

/**
 * Custom SmartApply symbol: sleek folded resume frame + upward checkmark spark.
 */
@Composable
fun SmartApplySymbolMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape((size.value * 0.28f).dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderHairline),
        shadowElevation = 2.dp,
        modifier = modifier.size(size)
    ) {
        Canvas(
            modifier = Modifier
                .padding((size.value * 0.18f).dp)
                .size(size)
        ) {
            val w = this.size.width
            val h = this.size.height
            val strokeW = (w * 0.11f).coerceAtLeast(2.2f)

            // Folded document outline in Electric Cobalt
            val docPath = Path().apply {
                moveTo(w * 0.14f, h * 0.42f)
                lineTo(w * 0.14f, h * 0.30f)
                lineTo(w * 0.38f, h * 0.08f)
                lineTo(w * 0.74f, h * 0.08f)
                moveTo(w * 0.38f, h * 0.08f)
                lineTo(w * 0.38f, h * 0.30f)
                lineTo(w * 0.14f, h * 0.30f)
                moveTo(w * 0.78f, h * 0.56f)
                lineTo(w * 0.78f, h * 0.88f)
                lineTo(w * 0.44f, h * 0.88f)
            }
            drawPath(
                path = docPath,
                color = Cobalt600,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Upward checkmark-arrow spark in Mint Emerald
            val sparkPath = Path().apply {
                moveTo(w * 0.18f, h * 0.62f)
                lineTo(w * 0.38f, h * 0.82f)
                lineTo(w * 0.86f, h * 0.22f)
            }
            drawPath(
                path = sparkPath,
                brush = Brush.linearGradient(
                    colors = listOf(Cobalt600, Mint500),
                    start = Offset(w * 0.18f, h * 0.82f),
                    end = Offset(w * 0.88f, h * 0.18f)
                ),
                style = Stroke(width = strokeW * 1.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Arrowhead tips at top-right
            val tipPath = Path().apply {
                moveTo(w * 0.66f, h * 0.22f)
                lineTo(w * 0.88f, h * 0.20f)
                lineTo(w * 0.86f, h * 0.42f)
            }
            drawPath(
                path = tipPath,
                color = Mint600,
                style = Stroke(width = strokeW * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun SmartApplyBrandLockup(
    large: Boolean = false,
    showSubtitle: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (large) 12.dp else 10.dp),
        modifier = modifier
    ) {
        SmartApplySymbolMark(size = if (large) 44.dp else 36.dp)
        Column {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = InkPrimary, fontWeight = FontWeight.ExtraBold)) {
                        append("Smart")
                    }
                    withStyle(SpanStyle(color = Cobalt600, fontWeight = FontWeight.ExtraBold)) {
                        append("Apply")
                    }
                },
                style = if (large) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                maxLines = 1
            )
            if (showSubtitle) {
                Text(
                    text = "Tailored remote applications",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TopPulseHeaderBar(
    appliedTodayCount: Int,
    dailyTarget: Int,
    compactHeader: Boolean,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PureWhite,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SmartApplyBrandLockup(
                    large = false,
                    showSubtitle = !compactHeader,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = BorderHairline, thickness = 1.dp)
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
        color = SurfaceMuted,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "GOAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = InkMuted
                )
                Text(
                    text = "$appliedToday / $dailyTarget",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = Mint700
                )
            }
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(BorderHairline)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(Cobalt600, Mint500)))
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
        JobPriorityTier.TARGET_ROLE -> Triple(MintSoft, MintBorder, Mint700)
        JobPriorityTier.SKILL_MATCH -> Triple(CobaltSoft, CobaltBorder, Cobalt700)
        JobPriorityTier.GENERIC_ENTRY -> Triple(WarmAmberSoft, WarmAmberBorder, WarmAmber700)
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
        color = WarmAmberSoft,
        border = BorderStroke(1.dp, WarmAmberBorder),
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
                    color = PureWhite,
                    border = BorderStroke(1.dp, WarmAmberBorder)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Resume required warning",
                        tint = WarmAmber600,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Add Your Resume to Unlock Skill Matching",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Accessible entry roles are listed first. Upload or paste your resume to rank technical matches and pre-fill your CV.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
            Button(
                onClick = onGoToResume,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmAmber600,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("missing_resume_upload_cta")
            ) {
                Text("Add Resume & Extra Skills", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun GlassPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderHairline,
    containerColor: Color = PureWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
    val bg = if (isTop) MintSoft else CobaltSoft
    val border = if (isTop) MintBorder else CobaltBorder
    val textColor = if (isTop) Mint700 else Cobalt700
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
            color = InkMuted
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonoTagChipRow(
    tags: List<String>,
    highlightedTags: Set<String> = emptySet(),
    highlightColor: Color = Cobalt700,
    highlightContainer: Color = CobaltSoft,
    highlightBorder: Color = CobaltBorder,
    prefix: String = ""
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tags.forEach { tag ->
            val highlighted = highlightedTags.isNotEmpty() && highlightedTags.any {
                it.equals(tag, ignoreCase = true)
            }
            val allHighlighted = highlightedTags.isEmpty()
            val active = highlighted || allHighlighted
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (active) highlightContainer else SurfaceMuted,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (active) highlightBorder else BorderHairline
                )
            ) {
                Text(
                    text = if (prefix.isNotEmpty()) "$prefix$tag" else tag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp
                    ),
                    color = if (active) highlightColor else InkSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
