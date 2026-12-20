package com.imran.tvos.data.model

import android.net.Uri

enum class ImranThemePreset(
    val displayName: String,
    val primaryHex: String,
    val accentHex: String,
    val glowHex: String
) {
    CYBER("Cyber Navy", "#38BDF8", "#22D3EE", "#818CF8"),
    NEON_PURPLE("Neon Purple", "#A855F7", "#C084FC", "#818CF8"),
    MIDNIGHT("Midnight Black", "#60A5FA", "#93C5FD", "#38BDF8"),
    AURORA("Aurora", "#34D399", "#22D3EE", "#818CF8"),
    CYBER_BLUE("Cyber Blue", "#0EA5E9", "#38BDF8", "#6366F1"),
    CYAN("Neon Sian", "#22D3EE", "#38BDF8", "#06B6D4"),
    EMERALD("Zamrud Digital", "#34D399", "#2DD4BF", "#38BDF8"),
    AMBER("Amber Horizon", "#FBBF24", "#F59E0B", "#FB923C"),
    GLACIER("Glasier Putih", "#E2E8F0", "#CBD5E1", "#94A3B8")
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

enum class InterfaceStyle(val displayName: String) {
    GLASSMORPHISM("Glassmorphism"),
    CYBERPUNK("Cyberpunk"),
    MINIMALIST("Minimalist"),
    LUXURY("Luxury Premium")
}

enum class ScreensaverMode(val displayName: String) {
    CLOCK("Jam Digital"),
    GALAXY("Galaksi"),
    NATURE("Pemandangan Alam"),
    IDLE("Skrin Rehat Gelap")
}

enum class PanelSize(val displayName: String) {
    COMPACT("Padat"),
    BALANCED("Seimbang"),
    SPACIOUS("Luas")
}

enum class LayoutMode(val displayName: String) {
    GRID("Grid TV"),
    WIDE("Kad Lebar"),
    CINEMA("Sinema")
}

enum class AppCategoryFilter(val displayName: String) {
    ALL("Semua"),
    FAVORITES("Kegemaran"),
    RECENT("Baru Digunakan"),
    LEANBACK("Android TV"),
    OTHER("Lain-lain")
}

enum class MediaCategory(val displayName: String) {
    ALL("Semua"),
    VIDEO("Video"),
    AUDIO("Muzik"),
    IMAGE("Gambar")
}

data class PersonalizationSettings(
    val primaryColorHex: String = "#38BDF8",
    val accentColorHex: String = "#22D3EE",
    val glowColorHex: String = "#818CF8",
    val interfaceStyle: InterfaceStyle = InterfaceStyle.GLASSMORPHISM,
    val wallpaperId: String = "mountain-stars",
    val customWallpaperUri: String = "",
    val animatedWallpaper: Boolean = true,
    val pageTransitions: Boolean = true,
    val glowEffects: Boolean = true,
    val ambientLighting: Boolean = true,
    val ambientIntensity: Int = 68,
    val layoutMode: LayoutMode = LayoutMode.GRID,
    val panelSize: PanelSize = PanelSize.BALANCED,
    val showWidgetClock: Boolean = true,
    val showWidgetDate: Boolean = true,
    val showWidgetSystem: Boolean = true,
    val showWidgetWeather: Boolean = false,
    val screensaverMode: ScreensaverMode = ScreensaverMode.CLOCK,
    val startupCinematic: Boolean = true,
    val visualizerEnabled: Boolean = false,
    val autoScheduleEnabled: Boolean = false,
    val dayStartHour: Int = 7,
    val nightStartHour: Int = 19,
    val dayTheme: ImranThemePreset = ImranThemePreset.CYBER_BLUE,
    val nightTheme: ImranThemePreset = ImranThemePreset.CYBER
)

data class SavedThemeProfile(
    val id: String,
    val name: String,
    val themePreset: ImranThemePreset,
    val personalization: PersonalizationSettings,
    val updatedAt: String
)

data class AppSettings(
    val themePreset: ImranThemePreset = ImranThemePreset.CYBER,
    val animationLevel: AnimationLevel = AnimationLevel.SMOOTH,
    val cardScale: CardScale = CardScale.STANDARD,
    val navigationSoundsEnabled: Boolean = true,
    val showSystemInfoBar: Boolean = true,
    val showBootAnimation: Boolean = true,
    val aiProviderName: String = "Apl Pembantu Digital Android TV",
    val aiVoiceEnabled: Boolean = true,
    val customAiPackageName: String = "",
    val customAiAppLabel: String = "",
    val autoLaunchCustomAi: Boolean = false,
    val useSystemDigitalAssistant: Boolean = true,
    val forceBootLaunch: Boolean = true,
    val video4kBoostEnabled: Boolean = true,
    val preferExternalVideoPlayer: Boolean = false,
    val personalization: PersonalizationSettings = PersonalizationSettings()
)

data class MediaEntry(
    val id: Long,
    val title: String,
    val category: MediaCategory,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val contentUri: Uri,
    val folderLabel: String,
    val width: Int = 0,
    val height: Int = 0
)

data class SystemMetrics(
    val totalRamMb: Long = 0L,
    val availRamMb: Long = 0L,
    val totalStorageGb: Float = 0f,
    val freeStorageGb: Float = 0f,
    val cpuHardware: String = "Tidak tersedia",
    val cpuCores: Int = Runtime.getRuntime().availableProcessors(),
    val supportedAbis: String = "armeabi-v7a, arm64-v8a",
    val screenResolution: String = "1920 × 1080",
    val model: String = "Tanix TX6",
    val androidVersion: String = "Android 9 (API 28)",
    val batteryLevelText: String = "Tidak tersedia (Kuasa AC)",
    val temperatureText: String = "Tidak tersedia",
    val networkStatusText: String = "Tidak diketahui"
)
