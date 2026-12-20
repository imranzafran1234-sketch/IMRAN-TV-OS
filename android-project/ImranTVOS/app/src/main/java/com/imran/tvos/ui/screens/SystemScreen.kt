package com.imran.tvos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.DeviceSpecs
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun SystemScreen(
    specs: DeviceSpecs,
    installedCount: Int,
    settings: AppSettings,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("IMRAN SYSTEM", color = palette.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Ringkasan perkakasan Tanix TX6 dan integriti Android 9 asal (tanpa root).",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
            TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SystemSpecRow("Model Peranti", specs.model)
            SystemSpecRow("Versi Android", specs.androidVersion)
            SystemSpecRow("Pemproses", specs.processor)
            SystemSpecRow("GPU", specs.gpu)
            SystemSpecRow("RAM", specs.ramGb)
            SystemSpecRow("Storan Dalaman", specs.storageGb)
            SystemSpecRow("Resolusi Sasaran", specs.resolution)
            SystemSpecRow("Aplikasi Dikesan", "$installedCount aplikasi")
            SystemSpecRow("Versi IMRAN HOME", specs.appVersion)
            SystemSpecRow("Akses Root / Kuki", "Tidak diperlukan")
        }
    }
}

@Composable
private fun SystemSpecRow(label: String, value: String) {
    val palette = LocalImranPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = palette.textSecondary, fontSize = 15.sp)
        Text(value, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
