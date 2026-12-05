package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SmartApplyLightScheme = lightColorScheme(
    primary = Cobalt600,
    onPrimary = PureWhite,
    primaryContainer = CobaltSoft,
    onPrimaryContainer = Cobalt700,
    secondary = Mint600,
    onSecondary = PureWhite,
    secondaryContainer = MintSoft,
    onSecondaryContainer = Mint700,
    tertiary = WarmAmber600,
    onTertiary = PureWhite,
    tertiaryContainer = WarmAmberSoft,
    onTertiaryContainer = WarmAmber700,
    background = CanvasOffWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderHairline,
    error = Coral600,
    onError = PureWhite,
    errorContainer = CoralSoft,
    onErrorContainer = Coral700
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun RemotePulseTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = SmartApplyLightScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
