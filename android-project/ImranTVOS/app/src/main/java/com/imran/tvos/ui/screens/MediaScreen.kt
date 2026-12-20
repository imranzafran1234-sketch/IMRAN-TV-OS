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
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun MediaScreen(
    settings: AppSettings,
    onOpenLibrary: () -> Unit,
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
                Text("IMRAN MEDIA", color = palette.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Pusat video 1080p, muzik ruang tamu dan galeri tempatan untuk storan 55.26 GB Tanix TX6.",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvFocusCard(onClick = onOpenLibrary, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                    Text("Pilih Pemain", color = palette.textPrimary, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                }
                TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                    Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.fillMaxWidth()) {
            MediaTile("Video Tempatan", "Folder /Movies & pemacu USB · 1080p MP4/MKV", palette.accent, onOpenLibrary, settings, Modifier.weight(1f))
            MediaTile("Muzik & Audio", "Folder /Music · Stereo ruang tamu FLAC/MP3", palette.accentViolet, onOpenLibrary, settings, Modifier.weight(1f))
            MediaTile("Galeri Gambar", "Folder /Pictures · Wallpaper 16:9 OLED", palette.accentBlue, onOpenLibrary, settings, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MediaTile(
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = onClick,
        animationLevel = settings.animationLevel,
        playSound = settings.navigationSoundsEnabled,
        modifier = modifier.height(170.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("MEDIA", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Column {
                Text(title, color = palette.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(subtitle, color = palette.textSecondary, fontSize = 13.sp)
            }
        }
    }
}
