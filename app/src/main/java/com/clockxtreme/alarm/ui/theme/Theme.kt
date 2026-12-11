package com.clockxtreme.alarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Custom dark blue-slate palette:
// #111318 (Background), #1D2026 (Surface), #282D37 (Surface Variant),
// #A8C7FA (Primary Blue), #062E6F (Deep Blue), #334463 (Container Blue),
// #E2E2E9 (Primary Text), #8E9099 (Secondary Text / Outline)
private val PaletteBackground = Color(0xFF111318)
private val PaletteSurface = Color(0xFF1D2026)
private val PaletteSurfaceVariant = Color(0xFF282D37)
private val PalettePrimaryBlue = Color(0xFFA8C7FA)
private val PaletteDeepBlue = Color(0xFF062E6F)
private val PaletteContainerBlue = Color(0xFF334463)
private val PaletteTextPrimary = Color(0xFFE2E2E9)
private val PaletteTextSecondary = Color(0xFF8E9099)

private val ClockXtremeDarkColors = darkColorScheme(
    primary = PalettePrimaryBlue,
    onPrimary = PaletteDeepBlue,
    primaryContainer = PaletteContainerBlue,
    onPrimaryContainer = PaletteTextPrimary,
    secondary = PalettePrimaryBlue,
    onSecondary = PaletteDeepBlue,
    secondaryContainer = PaletteContainerBlue,
    onSecondaryContainer = PaletteTextPrimary,
    tertiary = PalettePrimaryBlue,
    onTertiary = PaletteDeepBlue,
    background = PaletteBackground,
    onBackground = PaletteTextPrimary,
    surface = PaletteSurface,
    onSurface = PaletteTextPrimary,
    surfaceVariant = PaletteSurfaceVariant,
    onSurfaceVariant = PaletteTextSecondary,
    outline = PaletteTextSecondary,
    outlineVariant = PaletteContainerBlue,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

@Composable
fun ClockXtremeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClockXtremeDarkColors,
        content = content
    )
}
