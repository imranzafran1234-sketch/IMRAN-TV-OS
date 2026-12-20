package com.imran.tvos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.CardScale
import com.imran.tvos.data.model.ChatMessage
import com.imran.tvos.data.model.DeviceSpecs
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.data.repository.AiProvider
import com.imran.tvos.data.repository.InstalledAppsRepository
import com.imran.tvos.data.repository.ProxyBackendAiProvider
import com.imran.tvos.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val settingsRepo = SettingsRepository(application)
    private val aiProvider: AiProvider = ProxyBackendAiProvider()

    val deviceSpecs = DeviceSpecs()

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings()
    )

    private val _installedApps = MutableStateFlow<List<TvApp>>(emptyList())
    val installedApps: StateFlow<List<TvApp>> = _installedApps.asStateFlow()

    private val _appsLoading = MutableStateFlow(true)
    val appsLoading: StateFlow<Boolean> = _appsLoading.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Selamat datang ke IMRAN AI pada Tanix TX6. Taip soalan anda atau tekan ikon mikrofon jika peranti menyokong input suara."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    init {
        refreshInstalledApps()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _appsLoading.value = true
            appsRepo.loadInstalledApps()
                .onSuccess { _installedApps.value = it }
                .onFailure {
                    _statusBanner.value = "Gagal mengesan aplikasi terpasang: ${it.message}"
                }
            _appsLoading.value = false
        }
    }

    fun launchApp(packageName: String, label: String) {
        appsRepo.launchApp(packageName)
            .onFailure {
                _statusBanner.value = "Tidak dapat membuka $label: ${it.message}"
            }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun sendAiMessage(text: String) {
        val clean = text.trim()
        if (clean.isBlank() || _aiLoading.value) return

        val history = _chatMessages.value.map { msg ->
            (if (msg.isUser) "user" else "assistant") to msg.text
        }
        _chatMessages.value = _chatMessages.value + ChatMessage(isUser = true, text = clean)
        _aiError.value = null
        _aiLoading.value = true

        viewModelScope.launch {
            aiProvider.sendMessage(clean, history)
                .onSuccess { reply ->
                    _chatMessages.value = _chatMessages.value + ChatMessage(isUser = false, text = reply)
                }
                .onFailure { err ->
                    _aiError.value = err.message ?: "Gagal menghubungi IMRAN AI."
                }
            _aiLoading.value = false
        }
    }

    fun clearChatHistory() {
        _chatMessages.value = listOf(
            ChatMessage(
                isUser = false,
                text = "Sejarah perbualan telah dikosongkan. Apa yang boleh saya bantu hari ini?"
            )
        )
        _aiError.value = null
    }

    fun updateTheme(preset: ImranThemePreset) = viewModelScope.launch { settingsRepo.updateTheme(preset) }
    fun updateAnimationLevel(level: AnimationLevel) = viewModelScope.launch { settingsRepo.updateAnimationLevel(level) }
    fun updateCardScale(scale: CardScale) = viewModelScope.launch { settingsRepo.updateCardScale(scale) }
    fun setNavigationSounds(enabled: Boolean) = viewModelScope.launch { settingsRepo.setNavigationSounds(enabled) }
    fun setShowSystemInfoBar(visible: Boolean) = viewModelScope.launch { settingsRepo.setShowSystemInfoBar(visible) }
    fun setShowBootAnimation(enabled: Boolean) = viewModelScope.launch { settingsRepo.setShowBootAnimation(enabled) }
    fun setAiVoiceEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setAiVoiceEnabled(enabled) }
}
