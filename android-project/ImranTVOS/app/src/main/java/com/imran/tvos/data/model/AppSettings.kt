package com.imran.tvos.data.model

enum class ImranThemePreset(val displayName: String) {
    CYBER("Cyber Navy"),
    CYAN("Neon Sian"),
    EMERALD("Zamrud Digital"),
    AMBER("Amber Horizon"),
    GLACIER("Glasier Putih")
}

enum class AnimationLevel(val displayName: String) {
    SMOOTH("Lancar"),
    MINIMAL("Minimum"),
    NONE("Tiada")
}

enum class CardScale(val displayName: String) {
    COMPACT("Padat"),
    STANDARD("Standard"),
    LARGE("Besar")
}

data class AppSettings(
    val themePreset: ImranThemePreset = ImranThemePreset.CYBER,
    val animationLevel: AnimationLevel = AnimationLevel.SMOOTH,
    val cardScale: CardScale = CardScale.STANDARD,
    val navigationSoundsEnabled: Boolean = true,
    val showSystemInfoBar: Boolean = true,
    val showBootAnimation: Boolean = true,
    val aiProviderName: String = "Proksi Pelayan (Boleh Ditukar)",
    val aiVoiceEnabled: Boolean = true
)
