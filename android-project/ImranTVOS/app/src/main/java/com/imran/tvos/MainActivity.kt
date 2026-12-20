package com.imran.tvos

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.imran.tvos.data.model.MediaCategory
import com.imran.tvos.data.model.MediaEntry
import com.imran.tvos.data.repository.VideoPlaybackOptimizer
import com.imran.tvos.ui.screens.AppLibraryScreen
import com.imran.tvos.ui.screens.BootScreen
import com.imran.tvos.ui.screens.ControlCenterScreen
import com.imran.tvos.ui.screens.HomeScreen
import com.imran.tvos.ui.screens.ImranAiScreen
import com.imran.tvos.ui.screens.MediaScreen
import com.imran.tvos.ui.screens.PersonalizationScreen
import com.imran.tvos.ui.screens.SettingsScreen
import com.imran.tvos.ui.screens.SystemScreen
import com.imran.tvos.ui.screens.TvCategoryHubScreen
import com.imran.tvos.ui.screens.TvScreensaverOverlay
import com.imran.tvos.ui.screens.TvToolsScreen
import com.imran.tvos.ui.screens.VideoPlayerScreen
import com.imran.tvos.ui.theme.ImranTheme
import com.imran.tvos.ui.theme.LocalImranPalette
import com.imran.tvos.ui.utils.TvNavDirection
import com.imran.tvos.ui.utils.TvSoundEffects
import com.imran.tvos.ui.viewmodel.HomeViewModel
import java.util.Calendar

class MainActivity : ComponentActivity() {

