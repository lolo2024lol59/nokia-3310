package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BunkerDarkColorScheme = darkColorScheme(
    primary = BunkerCrimson,
    onPrimary = BunkerTextPrimary,
    primaryContainer = Color(0xFF4C0D14),
    onPrimaryContainer = BunkerCrimsonGlow,
    secondary = BunkerAmber,
    onSecondary = BunkerObsidian,
    secondaryContainer = Color(0xFF3A2705),
    onSecondaryContainer = BunkerAmber,
    tertiary = BunkerPhosphorGreen,
    onTertiary = BunkerObsidian,
    background = BunkerObsidian,
    onBackground = BunkerTextPrimary,
    surface = BunkerSurface,
    onSurface = BunkerTextPrimary,
    surfaceVariant = BunkerSurfaceVariant,
    onSurfaceVariant = BunkerTextSecondary,
    outline = BunkerOutline,
    error = BunkerCrimsonGlow,
    onError = BunkerObsidian
)

@Composable
fun BunkerHorrorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BunkerDarkColorScheme,
        typography = BunkerTypography,
        content = content
    )
}
