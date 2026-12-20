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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun ControlCenterScreen(
    settings: AppSettings,
    onUpdateTheme: (ImranThemePreset) -> Unit,
    onUpdateAnimation: (AnimationLevel) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleSystemBar: (Boolean) -> Unit,
    onToggleAiVoice: (Boolean) -> Unit,
    onOpenAi: () -> Unit,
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
                Text("IMRAN CONTROL CENTER", color = palette.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Kawalan pantas dalaman aplikasi tanpa mengubah tetapan sistem Android 9.",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
            TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            ControlTile("Bunyi Navigasi", if (settings.navigationSoundsEnabled) "Aktif" else "Senyap", { onToggleSound(!settings.navigationSoundsEnabled) }, Modifier.weight(1f))
            ControlTile(
                "Mod Animasi",
                settings.animationLevel.displayName,
                {
                    val next = when (settings.animationLevel) {
                        AnimationLevel.SMOOTH -> AnimationLevel.MINIMAL
                        AnimationLevel.MINIMAL -> AnimationLevel.NONE
                        AnimationLevel.NONE -> AnimationLevel.SMOOTH
                    }
                    onUpdateAnimation(next)
                },
                Modifier.weight(1f)
            )
            ControlTile("Suara IMRAN AI", if (settings.aiVoiceEnabled) "Dibenarkan" else "Dimatikan", { onToggleAiVoice(!settings.aiVoiceEnabled) }, Modifier.weight(1f))
            ControlTile("Info Sistem", if (settings.showSystemInfoBar) "Dipaparkan" else "Disorok", { onToggleSystemBar(!settings.showSystemInfoBar) }, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Tukar Tema Pantas", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImranThemePreset.entries.forEach { preset ->
                val active = settings.themePreset == preset
                TvFocusCard(onClick = { onUpdateTheme(preset) }, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                    Text(
                        text = if (active) "✓ ${preset.displayName}" else preset.displayName,
                        color = if (active) palette.accent else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        TvFocusCard(onClick = onOpenAi, playSound = settings.navigationSoundsEnabled, cornerRadius = 14.dp) {
            Text("Buka IMRAN AI", color = palette.accent, modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp))
        }
    }
}

@Composable
private fun ControlTile(title: String, state: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalImranPalette.current
    TvFocusCard(onClick = onClick, modifier = modifier.height(132.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(state, color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(title, color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