    private val homePressSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveTvMode()
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        setContent {
            val vm: HomeViewModel = viewModel()
            val settings by vm.settings.collectAsState()
            val favorites by vm.favoritePackages.collectAsState()
            val recents by vm.recentPackages.collectAsState()
            val profiles by vm.savedProfiles.collectAsState()
            val apps by vm.installedApps.collectAsState()
            val appsLoading by vm.appsLoading.collectAsState()
            val mediaItems by vm.mediaItems.collectAsState()
            val mediaLoading by vm.mediaLoading.collectAsState()
            val systemMetrics by vm.systemMetrics.collectAsState()
            val messages by vm.chatMessages.collectAsState()
            val aiLoading by vm.aiLoading.collectAsState()
            val aiError by vm.aiError.collectAsState()
            val banner by vm.statusBanner.collectAsState()

            val navController = rememberNavController()
            val currentBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = currentBackStackEntry?.destination?.route
            val homeTrigger by homePressSignal
            var screensaverVisible by remember { mutableStateOf(false) }
            var activeVideoEntry by remember { mutableStateOf<MediaEntry?>(null) }

            // Optimumkan tetingkap HDMI (4K/60Hz perkakasan) berdasarkan tetapan pengguna
            LaunchedEffect(settings.video4kBoostEnabled) {
                VideoPlaybackOptimizer.applyWindowVideoOptimization(
                    this@MainActivity,
                    settings.video4kBoostEnabled
                )
            }

            // Cinematic Startup Animation hanya dimainkan sekali apabila aplikasi dilancarkan
            val startDestination = remember {
                if (settings.showBootAnimation && settings.personalization.startupCinematic) "boot" else "home"
            }

            // Halang butang Back menutup Home Launcher apabila berada di Skrin Utama
            BackHandler(enabled = currentRoute == "home" || currentRoute == "boot") {
                // Kekal pada skrin utama IMRAN SMART TV
            }

            // Apabila butang HOME pada alat kawalan jauh ditekan, terus kembali ke Skrin Utama
            LaunchedEffect(homeTrigger) {
                if (homeTrigger > 0 && currentRoute != "home") {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            // Segerakkan tetapan bunyi navigasi dengan penjana bunyi Smart TV
            LaunchedEffect(settings.navigationSoundsEnabled) {
                TvSoundEffects.enabled = settings.navigationSoundsEnabled
            }

            // Auto Theme Scheduler berdasarkan waktu tempatan peranti
            LaunchedEffect(settings.personalization.autoScheduleEnabled) {
                val p = settings.personalization
                if (p.autoScheduleEnabled) {
                    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    val isDay = if (p.dayStartHour < p.nightStartHour) {
                        hour in p.dayStartHour until p.nightStartHour
                    } else {
                        hour >= p.dayStartHour || hour < p.nightStartHour
                    }
                    val target = if (isDay) p.dayTheme else p.nightTheme
                    if (target != settings.themePreset) {
                        vm.updateTheme(target)
                    }
                }
            }

            ImranTheme(
                preset = settings.themePreset,
                personalization = settings.personalization
            ) {
                val palette = LocalImranPalette.current
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.background)
                ) {
                    // Latar belakang rasmi: gunung biru-ungu & langit bintang pekat
                    Image(
                        painter = painterResource(id = R.drawable.imran_mountain_stars_bg),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x2602040E),
                                        Color.Transparent,
                                        Color(0x3802040E)
                                    )
                                )
                            )
                    )
                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        composable("boot") {
                            BootScreen(
                                onFinished = {
                                    navController.navigate("home") {
                                        popUpTo("boot") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("home") {
                            HomeScreen(
                                apps = apps,
                                settings = settings,
                                onOpenApp = { vm.launchApp(it.packageName, it.label) },
                                onOpenLibrary = { navController.navigate("library") },
                                onOpenAi = {
                                    if (settings.autoLaunchCustomAi && settings.customAiPackageName.isNotBlank()) {
                                        vm.launchApp(
                                            settings.customAiPackageName,
                                            settings.customAiAppLabel.ifBlank { "IMRAN AI" }
                                        )
                                    } else {
                                        navController.navigate("ai")
                                    }
                                },
                                onOpenSettings = { navController.navigate("settings") },
                                onOpenMedia = { navController.navigate("media") },
                                onOpenControl = { navController.navigate("control") },
                                onOpenPersonalization = { navController.navigate("personalization") },
                                onOpenSystem = {
                                    vm.refreshSystemMetrics()
                                    navController.navigate("system")
                                },
                                onOpenCategory = { mode -> navController.navigate("hub/$mode") },
                                onOpenTools = { navController.navigate("tools") }
                            )
                        }
                        composable("tools") {
                            TvToolsScreen(
                                settings = settings,
                                onOpenMedia = { navController.navigate("media") },
                                onOpenScreensaver = { screensaverVisible = true },
                                onClearChatCache = { vm.clearChatHistory() },
                                onShowMessage = { vm.showBanner(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("hub/{mode}") { entry ->
                            val mode = entry.arguments?.getString("mode").orEmpty()
                            TvCategoryHubScreen(
                                mode = mode,
                                apps = apps,
                                settings = settings,
                                onOpenApp = { vm.launchApp(it.packageName, it.label) },
                                onOpenTools = { navController.navigate("tools") },
                                onShowMessage = { vm.showBanner(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("library") {
                            AppLibraryScreen(
                                apps = apps,
                                favoritePackages = favorites,
                                recentPackages = recents,
                                isLoading = appsLoading,
                                settings = settings,
                                onOpenApp = { vm.launchApp(it.packageName, it.label) },
                                onToggleFavorite = vm::toggleFavorite,
                                onRefresh = { vm.refreshInstalledApps() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("media") {
                            MediaScreen(
                                mediaItems = mediaItems,
                                isLoading = mediaLoading,
                                settings = settings,
                                onScanMedia = vm::scanLocalMedia,
                                onOpenMedia = { entry ->
                                    if (entry.category == MediaCategory.VIDEO && !settings.preferExternalVideoPlayer) {
                                        activeVideoEntry = entry
                                    } else if (entry.category == MediaCategory.VIDEO) {
                                        vm.openMediaWithChooser(entry)
                                    } else {
                                        vm.openMedia(entry)
                                    }
                                },
                                onOpenLibrary = { navController.navigate("library") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("control") {
                            ControlCenterScreen(
                                settings = settings,
                                onUpdateTheme = vm::updateTheme,
                                onUpdateAnimation = vm::updateAnimationLevel,
                                onToggleSound = vm::setNavigationSounds,
                                onToggleSystemBar = vm::setShowSystemInfoBar,
                                onToggleAiVoice = vm::setAiVoiceEnabled,
                                onOpenPersonalization = { navController.navigate("personalization") },
                                onOpenAi = { navController.navigate("ai") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("personalization") {
                            PersonalizationScreen(
                                settings = settings,
                                profiles = profiles,
                                onApplyTheme = vm::applyPersonalization,
                                onUpdateAnimation = vm::updateAnimationLevel,
                                onUpdateCardScale = vm::updateCardScale,
                                onSaveProfile = vm::saveThemeProfile,
                                onDeleteProfile = vm::deleteThemeProfile,
                                onResetAll = vm::resetPersonalization,
                                onExportJson = vm::exportThemeJson,
                                onImportJson = vm::importThemeJson,
                                onReplayBoot = { navController.navigate("boot") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("system") {
                            SystemScreen(
                                specs = vm.deviceSpecs,
                                metrics = systemMetrics,
                                installedCount = apps.size,
                                settings = settings,
                                onRefreshMetrics = vm::refreshSystemMetrics,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("ai") {
                            ImranAiScreen(
                                messages = messages,
                                isLoading = aiLoading,
                                errorText = aiError,
                                settings = settings,
                                installedApps = apps,
                                onOpenApp = { vm.launchApp(it.packageName, it.label) },
                                onSetCustomAiApp = vm::setCustomAiApp,
                                onClearCustomAiApp = vm::clearCustomAiApp,
                                onToggleAutoLaunchCustomAi = vm::setAutoLaunchCustomAi,
                                onToggleUseSystemAssistant = vm::setUseSystemDigitalAssistant,
                                onOpenDigitalAssistantSettings = vm::openDigitalAssistantSettings,
                                onLaunchDigitalAssistant = vm::launchDigitalAssistant,
                                onSend = { vm.sendAiMessage(it) },
                                onSendToExternal = { vm.sendMessageToExternalAi(it) },
                                onClear = { vm.clearChatHistory() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                settings = settings,
                                specs = vm.deviceSpecs,
                                installedApps = apps,
                                onUpdateTheme = vm::updateTheme,
                                onUpdateAnimation = vm::updateAnimationLevel,
                                onToggleSound = vm::setNavigationSounds,
                                onToggleSystemBar = vm::setShowSystemInfoBar,
                                onToggleBoot = vm::setShowBootAnimation,
                                onToggleForceBootLaunch = vm::setForceBootLaunch,
                                onToggleVideo4kBoost = vm::setVideo4kBoostEnabled,
                                onTogglePreferExternalPlayer = vm::setPreferExternalVideoPlayer,
                                onToggleAiVoice = vm::setAiVoiceEnabled,
                                onToggleAutoLaunchCustomAi = vm::setAutoLaunchCustomAi,
                                onToggleUseSystemAssistant = vm::setUseSystemDigitalAssistant,
                                onOpenDigitalAssistantSettings = vm::openDigitalAssistantSettings,
                                onSetCustomAiApp = vm::setCustomAiApp,
                                onClearCustomAiApp = vm::clearCustomAiApp,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    activeVideoEntry?.let { video ->
                        VideoPlayerScreen(
                            entry = video,
                            settings = settings,
                            onOpenExternal = {
                                activeVideoEntry = null
                                vm.openMediaWithChooser(it)
                            },
                            onBack = { activeVideoEntry = null }
                        )
                    }

                    if (screensaverVisible) {
                        TvScreensaverOverlay(onDismiss = { screensaverVisible = false })
                    }

                    banner?.let { msg ->
                        Snackbar(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(24.dp),
                            action = {
                                TextButton(onClick = { vm.clearBanner() }) {
                                    Text("Tutup")
                                }
                            }
                        ) {
                            Text(msg)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val isHomeIntent = intent.action == Intent.ACTION_MAIN &&
            intent.hasCategory(Intent.CATEGORY_HOME)
        if (isHomeIntent) {
            homePressSignal.intValue += 1
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT ->
                    TvSoundEffects.playMove(TvNavDirection.LEFT, window.decorView)
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT ->
                    TvSoundEffects.playMove(TvNavDirection.RIGHT, window.decorView)
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_UP ->
                    TvSoundEffects.playMove(TvNavDirection.UP, window.decorView)
                KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_DOWN ->
                    TvSoundEffects.playMove(TvNavDirection.DOWN, window.decorView)
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onStop() {
        super.onStop()
        // Bebaskan memori pelancar apabila aplikasi penstriman/video lain berada di hadapan
        VideoPlaybackOptimizer.yieldLauncherResources()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_UI_HIDDEN) {
            VideoPlaybackOptimizer.yieldLauncherResources()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableImmersiveTvMode()
        }
    }

    @Suppress("DEPRECATION")
    private fun enableImmersiveTvMode() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
    }
}
