package com.imran.tvos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.DeviceSpecs
import com.imran.tvos.data.model.SystemMetrics
import com.imran.tvos.ui.components.SmartTvHeader
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun SystemScreen(
    specs: DeviceSpecs,
    metrics: SystemMetrics,
    installedCount: Int,
    settings: AppSettings,
    onRefreshMetrics: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val usedRamMb = (metrics.totalRamMb - metrics.availRamMb).coerceAtLeast(0L)
    val ramFrac = if (metrics.totalRamMb > 0L) usedRamMb.toFloat() / metrics.totalRamMb.toFloat() else 0f
    val usedStorageGb = (metrics.totalStorageGb - metrics.freeStorageGb).coerceAtLeast(0f)
    val storageFrac = if (metrics.totalStorageGb > 0f) usedStorageGb / metrics.totalStorageGb else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 40.dp, vertical = 22.dp)
    ) {
        SmartTvHeader(
            sectionLabel = "IMRAN SYSTEM MONITOR",
            subtitle = "Data perkakasan sebenar daripada Android 9 (tanpa root & tanpa angka palsu).",
            animationLevel = settings.animationLevel,
            playSound = settings.navigationSoundsEnabled,
            onBack = onBack,
            rightAction = {
                TvFocusCard(
                    onClick = onRefreshMetrics,
                    animationLevel = settings.animationLevel,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = "Kemas Kini",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Kad Graf RAM & Storan
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
            MetricBarCard(
                title = "Penggunaan RAM",
                valueLabel = if (metrics.totalRamMb > 0) "$usedRamMb MB / ${metrics.totalRamMb} MB" else "Tidak tersedia",
                subLabel = "Baki tersedia: ${metrics.availRamMb} MB",
                progress = ramFrac,
                accent = palette.accent,
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            MetricBarCard(
                title = "Storan Dalaman",
                valueLabel = if (metrics.totalStorageGb > 0f) {
                    String.format("%.2f GB / %.2f GB", usedStorageGb, metrics.totalStorageGb)
                } else {
                    "Tidak tersedia"
                },
                subLabel = String.format("Baki kosong: %.2f GB", metrics.freeStorageGb),
                progress = storageFrac,
                accent = palette.accentViolet,
                settings = settings,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Kad Info Peranti
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SystemSpecRow("Model Peranti", metrics.model)
            SystemSpecRow("Versi Android", metrics.androidVersion)
            SystemSpecRow("CPU / Perkakasan", "${metrics.cpuHardware} (${metrics.cpuCores} teras)")
            SystemSpecRow("Seni Bina ABI Disokong", metrics.supportedAbis)
            SystemSpecRow("Resolusi Skrin Sebenar", metrics.screenResolution)
            SystemSpecRow("Status Rangkaian", metrics.networkStatusText)
            SystemSpecRow("Status Bateri", metrics.batteryLevelText)
            SystemSpecRow("Suhu Peranti", metrics.temperatureText)
            SystemSpecRow("Aplikasi Dikesan", "$installedCount aplikasi")
            SystemSpecRow("Versi IMRAN SMART TV", specs.appVersion)
            SystemSpecRow("Akses Root / WebView", "Tidak diperlukan")
        }
    }
}

@Composable
private fun MetricBarCard(
    title: String,
    valueLabel: String,
    subLabel: String,
    progress: Float,
    accent: androidx.compose.ui.graphics.Color,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = {},
        animationLevel = settings.animationLevel,
        playSound = settings.navigationSoundsEnabled,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(valueLabel, color = palette.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = accent,
                trackColor = palette.borderSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )
            Text(subLabel, color = palette.textSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SystemSpecRow(label: String, value: String) {
    val palette = LocalImranPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = palette.textSecondary, fontSize = 14.sp)
        Text(value, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
