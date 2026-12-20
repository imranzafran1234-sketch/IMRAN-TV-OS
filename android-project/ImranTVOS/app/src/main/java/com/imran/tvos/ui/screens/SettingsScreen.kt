package com.imran.tvos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.DeviceSpecs
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.data.repository.BootExperienceInspector
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun SettingsScreen(
    settings: AppSettings,
    specs: DeviceSpecs,
    onUpdateTheme: (ImranThemePreset) -> Unit,
    onUpdateAnimation: (AnimationLevel) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleSystemBar: (Boolean) -> Unit,
    onToggleBoot: (Boolean) -> Unit,
    onToggleAiVoice: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current
    val bootStatus = BootExperienceInspector.inspect(context)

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
        Text("Full Boot Experience (Selamat Tanpa Bootloop)", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = bootStatus.safeStrategySummary,
            color = palette.textSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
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
            InfoRow("Penyedia IMRAN AI", settings.aiProviderName)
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
