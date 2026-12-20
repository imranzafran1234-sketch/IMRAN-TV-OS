package com.imran.tvos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.ui.components.TopStatusBar
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun HomeScreen(
    apps: List<TvApp>,
    settings: AppSettings,
    onOpenApp: (TvApp) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenControl: () -> Unit,
    onOpenSystem: () -> Unit
) {
    val palette = LocalImranPalette.current
    val frequentApps = apps.take(6)

    Column(modifier = Modifier.fillMaxSize()) {
        TopStatusBar(showSystemInfo = settings.showSystemInfoBar)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 40.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // BAHAGIAN TENGAH: IMRAN AI Hero + IMRAN MEDIA + Widget Sistem
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    TvFocusCard(
                        onClick = onOpenAi,
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        modifier = Modifier
                            .weight(1.7f)
                            .height(172.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "IMRAN AI · Adaptive Assistant",
                                color = palette.accent,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Column {
                                Text(
                                    text = "Tanya pembantu pintar TV anda",
                                    color = palette.textPrimary,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Input teks & suara · Penyedia AI boleh ditukar",
                                    color = palette.textSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    TvFocusCard(
                        onClick = onOpenMedia,
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        modifier = Modifier
                            .weight(1f)
                            .height(172.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("IMRAN MEDIA", color = palette.accentViolet, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Column {
                                Text("Pusat Media", color = palette.textPrimary, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                Text("Video, muzik & USB", color = palette.textSecondary, fontSize = 13.sp)
                            }
                        }
                    }

                    TvFocusCard(
                        onClick = onOpenSystem,
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        modifier = Modifier
                            .weight(0.95f)
                            .height(172.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("IMRAN SYSTEM", color = palette.accentBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Column {
                                Text("Tanix TX6", color = palette.textPrimary, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                Text("4 GB · 55.26 GB · API 28", color = palette.textSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Aplikasi Kegemaran",
                    color = palette.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (frequentApps.isEmpty()) {
                    Text(
                        text = "Tekan Pusat Aplikasi untuk menyemak aplikasi yang dipasang.",
                        color = palette.textSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(end = 24.dp)
                    ) {
                        items(frequentApps, key = { it.packageName }) { app ->
                            TvFocusCard(
                                onClick = { onOpenApp(app) },
                                animationLevel = settings.animationLevel,
                                playSound = settings.navigationSoundsEnabled,
                                modifier = Modifier
                                    .width(196.dp)
                                    .height(98.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = if (app.isLeanback) "Android TV" else "Aplikasi",
                                        color = palette.accent,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = app.label,
                                        color = palette.textPrimary,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // BAHAGIAN BAWAH: Pintasan Pusat Aplikasi, Control Center & Tetapan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 26.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DockActionCard("Pusat Aplikasi", "${apps.size} dikesan", onOpenLibrary, settings, Modifier.weight(1f))
                DockActionCard("Control Center", "Tema & bunyi pantas", onOpenControl, settings, Modifier.weight(1f))
                DockActionCard("Imran Settings", "Konfigurasi lengkap", onOpenSettings, settings, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DockActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = onClick,
        animationLevel = settings.animationLevel,
        playSound = settings.navigationSoundsEnabled,
        cornerRadius = 16.dp,
        modifier = modifier.height(78.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = palette.textSecondary, fontSize = 12.sp)
        }
    }
}
