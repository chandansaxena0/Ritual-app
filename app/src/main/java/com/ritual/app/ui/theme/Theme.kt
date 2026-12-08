package com.ritual.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RitualColorScheme = lightColorScheme(
    primary = RitualGreen,
    onPrimary = Color.White,
    primaryContainer = RitualGreenSoft,
    onPrimaryContainer = RitualGreen,
    secondary = RitualAmber,
    onSecondary = Color.White,
    background = RitualBackground,
    onBackground = RitualTextPrimary,
    surface = RitualSurface,
    onSurface = RitualTextPrimary,
    surfaceVariant = RitualSurfaceSubtle,
    onSurfaceVariant = RitualTextSecondary,
    outline = RitualBorder,
    error = RitualDanger,
    onError = Color.White
)

@Composable
fun RitualTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RitualColorScheme,
        typography = RitualTypography,
        content = content
    )
}
