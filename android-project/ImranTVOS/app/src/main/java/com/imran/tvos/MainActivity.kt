package com.imran.tvos

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.imran.tvos.ui.screens.AppLibraryScreen
import com.imran.tvos.ui.screens.BootScreen
import com.imran.tvos.ui.screens.ControlCenterScreen
import com.imran.tvos.ui.screens.HomeScreen
import com.imran.tvos.ui.screens.ImranAiScreen
import com.imran.tvos.ui.screens.MediaScreen
import com.imran.tvos.ui.screens.SettingsScreen
import com.imran.tvos.ui.screens.SystemScreen
import com.imran.tvos.ui.theme.ImranTheme
import com.imran.tvos.ui.theme.LocalImranPalette
import com.imran.tvos.ui.viewmodel.HomeViewModel

class MainActivity : ComponentActivity() {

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
            val apps by vm.installedApps.collectAsState()
            val appsLoading by vm.appsLoading.collectAsState()
            val messages by vm.chatMessages.collectAsState()
            val aiLoading by vm.aiLoading.collectAsState()
            val aiError by vm.aiError.collectAsState()
            val banner by vm.statusBanner.collectAsState()

            val navController = rememberNavController()
            val startDestination = remember {
                if (settings.showBootAnimation) "boot" else "home"
            }

            ImranTheme(preset = settings.themePreset) {
                val palette = LocalImranPalette.current
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(palette.background)
                ) {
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
                                onOpenAi = { navController.navigate("ai") },
                                onOpenSettings = { navController.navigate("settings") },
                                onOpenMedia = { navController.navigate("media") },
                                onOpenControl = { navController.navigate("control") },
                                onOpenSystem = { navController.navigate("system") }
                            )
                        }
                        composable("library") {
                            AppLibraryScreen(
                                apps = apps,
                                isLoading = appsLoading,
                                settings = settings,
                                onOpenApp = { vm.launchApp(it.packageName, it.label) },
                                onRefresh = { vm.refreshInstalledApps() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("media") {
                            MediaScreen(
                                settings = settings,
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
                                onOpenAi = { navController.navigate("ai") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("system") {
                            SystemScreen(
                                specs = vm.deviceSpecs,
                                installedCount = apps.size,
                                settings = settings,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("ai") {
                            ImranAiScreen(
                                messages = messages,
                                isLoading = aiLoading,
                                errorText = aiError,
                                settings = settings,
                                onSend = { vm.sendAiMessage(it) },
                                onClear = { vm.clearChatHistory() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                settings = settings,
                                specs = vm.deviceSpecs,
                                onUpdateTheme = vm::updateTheme,
                                onUpdateAnimation = vm::updateAnimationLevel,
                                onToggleSound = vm::setNavigationSounds,
                                onToggleSystemBar = vm::setShowSystemInfoBar,
                                onToggleBoot = vm::setShowBootAnimation,
                                onToggleAiVoice = vm::setAiVoiceEnabled,
                                onBack = { navController.popBackStack() }
                            )
                        }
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
