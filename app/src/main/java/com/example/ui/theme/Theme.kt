package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeonWaveDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF030309),
    primaryContainer = Color(0xFF003840),
    onPrimaryContainer = NeonCyan,
    secondary = NeonPurple,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF28184C),
    onSecondaryContainer = Color(0xFFE2D6FF),
    tertiary = NeonMagenta,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF4A0E3C),
    onTertiaryContainer = Color(0xFFFFD6F4),
    background = NeonDarkBg,
    onBackground = NeonWhite,
    surface = NeonDarkSurface,
    onSurface = NeonWhite,
    surfaceVariant = NeonSurfaceCard,
    onSurfaceVariant = NeonMutedText,
    outline = NeonSurfaceCardBorder,
    outlineVariant = NeonCardLight
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeonWaveDarkColorScheme,
        typography = Typography,
        content = content
    )
}
