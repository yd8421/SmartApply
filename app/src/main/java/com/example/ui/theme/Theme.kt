package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RemotePulseDarkScheme = darkColorScheme(
    primary = Indigo500,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = Indigo300,
    secondary = Emerald500,
    onSecondary = Slate950,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = Emerald300,
    tertiary = Amber500,
    onTertiary = Slate950,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Amber300,
    background = Slate950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate850,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    outlineVariant = Slate800,
    error = Rose500,
    onError = Color.White,
    errorContainer = RoseContainer,
    onErrorContainer = Rose300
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
    MaterialTheme(
        colorScheme = RemotePulseDarkScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
