package com.imran.tvos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.DeviceSpecs
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.data.repository.BootExperienceInspector
import com.imran.tvos.data.repository.DigitalAssistantHelper
import com.imran.tvos.data.repository.VideoPlaybackOptimizer
import com.imran.tvos.ui.components.AppLogoIcon
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun SettingsScreen(
    settings: AppSettings,
    specs: DeviceSpecs,
    installedApps: List<TvApp>,
    onUpdateTheme: (ImranThemePreset) -> Unit,
    onUpdateAnimation: (AnimationLevel) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleSystemBar: (Boolean) -> Unit,
    onToggleBoot: (Boolean) -> Unit,
    onToggleForceBootLaunch: (Boolean) -> Unit,
    onToggleVideo4kBoost: (Boolean) -> Unit,
    onTogglePreferExternalPlayer: (Boolean) -> Unit,
    onToggleAiVoice: (Boolean) -> Unit,
    onToggleAutoLaunchCustomAi: (Boolean) -> Unit,
    onToggleUseSystemAssistant: (Boolean) -> Unit,
    onOpenDigitalAssistantSettings: () -> Unit,
    onSetCustomAiApp: (String, String) -> Unit,
    onClearCustomAiApp: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var bootStatus by remember(context) { mutableStateOf(BootExperienceInspector.inspect(context)) }
    var assistantStatus by remember(context) { mutableStateOf(DigitalAssistantHelper.inspect(context)) }
    var codecStatus by remember(context) { mutableStateOf(VideoPlaybackOptimizer.inspect(context)) }
    var showAiAppPicker by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                bootStatus = BootExperienceInspector.inspect(context)
                assistantStatus = DigitalAssistantHelper.inspect(context)
                codecStatus = VideoPlaybackOptimizer.inspect(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 40.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("IMRAN SETTINGS", color = palette.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Hanya mengubah tetapan dalaman IMRAN SMART TV · Tidak mem-flash atau mengubah firmware Tanix TX6.",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
            TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Pilihan Tema", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImranThemePreset.entries.forEach { preset ->
                val active = settings.themePreset == preset
                TvFocusCard(
                    onClick = { onUpdateTheme(preset) },
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = if (active) "✓ ${preset.displayName}" else preset.displayName,
                        color = if (active) palette.accent else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text("Tahap Animasi", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimationLevel.entries.forEach { level ->
                val active = settings.animationLevel == level
                TvFocusCard(
                    onClick = { onUpdateAnimation(level) },
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = if (active) "✓ ${level.displayName}" else level.displayName,
                        color = if (active) palette.accent else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text("Paparan, Bunyi & IMRAN AI", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ToggleOption("Bunyi Navigasi", settings.navigationSoundsEnabled) { onToggleSound(!settings.navigationSoundsEnabled) }
            ToggleOption("Bar Info Sistem", settings.showSystemInfoBar) { onToggleSystemBar(!settings.showSystemInfoBar) }
            ToggleOption("Animasi IMRAN BOOT", settings.showBootAnimation) { onToggleBoot(!settings.showBootAnimation) }
            ToggleOption("Input Suara AI", settings.aiVoiceEnabled) { onToggleAiVoice(!settings.aiVoiceEnabled) }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text("Aplikasi AI Saya & Pembantu Digital Android TV", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        val hasCustomAi = settings.customAiPackageName.isNotBlank()
        Text(
            text = "Pembantu Digital Android TV: ${assistantStatus.label}" +
                if (assistantStatus.hasAssistant) " (${assistantStatus.packageName})" else "",
            color = palette.textSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (hasCustomAi) {
                "Aplikasi AI dipilih: ${settings.customAiAppLabel.ifBlank { settings.customAiPackageName }} (${settings.customAiPackageName})"
            } else {
                "Tiada aplikasi AI khusus dipilih. Pilih dalam menu IMRAN AI atau guna Apl Pembantu Digital sistem."
            },
            color = palette.textSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TvFocusCard(
                onClick = { showAiAppPicker = true },
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text(
                    text = if (hasCustomAi) "Tukar Aplikasi AI" else "Pilih Aplikasi AI",
                    color = palette.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
            ToggleOption(
                label = "Guna Pembantu Digital Android TV",
                enabled = settings.useSystemDigitalAssistant
            ) { onToggleUseSystemAssistant(!settings.useSystemDigitalAssistant) }
            TvFocusCard(
                onClick = onOpenDigitalAssistantSettings,
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text(
                    text = "Buka Tetapan Pembantu Digital",
                    color = palette.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
            if (hasCustomAi) {
                ToggleOption(
                    label = "Auto-Buka Aplikasi AI Saya",
                    enabled = settings.autoLaunchCustomAi
                ) { onToggleAutoLaunchCustomAi(!settings.autoLaunchCustomAi) }
                TvFocusCard(
                    onClick = onClearCustomAiApp,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = "Buang Pilihan",
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text("Full Boot Experience (Selamat Tanpa Bootloop)", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = bootStatus.safeStrategySummary,
            color = palette.textSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TvFocusCard(
                onClick = { BootExperienceInspector.openHomeLauncherSettings(context) },
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text(
                    text = if (bootStatus.isDefaultHomeLauncher) "Home Launcher Utama: IMRAN SMART TV (Urus)" else "Tetapkan IMRAN SMART TV sebagai Home Launcher",
                    color = palette.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
            ToggleOption(
                label = "Paksa Masuk Boot (Offline/Online)",
                enabled = settings.forceBootLaunch
            ) { onToggleForceBootLaunch(!settings.forceBootLaunch) }
            TvFocusCard(
                onClick = { BootExperienceInspector.openHomeChooser(context) },
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text(
                    text = "Uji Butang HOME / Pemilih",
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text("Video 4K / HD Lancar (Semua Aplikasi)", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = codecStatus.summary,
            color = palette.textSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ToggleOption(
                label = "Mod Lancar 4K / HD (Semua Apl)",
                enabled = settings.video4kBoostEnabled
            ) { onToggleVideo4kBoost(!settings.video4kBoostEnabled) }
            ToggleOption(
                label = "Buka Guna Pemain Luar (VLC/MX)",
                enabled = settings.preferExternalVideoPlayer
            ) { onTogglePreferExternalPlayer(!settings.preferExternalVideoPlayer) }
            TvFocusCard(
                onClick = { VideoPlaybackOptimizer.openDisplaySettings(context) },
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text(
                    text = "Tetapan Paparan HDMI / 4K",
                    color = palette.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        Text("Maklumat Peranti & Versi", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            InfoRow("Model Sasaran", specs.model)
            InfoRow("Versi Android", specs.androidVersion)
            InfoRow("Pemproses", specs.processor)
            InfoRow("GPU", specs.gpu)
            InfoRow("RAM / Storan", "${specs.ramGb} / ${specs.storageGb}")
            InfoRow("Resolusi Sasaran", specs.resolution)
            InfoRow("Versi Aplikasi", specs.appVersion)
            InfoRow(
                "Penyedia IMRAN AI",
                when {
                    settings.useSystemDigitalAssistant -> "Pembantu Digital: ${assistantStatus.label}"
                    hasCustomAi -> "Aplikasi Sendiri: ${settings.customAiAppLabel.ifBlank { settings.customAiPackageName }}"
                    else -> settings.aiProviderName
                }
            )
        }
    }

    if (showAiAppPicker) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD902050D))
                .padding(horizontal = 48.dp, vertical = 34.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.surface, RoundedCornerShape(20.dp))
                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(20.dp))
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pilih Aplikasi untuk AI",
                            color = palette.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pilih mana-mana aplikasi terpasang pada Tanix TX6 sebagai aplikasi AI anda.",
                            color = palette.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                    TvFocusCard(
                        onClick = { showAiAppPicker = false },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = "Tutup",
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (installedApps.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Tiada aplikasi terpasang ditemui pada peranti ini.",
                            color = palette.textSecondary,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(installedApps, key = { it.packageName }) { app ->
                            val isSelected = app.packageName == settings.customAiPackageName
                            TvFocusCard(
                                onClick = {
                                    onSetCustomAiApp(app.packageName, app.label)
                                    showAiAppPicker = false
                                },
                                playSound = settings.navigationSoundsEnabled,
                                cornerRadius = 14.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AppLogoIcon(
                                        drawable = app.icon,
                                        label = app.label,
                                        size = 44.dp,
                                        cornerRadius = 10.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isSelected) "✓ ${app.label}" else app.label,
                                            color = if (isSelected) palette.accent else palette.textPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            color = palette.textSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ToggleOption(label: String, enabled: Boolean, onToggle: () -> Unit) {
    val palette = LocalImranPalette.current
    TvFocusCard(onClick = onToggle, cornerRadius = 12.dp) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(label, color = palette.textPrimary, fontSize = 14.sp)
            Text(
                text = if (enabled) "Aktif" else "Dinyahaktif",
                color = if (enabled) palette.accent else palette.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = LocalImranPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = palette.textSecondary, fontSize = 14.sp)
        Text(value, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
