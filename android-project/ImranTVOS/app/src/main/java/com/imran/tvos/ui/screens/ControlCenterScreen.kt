package com.imran.tvos.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.ImranThemePreset
import com.imran.tvos.ui.components.SmartTvHeader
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
    onOpenPersonalization: () -> Unit,
    onOpenAi: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val maxVolume = remember { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15 }
    var currentVolume by remember {
        mutableIntStateOf(audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0)
    }
    val networkLabel = remember { readNetworkLabel(context) }

    fun adjustVolume(delta: Int) {
        val am = audioManager ?: return
        val next = (currentVolume + delta).coerceIn(0, maxVolume)
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
            currentVolume = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        }
    }

    fun openAndroidSettings(action: String) {
        runCatching {
            val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 40.dp, vertical = 22.dp)
    ) {
        SmartTvHeader(
            sectionLabel = "IMRAN CONTROL CENTER",
            subtitle = "Status rangkaian, kawalan audio sebenar, tema pantas & pintasan tetapan Android 9.",
            animationLevel = settings.animationLevel,
            playSound = settings.navigationSoundsEnabled,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Kad Kawalan Pantas
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            ControlTile(
                title = "Status Rangkaian",
                state = networkLabel,
                onClick = { openAndroidSettings(Settings.ACTION_WIFI_SETTINGS) },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ControlTile(
                title = "Bunyi Navigasi",
                state = if (settings.navigationSoundsEnabled) "Aktif" else "Senyap",
                onClick = { onToggleSound(!settings.navigationSoundsEnabled) },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ControlTile(
                title = "Mod Animasi",
                state = settings.animationLevel.displayName,
                onClick = {
                    val next = when (settings.animationLevel) {
                        AnimationLevel.SMOOTH -> AnimationLevel.MINIMAL
                        AnimationLevel.MINIMAL -> AnimationLevel.NONE
                        AnimationLevel.NONE -> AnimationLevel.SMOOTH
                    }
                    onUpdateAnimation(next)
                },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ControlTile(
                title = "Suara IMRAN AI",
                state = if (settings.aiVoiceEnabled) "Aktif" else "Senyap",
                onClick = { onToggleAiVoice(!settings.aiVoiceEnabled) },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Kawalan Audio Sebenar (AudioManager STREAM_MUSIC)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.4f)) {
                Text("Kawalan Kelantangan Media (AudioManager)", color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                val frac = if (maxVolume > 0) currentVolume.toFloat() / maxVolume.toFloat() else 0f
                LinearProgressIndicator(
                    progress = { frac },
                    color = palette.accent,
                    trackColor = palette.borderSubtle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tahap semasa: $currentVolume / $maxVolume · Peranti: ${Build.MODEL}",
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
            }
            TvFocusCard(
                onClick = { adjustVolume(-1) },
                animationLevel = settings.animationLevel,
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text("− Vol", color = palette.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
            }
            TvFocusCard(
                onClick = { adjustVolume(1) },
                animationLevel = settings.animationLevel,
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text("+ Vol", color = palette.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
            }
            TvFocusCard(
                onClick = { onToggleSystemBar(!settings.showSystemInfoBar) },
                animationLevel = settings.animationLevel,
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 12.dp
            ) {
                Text(
                    text = if (settings.showSystemInfoBar) "Bar Info: ON" else "Bar Info: OFF",
                    color = palette.textPrimary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Pintasan Tetapan Android Rasmi", color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ShortcutChip("Tetapan Wi-Fi", { openAndroidSettings(Settings.ACTION_WIFI_SETTINGS) }, settings, Modifier.weight(1f))
            ShortcutChip("Paparan", { openAndroidSettings(Settings.ACTION_DISPLAY_SETTINGS) }, settings, Modifier.weight(1f))
            ShortcutChip("Bunyi Sistem", { openAndroidSettings(Settings.ACTION_SOUND_SETTINGS) }, settings, Modifier.weight(1f))
            ShortcutChip("Semua Tetapan", { openAndroidSettings(Settings.ACTION_SETTINGS) }, settings, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Tukar Tema Pantas", color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ImranThemePreset.entries.forEach { preset ->
                val active = settings.themePreset == preset
                TvFocusCard(
                    onClick = { onUpdateTheme(preset) },
                    animationLevel = settings.animationLevel,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = if (active) "✓ ${preset.displayName}" else preset.displayName,
                        color = if (active) palette.accent else palette.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            TvFocusCard(
                onClick = onOpenPersonalization,
                animationLevel = settings.animationLevel,
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 14.dp
            ) {
                Text("Buka IMRAN PERSONALIZATION", color = palette.accent, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp))
            }
            TvFocusCard(
                onClick = onOpenAi,
                animationLevel = settings.animationLevel,
                playSound = settings.navigationSoundsEnabled,
                cornerRadius = 14.dp
            ) {
                Text("Buka IMRAN AI", color = palette.textPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Nota: Tanpa akses root, suis perkakasan sistem seperti Wi-Fi & Bluetooth dibuka melalui halaman Tetapan Android rasmi.",
            color = palette.textSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ControlTile(
    title: String,
    state: String,
    onClick: () -> Unit,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = onClick,
        animationLevel = settings.animationLevel,
        playSound = settings.navigationSoundsEnabled,
        modifier = modifier.height(112.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(state, color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(title, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ShortcutChip(
    label: String,
    onClick: () -> Unit,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = onClick,
        animationLevel = settings.animationLevel,
        playSound = settings.navigationSoundsEnabled,
        cornerRadius = 12.dp,
        modifier = modifier
    ) {
        Text(
            text = label,
            color = palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

private fun readNetworkLabel(context: Context): String = runCatching {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val net = cm.activeNetwork ?: return@runCatching "Terputus"
    val caps = cm.getNetworkCapabilities(net) ?: return@runCatching "Terputus"
    when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet Aktif"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Aktif"
        else -> "Dalam Talian"
    }
}.getOrDefault("Tidak diketahui")
