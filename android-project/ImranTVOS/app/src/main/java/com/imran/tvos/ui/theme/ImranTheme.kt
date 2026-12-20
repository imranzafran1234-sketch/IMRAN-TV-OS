package com.imran.tvos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.data.model.InterfaceStyle
import com.imran.tvos.data.model.PersonalizationSettings

data class ImranPalette(
    val background: Color = Color(0xFF03060D),
    val navy: Color = Color(0xFF070E1C),
    val surface: Color = Color(0xCC0A1120),
    val surfaceElevated: Color = Color(0xE6101B32),
    val textPrimary: Color = Color(0xFFF1F5F9),
    val textSecondary: Color = Color(0xFF94A3B8),
    val borderSubtle: Color = Color(0x2694A3B8),
    val accent: Color = Color(0xFF22D3EE),
    val accentBlue: Color = Color(0xFF38BDF8),
    val accentViolet: Color = Color(0xFF818CF8),
    val accentSoft: Color = Color(0x2622D3EE),
    val interfaceStyle: InterfaceStyle = InterfaceStyle.GLASSMORPHISM
)

val LocalImranPalette = staticCompositionLocalOf { ImranPalette() }

fun parseHexColor(hex: String, fallback: Color): Color {
    return runCatching {
        val clean = hex.trim().removePrefix("#")
        when (clean.length) {
            6 -> Color(android.graphics.Color.parseColor("#FF$clean"))
            8 -> Color(android.graphics.Color.parseColor("#$clean"))
            else -> fallback
        }
    }.getOrDefault(fallback)
}

fun paletteForPreset(
    preset: ImranThemePreset,
    personalization: PersonalizationSettings? = null
): ImranPalette {
    val base = when (preset) {
        ImranThemePreset.CYBER -> ImranPalette(
            accent = Color(0xFF22D3EE),
            accentBlue = Color(0xFF38BDF8),
            accentViolet = Color(0xFF818CF8),
            accentSoft = Color(0x2822D3EE)
        )
        ImranThemePreset.NEON_PURPLE -> ImranPalette(
            accent = Color(0xFFC084FC),
            accentBlue = Color(0xFFA855F7),
            accentViolet = Color(0xFF38BDF8),
            accentSoft = Color(0x2CA855F7)
        )
        ImranThemePreset.MIDNIGHT -> ImranPalette(
            background = Color(0xFF020408),
            navy = Color(0xFF050A14),
            accent = Color(0xFF60A5FA),
            accentBlue = Color(0xFF3B82F6),
            accentViolet = Color(0xFF93C5FD),
            accentSoft = Color(0x243B82F6)
        )
        ImranThemePreset.AURORA -> ImranPalette(
            accent = Color(0xFF22D3EE),
            accentBlue = Color(0xFF34D399),
            accentViolet = Color(0xFF818CF8),
            accentSoft = Color(0x2834D399)
        )
        ImranThemePreset.CYBER_BLUE -> ImranPalette(
            accent = Color(0xFF38BDF8),
            accentBlue = Color(0xFF0EA5E9),
            accentViolet = Color(0xFF6366F1),
            accentSoft = Color(0x2C0EA5E9)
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

    if (personalization == null) return base

    val accent = parseHexColor(personalization.accentColorHex, base.accent)
    val primary = parseHexColor(personalization.primaryColorHex, base.accentBlue)
    val glow = parseHexColor(personalization.glowColorHex, base.accentViolet)
    val surface = when (personalization.interfaceStyle) {
        InterfaceStyle.GLASSMORPHISM -> Color(0xBF0A1120)
        InterfaceStyle.CYBERPUNK -> Color(0xDD060A18)
        InterfaceStyle.MINIMALIST -> Color(0xEC090D16)
        InterfaceStyle.LUXURY -> Color(0xCC090E1C)
    }

    return base.copy(
        accent = accent,
        accentBlue = primary,
        accentViolet = glow,
        accentSoft = accent.copy(alpha = 0.16f),
        surface = surface,
        borderSubtle = if (personalization.interfaceStyle == InterfaceStyle.CYBERPUNK) {
            accent.copy(alpha = 0.42f)
        } else {
            base.borderSubtle
        },
        interfaceStyle = personalization.interfaceStyle
    )
}

@Composable
fun ImranTheme(
    preset: ImranThemePreset = ImranThemePreset.CYBER,
    personalization: PersonalizationSettings? = null,
    content: @Composable () -> Unit
) {
    val palette = paletteForPreset(preset, personalization)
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
