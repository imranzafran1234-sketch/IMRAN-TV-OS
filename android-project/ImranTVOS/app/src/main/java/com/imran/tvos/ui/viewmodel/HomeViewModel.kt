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
import com.imran.tvos.data.model.MediaEntry
import com.imran.tvos.data.model.PersonalizationSettings
import com.imran.tvos.data.model.SavedThemeProfile
import com.imran.tvos.data.model.SystemMetrics
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.data.repository.AiProvider
import com.imran.tvos.data.repository.InstalledAppsRepository
import com.imran.tvos.data.repository.MediaRepository
import com.imran.tvos.data.repository.ProxyBackendAiProvider
import com.imran.tvos.data.repository.SettingsRepository
import com.imran.tvos.data.repository.SystemMonitorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val settingsRepo = SettingsRepository(application)
    private val mediaRepo = MediaRepository(application)
    private val monitorRepo = SystemMonitorRepository(application)
    private val aiProvider: AiProvider = ProxyBackendAiProvider()

    val deviceSpecs = DeviceSpecs()

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings()
    )

    val favoritePackages: StateFlow<Set<String>> = settingsRepo.favoritePackagesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet()
    )

    val recentPackages: StateFlow<List<String>> = settingsRepo.recentPackagesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val savedProfiles: StateFlow<List<SavedThemeProfile>> = settingsRepo.profilesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _installedApps = MutableStateFlow<List<TvApp>>(emptyList())
    val installedApps: StateFlow<List<TvApp>> = _installedApps.asStateFlow()

    private val _appsLoading = MutableStateFlow(true)
    val appsLoading: StateFlow<Boolean> = _appsLoading.asStateFlow()

    private val _mediaItems = MutableStateFlow<List<MediaEntry>>(emptyList())
    val mediaItems: StateFlow<List<MediaEntry>> = _mediaItems.asStateFlow()

    private val _mediaLoading = MutableStateFlow(false)
    val mediaLoading: StateFlow<Boolean> = _mediaLoading.asStateFlow()

    private val _systemMetrics = MutableStateFlow(monitorRepo.snapshot())
    val systemMetrics: StateFlow<SystemMetrics> = _systemMetrics.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Selamat datang ke IMRAN AI. Taip atau sebut soalan anda — ia akan terus disambung ke aplikasi AI pilihan anda atau Apl Pembantu Digital Android TV tanpa perlu alamat pelayan lokal."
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
        refreshSystemMetrics()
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
            .onSuccess {
                viewModelScope.launch { settingsRepo.recordRecentPackage(packageName) }
            }
            .onFailure {
                _statusBanner.value = "Tidak dapat membuka $label: ${it.message}"
            }
    }

    fun toggleFavorite(packageName: String) {
        viewModelScope.launch { settingsRepo.toggleFavoritePackage(packageName) }
    }

    fun scanLocalMedia() {
        viewModelScope.launch {
            _mediaLoading.value = true
            mediaRepo.loadLocalMedia()
                .onSuccess { _mediaItems.value = it }
                .onFailure {
                    _statusBanner.value = "Gagal mengimbas media tempatan: ${it.message}"
                }
            _mediaLoading.value = false
        }
    }

    fun openMedia(entry: MediaEntry) {
        mediaRepo.openMedia(entry)
            .onFailure {
                _statusBanner.value = "Tiada pemain Android sesuai untuk ${entry.title}."
            }
    }

    fun refreshSystemMetrics() {
        _systemMetrics.value = monitorRepo.snapshot()
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun sendAiMessage(text: String) {
        val clean = text.trim()
        if (clean.isBlank() || _aiLoading.value) return

        _chatMessages.value = _chatMessages.value + ChatMessage(isUser = true, text = clean)
        _aiError.value = null
        _aiLoading.value = true

        val app = getApplication<Application>()
        val currentSettings = settings.value

        viewModelScope.launch {
            // 1. Jika pengguna memilih aplikasi AI sendiri, hantar mesej terus ke aplikasi itu
            if (currentSettings.customAiPackageName.isNotBlank()) {
                val label = currentSettings.customAiAppLabel.ifBlank { currentSettings.customAiPackageName }
                val sent = com.imran.tvos.data.repository.DigitalAssistantHelper.sendMessageToApp(
                    app,
                    currentSettings.customAiPackageName,
                    clean
                )
                if (sent) {
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        isUser = false,
                        text = "Mesej dihantar terus ke aplikasi AI pilihan anda: $label (juga disalin ke papan keratan)."
                    )
                } else {
                    _aiError.value = "Tidak dapat membuka aplikasi AI '$label'. Sila semak dalam Tetapan."
                }
                _aiLoading.value = false
                return@launch
            }

            // 2. Secara lalai (atau jika mod Pembantu Digital aktif), terus sambung ke Apl Pembantu Digital Android TV
            val hasProxyServer = (aiProvider as? ProxyBackendAiProvider)?.hasConfiguredServer() == true
            if (currentSettings.useSystemDigitalAssistant || !hasProxyServer) {
                com.imran.tvos.data.repository.DigitalAssistantHelper.sendMessageToAssistant(app, clean)
                    .onSuccess { targetLabel ->
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            isUser = false,
                            text = "Disambung terus ke $targetLabel — mesej anda telah dihantar (dan disalin ke papan keratan)."
                        )
                    }
                    .onFailure { err ->
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            isUser = false,
                            text = err.message ?: "Sila tetapkan Apl Pembantu Digital dalam Tetapan Android TV."
                        )
                    }
                _aiLoading.value = false
                return@launch
            }

            // 3. Sandaran proksi jika alamat pelayan benar-benar dikonfigurasi
            val history = _chatMessages.value.map { msg ->
                (if (msg.isUser) "user" else "assistant") to msg.text
            }
            aiProvider.sendMessage(clean, history)
                .onSuccess { reply ->
                    _chatMessages.value = _chatMessages.value + ChatMessage(isUser = false, text = reply)
                }
                .onFailure {
                    com.imran.tvos.data.repository.DigitalAssistantHelper.sendMessageToAssistant(app, clean)
                        .onSuccess { targetLabel ->
                            _chatMessages.value = _chatMessages.value + ChatMessage(
                                isUser = false,
                                text = "Disambung terus ke $targetLabel."
                            )
                        }
                        .onFailure { err ->
                            _aiError.value = err.message ?: "Gagal menghubungi Apl Pembantu Digital."
                        }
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

    fun setCustomAiApp(packageName: String, label: String) {
        viewModelScope.launch {
            settingsRepo.setCustomAiApp(packageName, label)
            _statusBanner.value = "Aplikasi AI '$label' telah ditetapkan."
        }
    }

    fun clearCustomAiApp() {
        viewModelScope.launch {
            settingsRepo.clearCustomAiApp()
            _statusBanner.value = "Kembali menggunakan IMRAN AI terbina dalam."
        }
    }

    fun setAutoLaunchCustomAi(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAutoLaunchCustomAi(enabled) }
    }

    fun setUseSystemDigitalAssistant(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setUseSystemDigitalAssistant(enabled)
            _statusBanner.value = if (enabled) {
                "Mod Apl Pembantu Digital Android TV diaktifkan."
            } else {
                "Mod Apl Pembantu Digital dinyahaktifkan."
            }
        }
    }

    fun openDigitalAssistantSettings() {
        val opened = com.imran.tvos.data.repository.DigitalAssistantHelper.openDigitalAssistantSettings(getApplication())
        if (!opened) {
            _statusBanner.value = "Tetapan Apl Pembantu Digital tidak tersedia pada peranti ini."
        }
    }

    fun launchDigitalAssistant() {
        val ok = com.imran.tvos.data.repository.DigitalAssistantHelper.launchDigitalAssistant(getApplication())
        if (!ok) {
            _statusBanner.value = "Tiada Apl Pembantu Digital ditetapkan dalam Tetapan Android TV."
        }
    }

    fun setForceBootLaunch(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setForceBootLaunch(enabled)
            _statusBanner.value = if (enabled) {
                "Paksa masuk semasa TV dihidupkan (offline/online) diaktifkan."
            } else {
                "Paksa masuk semasa boot dinyahaktifkan."
            }
        }
    }

    fun showBanner(message: String) {
        _statusBanner.value = message
    }

    fun applyPersonalization(theme: ImranThemePreset, p: PersonalizationSettings) {
        viewModelScope.launch {
            settingsRepo.savePersonalization(theme, p)
            _statusBanner.value = "Tema ${theme.displayName} disimpan ke DataStore."
        }
    }

    fun saveThemeProfile(name: String, theme: ImranThemePreset, p: PersonalizationSettings) {
        viewModelScope.launch { settingsRepo.saveProfile(name, theme, p) }
    }

    fun deleteThemeProfile(profileId: String) {
        viewModelScope.launch { settingsRepo.deleteProfile(profileId) }
    }

    fun resetPersonalization() {
        viewModelScope.launch {
            settingsRepo.resetPersonalization()
            _statusBanner.value = "Penampilan dikembalikan ke tetapan asal."
        }
    }

    fun exportThemeJson(theme: ImranThemePreset, p: PersonalizationSettings): String =
        settingsRepo.exportBackupJson(theme, p)

    fun importThemeJson(rawJson: String) {
        viewModelScope.launch {
            settingsRepo.importBackupJson(rawJson)
                .onSuccess { theme -> _statusBanner.value = "Sandaran tema ${theme.displayName} berjaya dipulihkan." }
                .onFailure { _statusBanner.value = "Format JSON tidak sah." }
        }
    }
}
