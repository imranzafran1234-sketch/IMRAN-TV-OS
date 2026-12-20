package com.imran.tvos.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.CardScale
import com.imran.tvos.data.model.ImranThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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
    }

    val settingsFlow: Flow<AppSettings> = context.imranDataStore.data.map { prefs ->
        AppSettings(
            themePreset = runCatching {
                ImranThemePreset.valueOf(prefs[Keys.THEME] ?: ImranThemePreset.CYBER.name)
            }.getOrDefault(ImranThemePreset.CYBER),
            animationLevel = runCatching {
                AnimationLevel.valueOf(prefs[Keys.ANIMATION] ?: AnimationLevel.SMOOTH.name)
            }.getOrDefault(AnimationLevel.SMOOTH),
            cardScale = runCatching {
                CardScale.valueOf(prefs[Keys.CARD_SCALE] ?: CardScale.STANDARD.name)
            }.getOrDefault(CardScale.STANDARD),
            navigationSoundsEnabled = prefs[Keys.NAV_SOUNDS] ?: true,
            showSystemInfoBar = prefs[Keys.SYSTEM_BAR] ?: true,
            showBootAnimation = prefs[Keys.BOOT_ANIM] ?: true,
            aiVoiceEnabled = prefs[Keys.AI_VOICE] ?: true
        )
    }

    suspend fun updateTheme(preset: ImranThemePreset) {
        context.imranDataStore.edit { it[Keys.THEME] = preset.name }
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
}
