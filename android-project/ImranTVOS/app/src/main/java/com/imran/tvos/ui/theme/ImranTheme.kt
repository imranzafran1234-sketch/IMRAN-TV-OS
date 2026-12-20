package com.imran.tvos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.imran.tvos.data.model.ImranThemePreset

data class ImranPalette(
    val background: Color = Color(0xFF03060D),
    val navy: Color = Color(0xFF070E1C),
    val surface: Color = Color(0xCC0A1120),
    val surfaceElevated: Color = Color(0xE00F192E),
    val textPrimary: Color = Color(0xFFF1F5F9),
    val textSecondary: Color = Color(0xFF94A3B8),
    val borderSubtle: Color = Color(0x2494A3B8),
    val accent: Color = Color(0xFF22D3EE),
    val accentBlue: Color = Color(0xFF38BDF8),
    val accentViolet: Color = Color(0xFF818CF8),
    val accentSoft: Color = Color(0x2422D3EE)
)

val LocalImranPalette = staticCompositionLocalOf { ImranPalette() }

fun paletteForPreset(preset: ImranThemePreset): ImranPalette = when (preset) {
    ImranThemePreset.CYBER -> ImranPalette(
        accent = Color(0xFF22D3EE),
        accentBlue = Color(0xFF38BDF8),
        accentViolet = Color(0xFF818CF8),
        accentSoft = Color(0x2622D3EE)
    )
    ImranThemePreset.CYAN -> ImranPalette(
        accent = Color(0xFF22D3EE),
        accentBlue = Color(0xFF38BDF8),
        accentViolet = Color(0xFF06B6D4),
        accentSoft = Color(0x2622D3EE)
    )
    ImranThemePreset.EMERALD -> ImranPalette(
        accent = Color(0xFF34D399),
        accentBlue = Color(0xFF2DD4BF),
        accentViolet = Color(0xFF38BDF8),
        accentSoft = Color(0x2634D399)
    )
    ImranThemePreset.AMBER -> ImranPalette(
        accent = Color(0xFFFBBF24),
        accentBlue = Color(0xFFF59E0B),
        accentViolet = Color(0xFFFB923C),
        accentSoft = Color(0x26FBBF24)
    )
    ImranThemePreset.GLACIER -> ImranPalette(
        accent = Color(0xFFE2E8F0),
        accentBlue = Color(0xFFCBD5E1),
        accentViolet = Color(0xFF94A3B8),
        accentSoft = Color(0x26E2E8F0)
    )
}

@Composable
fun ImranTheme(
    preset: ImranThemePreset = ImranThemePreset.CYBER,
    content: @Composable () -> Unit
) {
    val palette = paletteForPreset(preset)
    val colorScheme = darkColorScheme(
        primary = palette.accent,
        secondary = palette.accentViolet,
        background = palette.background,
        surface = palette.navy,
        onBackground = palette.textPrimary,
        onSurface = palette.textPrimary,
        onPrimary = Color(0xFF03060D)
    )

    CompositionLocalProvider(LocalImranPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
