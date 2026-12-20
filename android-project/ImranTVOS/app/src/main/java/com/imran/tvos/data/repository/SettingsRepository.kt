package com.imran.tvos.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.CardScale
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.data.model.InterfaceStyle
import com.imran.tvos.data.model.LayoutMode
import com.imran.tvos.data.model.PanelSize
import com.imran.tvos.data.model.PersonalizationSettings
import com.imran.tvos.data.model.SavedThemeProfile
import com.imran.tvos.data.model.ScreensaverMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.imranDataStore: DataStore<Preferences> by preferencesDataStore(name = "imran_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preset")
        val ANIMATION = stringPreferencesKey("animation_level")
        val CARD_SCALE = stringPreferencesKey("card_scale")
        val NAV_SOUNDS = booleanPreferencesKey("nav_sounds")
        val SYSTEM_BAR = booleanPreferencesKey("show_system_bar")
        val BOOT_ANIM = booleanPreferencesKey("show_boot_anim")
        val AI_VOICE = booleanPreferencesKey("ai_voice_enabled")
        val CUSTOM_AI_PKG = stringPreferencesKey("custom_ai_package_name")
        val CUSTOM_AI_LABEL = stringPreferencesKey("custom_ai_app_label")
        val AUTO_LAUNCH_CUSTOM_AI = booleanPreferencesKey("auto_launch_custom_ai")
        val USE_SYSTEM_ASSISTANT = booleanPreferencesKey("use_system_digital_assistant")
        val FORCE_BOOT_LAUNCH = booleanPreferencesKey("force_boot_launch")
        val VIDEO_4K_BOOST = booleanPreferencesKey("video_4k_boost_enabled")
        val PREFER_EXTERNAL_PLAYER = booleanPreferencesKey("prefer_external_video_player")

        // V2 Personalization & App Library 2.0 keys
        val PRIMARY_HEX = stringPreferencesKey("p_primary_hex")
        val ACCENT_HEX = stringPreferencesKey("p_accent_hex")
        val GLOW_HEX = stringPreferencesKey("p_glow_hex")
        val INTERFACE_STYLE = stringPreferencesKey("p_interface_style")
        val WALLPAPER_ID = stringPreferencesKey("p_wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("p_custom_wallpaper_uri")
        val ANIMATED_WALLPAPER = booleanPreferencesKey("p_animated_wallpaper")
        val PAGE_TRANSITIONS = booleanPreferencesKey("p_page_transitions")
        val GLOW_EFFECTS = booleanPreferencesKey("p_glow_effects")
        val AMBIENT_LIGHTING = booleanPreferencesKey("p_ambient_lighting")
        val AMBIENT_INTENSITY = intPreferencesKey("p_ambient_intensity")
        val LAYOUT_MODE = stringPreferencesKey("p_layout_mode")
        val PANEL_SIZE = stringPreferencesKey("p_panel_size")
        val WIDGET_CLOCK = booleanPreferencesKey("p_widget_clock")
        val WIDGET_DATE = booleanPreferencesKey("p_widget_date")
        val WIDGET_SYSTEM = booleanPreferencesKey("p_widget_system")
        val WIDGET_WEATHER = booleanPreferencesKey("p_widget_weather")
        val SCREENSAVER_MODE = stringPreferencesKey("p_screensaver_mode")
        val STARTUP_CINEMATIC = booleanPreferencesKey("p_startup_cinematic")
        val VISUALIZER_ENABLED = booleanPreferencesKey("p_visualizer_enabled")
        val AUTO_SCHEDULE = booleanPreferencesKey("p_auto_schedule")
        val DAY_START_HOUR = intPreferencesKey("p_day_start_hour")
        val NIGHT_START_HOUR = intPreferencesKey("p_night_start_hour")
        val DAY_THEME = stringPreferencesKey("p_day_theme")
        val NIGHT_THEME = stringPreferencesKey("p_night_theme")

        val FAVORITES = stringSetPreferencesKey("favorite_packages_v2")
        val RECENTS = stringPreferencesKey("recent_packages_v2")
        val PROFILES_JSON = stringPreferencesKey("profiles_json_v2")
    }

    val settingsFlow: Flow<AppSettings> = context.imranDataStore.data.map { prefs ->
        val p = PersonalizationSettings(
            primaryColorHex = prefs[Keys.PRIMARY_HEX] ?: "#38BDF8",
            accentColorHex = prefs[Keys.ACCENT_HEX] ?: "#22D3EE",
            glowColorHex = prefs[Keys.GLOW_HEX] ?: "#818CF8",
            interfaceStyle = parseEnum(prefs[Keys.INTERFACE_STYLE], InterfaceStyle.GLASSMORPHISM),
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: "mountain-stars",
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI] ?: "",
            animatedWallpaper = prefs[Keys.ANIMATED_WALLPAPER] ?: true,
            pageTransitions = prefs[Keys.PAGE_TRANSITIONS] ?: true,
            glowEffects = prefs[Keys.GLOW_EFFECTS] ?: true,
            ambientLighting = prefs[Keys.AMBIENT_LIGHTING] ?: true,
            ambientIntensity = (prefs[Keys.AMBIENT_INTENSITY] ?: 68).coerceIn(0, 100),
            layoutMode = parseEnum(prefs[Keys.LAYOUT_MODE], LayoutMode.GRID),
            panelSize = parseEnum(prefs[Keys.PANEL_SIZE], PanelSize.BALANCED),
            showWidgetClock = prefs[Keys.WIDGET_CLOCK] ?: true,
            showWidgetDate = prefs[Keys.WIDGET_DATE] ?: true,
            showWidgetSystem = prefs[Keys.WIDGET_SYSTEM] ?: true,
            showWidgetWeather = prefs[Keys.WIDGET_WEATHER] ?: false,
            screensaverMode = parseEnum(prefs[Keys.SCREENSAVER_MODE], ScreensaverMode.CLOCK),
            startupCinematic = prefs[Keys.STARTUP_CINEMATIC] ?: true,
            visualizerEnabled = prefs[Keys.VISUALIZER_ENABLED] ?: false,
            autoScheduleEnabled = prefs[Keys.AUTO_SCHEDULE] ?: false,
            dayStartHour = (prefs[Keys.DAY_START_HOUR] ?: 7).coerceIn(0, 23),
            nightStartHour = (prefs[Keys.NIGHT_START_HOUR] ?: 19).coerceIn(0, 23),
            dayTheme = parseEnum(prefs[Keys.DAY_THEME], ImranThemePreset.CYBER_BLUE),
            nightTheme = parseEnum(prefs[Keys.NIGHT_THEME], ImranThemePreset.CYBER)
        )

        AppSettings(
            themePreset = parseEnum(prefs[Keys.THEME], ImranThemePreset.CYBER),
            animationLevel = parseEnum(prefs[Keys.ANIMATION], AnimationLevel.SMOOTH),
            cardScale = parseEnum(prefs[Keys.CARD_SCALE], CardScale.STANDARD),
            navigationSoundsEnabled = prefs[Keys.NAV_SOUNDS] ?: true,
            showSystemInfoBar = prefs[Keys.SYSTEM_BAR] ?: true,
            showBootAnimation = prefs[Keys.BOOT_ANIM] ?: true,
            aiVoiceEnabled = prefs[Keys.AI_VOICE] ?: true,
            customAiPackageName = prefs[Keys.CUSTOM_AI_PKG] ?: "",
            customAiAppLabel = prefs[Keys.CUSTOM_AI_LABEL] ?: "",
            autoLaunchCustomAi = prefs[Keys.AUTO_LAUNCH_CUSTOM_AI] ?: false,
            useSystemDigitalAssistant = prefs[Keys.USE_SYSTEM_ASSISTANT] ?: true,
            forceBootLaunch = prefs[Keys.FORCE_BOOT_LAUNCH] ?: true,
            video4kBoostEnabled = prefs[Keys.VIDEO_4K_BOOST] ?: true,
            preferExternalVideoPlayer = prefs[Keys.PREFER_EXTERNAL_PLAYER] ?: false,
            personalization = p
        )
    }

    val favoritePackagesFlow: Flow<Set<String>> = context.imranDataStore.data.map { prefs ->
        prefs[Keys.FAVORITES] ?: emptySet()
    }

    val recentPackagesFlow: Flow<List<String>> = context.imranDataStore.data.map { prefs ->
        val raw = prefs[Keys.RECENTS].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }
    }

    val profilesFlow: Flow<List<SavedThemeProfile>> = context.imranDataStore.data.map { prefs ->
        decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty())
    }

    suspend fun updateTheme(preset: ImranThemePreset) {
        context.imranDataStore.edit {
            it[Keys.THEME] = preset.name
            it[Keys.PRIMARY_HEX] = preset.primaryHex
            it[Keys.ACCENT_HEX] = preset.accentHex
            it[Keys.GLOW_HEX] = preset.glowHex
        }
    }

    suspend fun updateAnimationLevel(level: AnimationLevel) {
        context.imranDataStore.edit { it[Keys.ANIMATION] = level.name }
    }

    suspend fun updateCardScale(scale: CardScale) {
        context.imranDataStore.edit { it[Keys.CARD_SCALE] = scale.name }
    }

    suspend fun setNavigationSounds(enabled: Boolean) {
        context.imranDataStore.edit { it[Keys.NAV_SOUNDS] = enabled }
    }

    suspend fun setShowSystemInfoBar(visible: Boolean) {
        context.imranDataStore.edit { it[Keys.SYSTEM_BAR] = visible }
    }

    suspend fun setShowBootAnimation(enabled: Boolean) {
        context.imranDataStore.edit { it[Keys.BOOT_ANIM] = enabled }
    }

    suspend fun setAiVoiceEnabled(enabled: Boolean) {
        context.imranDataStore.edit { it[Keys.AI_VOICE] = enabled }
    }

    suspend fun setCustomAiApp(packageName: String, label: String) {
        context.imranDataStore.edit {
            it[Keys.CUSTOM_AI_PKG] = packageName.trim()
            it[Keys.CUSTOM_AI_LABEL] = label.trim()
            it[Keys.USE_SYSTEM_ASSISTANT] = false
        }
    }

    suspend fun clearCustomAiApp() {
        context.imranDataStore.edit {
            it[Keys.CUSTOM_AI_PKG] = ""
            it[Keys.CUSTOM_AI_LABEL] = ""
            it[Keys.AUTO_LAUNCH_CUSTOM_AI] = false
            it[Keys.USE_SYSTEM_ASSISTANT] = false
        }
    }

    suspend fun setAutoLaunchCustomAi(enabled: Boolean) {
        context.imranDataStore.edit { it[Keys.AUTO_LAUNCH_CUSTOM_AI] = enabled }
    }

    suspend fun setUseSystemDigitalAssistant(enabled: Boolean) {
        context.imranDataStore.edit { it[Keys.USE_SYSTEM_ASSISTANT] = enabled }
    }

    suspend fun setForceBootLaunch(enabled: Boolean) {
        context.getSharedPreferences(
            com.imran.tvos.receiver.BootCompletedReceiver.PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean(com.imran.tvos.receiver.BootCompletedReceiver.KEY_FORCE_BOOT_LAUNCH, enabled)
            .apply()
        context.imranDataStore.edit { it[Keys.FORCE_BOOT_LAUNCH] = enabled }
    }

    suspend fun setVideo4kBoostEnabled(enabled: Boolean) {
        context.imranDataStore.edit { it[Keys.VIDEO_4K_BOOST] = enabled }
    }

    suspend fun setPreferExternalVideoPlayer(enabled: Boolean) {
        context.imranDataStore.edit { it[Keys.PREFER_EXTERNAL_PLAYER] = enabled }
    }

    suspend fun savePersonalization(theme: ImranThemePreset, p: PersonalizationSettings) {
        context.imranDataStore.edit { prefs ->
            prefs[Keys.THEME] = theme.name
            prefs[Keys.PRIMARY_HEX] = p.primaryColorHex
            prefs[Keys.ACCENT_HEX] = p.accentColorHex
            prefs[Keys.GLOW_HEX] = p.glowColorHex
            prefs[Keys.INTERFACE_STYLE] = p.interfaceStyle.name
            prefs[Keys.WALLPAPER_ID] = p.wallpaperId
            prefs[Keys.CUSTOM_WALLPAPER_URI] = p.customWallpaperUri
            prefs[Keys.ANIMATED_WALLPAPER] = p.animatedWallpaper
            prefs[Keys.PAGE_TRANSITIONS] = p.pageTransitions
            prefs[Keys.GLOW_EFFECTS] = p.glowEffects
            prefs[Keys.AMBIENT_LIGHTING] = p.ambientLighting
            prefs[Keys.AMBIENT_INTENSITY] = p.ambientIntensity.coerceIn(0, 100)
            prefs[Keys.LAYOUT_MODE] = p.layoutMode.name
            prefs[Keys.PANEL_SIZE] = p.panelSize.name
            prefs[Keys.WIDGET_CLOCK] = p.showWidgetClock
            prefs[Keys.WIDGET_DATE] = p.showWidgetDate
            prefs[Keys.WIDGET_SYSTEM] = p.showWidgetSystem
            prefs[Keys.WIDGET_WEATHER] = p.showWidgetWeather
            prefs[Keys.SCREENSAVER_MODE] = p.screensaverMode.name
            prefs[Keys.STARTUP_CINEMATIC] = p.startupCinematic
            prefs[Keys.VISUALIZER_ENABLED] = p.visualizerEnabled
            prefs[Keys.AUTO_SCHEDULE] = p.autoScheduleEnabled
            prefs[Keys.DAY_START_HOUR] = p.dayStartHour.coerceIn(0, 23)
            prefs[Keys.NIGHT_START_HOUR] = p.nightStartHour.coerceIn(0, 23)
            prefs[Keys.DAY_THEME] = p.dayTheme.name
            prefs[Keys.NIGHT_THEME] = p.nightTheme.name
        }
    }

    suspend fun resetPersonalization() {
        savePersonalization(ImranThemePreset.CYBER, PersonalizationSettings())
    }

    suspend fun toggleFavoritePackage(packageName: String) {
        context.imranDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            if (current.contains(packageName)) current.remove(packageName) else current.add(packageName)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun recordRecentPackage(packageName: String) {
        context.imranDataStore.edit { prefs ->
            val existing = prefs[Keys.RECENTS].orEmpty().split(",").filter { it.isNotBlank() && it != packageName }
            val updated = (listOf(packageName) + existing).take(12)
            prefs[Keys.RECENTS] = updated.joinToString(",")
        }
    }

    suspend fun saveProfile(name: String, theme: ImranThemePreset, p: PersonalizationSettings) {
        context.imranDataStore.edit { prefs ->
            val list = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty()).toMutableList()
            val stamp = SimpleDateFormat("dd/MM/yyyy", Locale("ms", "MY")).format(Date())
            val profile = SavedThemeProfile(
                id = "prof-${System.currentTimeMillis()}",
                name = name.trim().ifBlank { "Profil Pengguna" },
                themePreset = theme,
                personalization = p,
                updatedAt = stamp
            )
            list.add(0, profile)
            prefs[Keys.PROFILES_JSON] = encodeProfiles(list.take(12))
        }
    }

    suspend fun deleteProfile(profileId: String) {
        context.imranDataStore.edit { prefs ->
            val updated = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty()).filterNot { it.id == profileId }
            prefs[Keys.PROFILES_JSON] = encodeProfiles(updated)
        }
    }

    fun exportBackupJson(theme: ImranThemePreset, p: PersonalizationSettings): String {
        val root = JSONObject()
        root.put("version", "2.0.0")
        root.put("theme", theme.name)
        root.put("personalization", personalizationToJson(p))
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<ImranThemePreset> = runCatching {
        val root = JSONObject(rawJson)
        val theme = parseEnum(root.optString("theme"), ImranThemePreset.CYBER)
        val pObj = root.optJSONObject("personalization") ?: JSONObject()
        val p = jsonToPersonalization(pObj)
        savePersonalization(theme, p)
        theme
    }

    private fun personalizationToJson(p: PersonalizationSettings): JSONObject = JSONObject().apply {
        put("primaryColorHex", p.primaryColorHex)
        put("accentColorHex", p.accentColorHex)
        put("glowColorHex", p.glowColorHex)
        put("interfaceStyle", p.interfaceStyle.name)
        put("wallpaperId", p.wallpaperId)
        put("animatedWallpaper", p.animatedWallpaper)
        put("pageTransitions", p.pageTransitions)
        put("glowEffects", p.glowEffects)
        put("ambientLighting", p.ambientLighting)
        put("ambientIntensity", p.ambientIntensity)
        put("layoutMode", p.layoutMode.name)
        put("panelSize", p.panelSize.name)
        put("showWidgetClock", p.showWidgetClock)
        put("showWidgetDate", p.showWidgetDate)
        put("showWidgetSystem", p.showWidgetSystem)
        put("showWidgetWeather", p.showWidgetWeather)
        put("screensaverMode", p.screensaverMode.name)
        put("startupCinematic", p.startupCinematic)
        put("visualizerEnabled", p.visualizerEnabled)
        put("autoScheduleEnabled", p.autoScheduleEnabled)
        put("dayStartHour", p.dayStartHour)
        put("nightStartHour", p.nightStartHour)
        put("dayTheme", p.dayTheme.name)
        put("nightTheme", p.nightTheme.name)
    }

    private fun jsonToPersonalization(obj: JSONObject): PersonalizationSettings = PersonalizationSettings(
        primaryColorHex = obj.optString("primaryColorHex", "#38BDF8"),
        accentColorHex = obj.optString("accentColorHex", "#22D3EE"),
        glowColorHex = obj.optString("glowColorHex", "#818CF8"),
        interfaceStyle = parseEnum(obj.optString("interfaceStyle"), InterfaceStyle.GLASSMORPHISM),
        wallpaperId = obj.optString("wallpaperId", "mountain-stars"),
        animatedWallpaper = obj.optBoolean("animatedWallpaper", true),
        pageTransitions = obj.optBoolean("pageTransitions", true),
        glowEffects = obj.optBoolean("glowEffects", true),
        ambientLighting = obj.optBoolean("ambientLighting", true),
        ambientIntensity = obj.optInt("ambientIntensity", 68).coerceIn(0, 100),
        layoutMode = parseEnum(obj.optString("layoutMode"), LayoutMode.GRID),
        panelSize = parseEnum(obj.optString("panelSize"), PanelSize.BALANCED),
        showWidgetClock = obj.optBoolean("showWidgetClock", true),
        showWidgetDate = obj.optBoolean("showWidgetDate", true),
        showWidgetSystem = obj.optBoolean("showWidgetSystem", true),
        showWidgetWeather = obj.optBoolean("showWidgetWeather", false),
        screensaverMode = parseEnum(obj.optString("screensaverMode"), ScreensaverMode.CLOCK),
        startupCinematic = obj.optBoolean("startupCinematic", true),
        visualizerEnabled = obj.optBoolean("visualizerEnabled", false),
        autoScheduleEnabled = obj.optBoolean("autoScheduleEnabled", false),
        dayStartHour = obj.optInt("dayStartHour", 7).coerceIn(0, 23),
        nightStartHour = obj.optInt("nightStartHour", 19).coerceIn(0, 23),
        dayTheme = parseEnum(obj.optString("dayTheme"), ImranThemePreset.CYBER_BLUE),
        nightTheme = parseEnum(obj.optString("nightTheme"), ImranThemePreset.CYBER)
    )

    private fun encodeProfiles(profiles: List<SavedThemeProfile>): String {
        val arr = JSONArray()
        profiles.forEach { profile ->
            val item = JSONObject().apply {
                put("id", profile.id)
                put("name", profile.name)
                put("theme", profile.themePreset.name)
                put("updatedAt", profile.updatedAt)
                put("personalization", personalizationToJson(profile.personalization))
            }
            arr.put(item)
        }
        return arr.toString()
    }

    private fun decodeProfiles(raw: String): List<SavedThemeProfile> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        SavedThemeProfile(
                            id = obj.optString("id", "prof-$i"),
                            name = obj.optString("name", "Profil"),
                            themePreset = parseEnum(obj.optString("theme"), ImranThemePreset.CYBER),
                            personalization = jsonToPersonalization(obj.optJSONObject("personalization") ?: JSONObject()),
                            updatedAt = obj.optString("updatedAt", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private inline fun <reified T : Enum<T>> parseEnum(value: String?, fallback: T): T {
        if (value.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)
    }
}
