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
                text = "Selamat datang ke IMRAN AI. Anda boleh bersembang terus di sini tanpa keluar ke aplikasi lain — sambungan Apl Pembantu Digital Android TV / aplikasi AI pilihan kekal sedia melalui butang Buka Pembantu atau Hantar ke Apl."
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
        if (settings.value.video4kBoostEnabled) {
            com.imran.tvos.data.repository.VideoPlaybackOptimizer.yieldLauncherResources()
        }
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
        if (settings.value.video4kBoostEnabled) {
            com.imran.tvos.data.repository.VideoPlaybackOptimizer.yieldLauncherResources()
        }
        mediaRepo.openMedia(entry)
            .onFailure {
                _statusBanner.value = "Tiada pemain Android sesuai untuk ${entry.title}."
            }
    }

    fun openMediaWithChooser(entry: MediaEntry) {
        if (settings.value.video4kBoostEnabled) {
            com.imran.tvos.data.repository.VideoPlaybackOptimizer.yieldLauncherResources()
        }
        mediaRepo.openMediaWithChooser(entry)
            .onFailure {
                _statusBanner.value = "Tiada pemain video luar ditemui untuk ${entry.title}."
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
            val hasProxyServer = (aiProvider as? ProxyBackendAiProvider)?.hasConfiguredServer() == true
            if (hasProxyServer) {
                val history = _chatMessages.value.map { msg ->
                    (if (msg.isUser) "user" else "assistant") to msg.text
                }
                aiProvider.sendMessage(clean, history)
                    .onSuccess { reply ->
                        _chatMessages.value = _chatMessages.value + ChatMessage(isUser = false, text = reply)
                    }
                    .onFailure {
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            isUser = false,
                            text = buildLocalAssistantReply(clean, currentSettings, app)
                        )
                    }
            } else {
                // Kekalkan perbualan terus di dalam skrin IMRAN AI (tidak keluar ke aplikasi luar)
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    isUser = false,
                    text = buildLocalAssistantReply(clean, currentSettings, app)
                )
            }
            _aiLoading.value = false
        }
    }

    /**
     * Pilihan manual apabila pengguna sendiri menekan butang "Hantar ke Apl".
     * Tidak pernah dipanggil secara automatik oleh butang "Hantar" biasa.
     */
    fun sendMessageToExternalAi(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) {
            _statusBanner.value = "Taip mesej dahulu sebelum menghantar ke aplikasi luar."
            return
        }

        val app = getApplication<Application>()
        val currentSettings = settings.value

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
                    text = "Mesej turut dihantar ke aplikasi AI pilihan anda: $label (dan disalin ke papan keratan)."
                )
            } else {
                _statusBanner.value = "Tidak dapat membuka aplikasi AI '$label'."
            }
            return
        }

        com.imran.tvos.data.repository.DigitalAssistantHelper.sendMessageToAssistant(app, clean)
            .onSuccess { targetLabel ->
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    isUser = false,
                    text = "Mesej turut dihantar ke $targetLabel (dan disalin ke papan keratan)."
                )
            }
            .onFailure { err ->
                _statusBanner.value = err.message ?: "Tiada Apl Pembantu Digital ditetapkan dalam Tetapan Android TV."
            }
    }

    private fun buildLocalAssistantReply(
        query: String,
        currentSettings: AppSettings,
        app: Application
    ): String {
        val lower = query.lowercase()
        val assistantInfo = com.imran.tvos.data.repository.DigitalAssistantHelper.inspect(app)
        val connectedLabel = when {
            currentSettings.customAiPackageName.isNotBlank() ->
                currentSettings.customAiAppLabel.ifBlank { currentSettings.customAiPackageName }
            assistantInfo.hasAssistant -> assistantInfo.label
            else -> "Apl Pembantu Digital Android TV"
        }

        return when {
            listOf("hai", "hello", "hi", "assalam", "salam", "apa khabar").any { it in lower } ->
                "Waalaikumussalam / Hai! Saya IMRAN AI dan sedia berbual terus di sini. Sambungan sistem anda ($connectedLabel) kekal aktif di bahagian atas sekiranya anda mahu membuka atau menghantar mesej ke aplikasi tersebut."

            listOf("youtube", "netflix", "file", "fail", "browser", "pelayar", "muzik", "music", "galeri", "gallery", "aplikasi", "app").any { it in lower } ->
                "Untuk membuka aplikasi atau utiliti pada Tanix TX6, tekan tab Apps atau Utiliti di skrin utama (Pelayar Web, File Manager, Screen Mirroring, Cast, Galeri, Pemain Muzik, Rakaman Skrin, Penjimat Skrin & Pengurusan Storan). Saya kekal di sini jika anda perlukan bantuan lanjut."

            listOf("hdmi", "input", "tv", "siaran", "live").any { it in lower } ->
                "Anda boleh bertukar ke tab Live TV atau Input / HDMI dari bar kategori di skrin utama IMRAN SMART TV untuk melihat pilihan saluran dan sumber input peranti."

            listOf("wifi", "wi-fi", "internet", "offline", "rangkaian").any { it in lower } ->
                "IMRAN SMART TV berfungsi sepenuhnya secara offline mahupun online. Untuk mengurus Wi-Fi atau rangkaian Ethernet pada Tanix TX6, buka Tetapan Android TV atau semak bar status rangkaian di bahagian atas skrin utama."

            listOf("storan", "storage", "memori", "ram", "laju", "lambat", "lag", "panas").any { it in lower } ->
                "Anda boleh semak penggunaan RAM, storan dan status peranti Tanix TX6 di menu Sistem atau Utiliti → Pengurusan Storan. Tutup aplikasi latar belakang yang tidak digunakan untuk memastikan kotak TV kekal lancar."

            listOf("mirror", "cast", "skrin", "telefon", "rakam").any { it in lower } ->
                "Untuk Screen Mirroring, Cast telefon ke TV atau Rakaman Skrin, buka menu Utiliti dari skrin utama dan pastikan telefon serta Tanix TX6 berada pada rangkaian Wi-Fi yang sama."

            listOf("pembantu", "assistant", "suara", "gemini", "tetapan").any { it in lower } ->
                "Status sambungan semasa anda: $connectedLabel. Perbualan di sini sentiasa kekal dalam IMRAN AI dan tidak melompat keluar ke aplikasi luar. Jika anda mahu meneruskan soalan ini dalam $connectedLabel, tekan butang 'Hantar ke Apl' atau 'Buka Pembantu' di atas."

            listOf("boot", "home", "launcher", "hidup", "restart", "auto").any { it in lower } ->
                "IMRAN SMART TV sudah dikonfigurasi sebagai Default Home Launcher dengan pilihan paksa masuk semasa boot (online & offline). Anda boleh mengurus tetapan ini dalam menu Tetapan → Default Home Launcher."

            listOf("masa", "jam", "tarikh", "hari").any { it in lower } -> {
                val now = java.text.SimpleDateFormat("HH:mm, EEEE dd MMMM yyyy", java.util.Locale("ms", "MY"))
                    .format(java.util.Date())
                "Waktu semasa pada peranti Tanix TX6 anda ialah $now."
            }

            else ->
                "Saya menerima soalan anda: \"$query\". Perbualan ini kekal di dalam skrin IMRAN AI (disambung dengan $connectedLabel). Anda boleh terus bertanya tentang aplikasi TV, HDMI, Wi-Fi/offline, storan, Screen Mirroring atau tetapan launcher — atau tekan butang 'Hantar ke Apl' di bawah jika ingin menghantar soalan ini terus ke $connectedLabel."
        }
    }

    fun clearChatHistory() {
        _chatMessages.value = listOf(
            ChatMessage(
                isUser = false,
                text = "Sejarah perbualan telah dikosongkan. Anda boleh terus bersembang di sini tanpa keluar ke aplikasi luar."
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

    fun setVideo4kBoostEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setVideo4kBoostEnabled(enabled)
            _statusBanner.value = if (enabled) {
                "Mod Lancar Video 4K / HD (semua aplikasi) diaktifkan."
            } else {
                "Mod Lancar Video 4K / HD dinyahaktifkan."
            }
        }
    }

    fun setPreferExternalVideoPlayer(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setPreferExternalVideoPlayer(enabled)
            _statusBanner.value = if (enabled) {
                "Video akan dibuka melalui pemilih pemain luar (VLC/MX/Kodi)."
            } else {
                "Video akan dimainkan menggunakan pemain perkakasan 4K/HD dalam aplikasi."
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
