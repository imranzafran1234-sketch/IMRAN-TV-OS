package com.imran.tvos.ui.screens

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AnimationLevel
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.ui.components.AppLogoIcon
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
    onOpenPersonalization: () -> Unit,
    onOpenSystem: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenTools: () -> Unit
) {
    val palette = LocalImranPalette.current
    val recommendedApps = apps.filter { it.isLeanback }.ifEmpty { apps }.take(8)
    val frequentApps = apps.take(8)

    val repeatMultiplier = 100
    val totalRecItems = recommendedApps.size * repeatMultiplier
    val initialRecIndex = if (recommendedApps.isNotEmpty()) totalRecItems / 2 else 0
    val recListState = rememberLazyListState(initialFirstVisibleItemIndex = initialRecIndex)

    // Animasi perlahan bergerak ke kanan untuk barisan Aplikasi Disyorkan di bahagian atas
    LaunchedEffect(recommendedApps.size, settings.animationLevel) {
        if (recommendedApps.isEmpty()) return@LaunchedEffect
        recListState.scrollToItem(initialRecIndex)
        if (settings.animationLevel == AnimationLevel.NONE) return@LaunchedEffect
        val speedPxPerSec = if (settings.animationLevel == AnimationLevel.MINIMAL) 18f else 32f
        var lastFrameTime = 0L
        while (true) {
            val now = withFrameNanos { it }
            if (lastFrameTime != 0L && !recListState.isScrollInProgress) {
                val deltaSec = ((now - lastFrameTime) / 1_000_000_000f).coerceAtMost(0.05f)
                // Nilai negatif mengalihkan item ke kanan pada paparan skrin
                recListState.scrollBy(-speedPxPerSec * deltaSec)
            }
            lastFrameTime = now
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopStatusBar(showSystemInfo = settings.showSystemInfoBar)

        // Bar Kategori Smart TV: Home · Apps · Live TV · Movies · Series · Games · Music · Utiliti · Input / HDMI · Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 40.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                "Home" to { },
                "Apps" to onOpenLibrary,
                "Live TV" to { onOpenCategory("live") },
                "Movies" to { onOpenCategory("movies") },
                "Series" to { onOpenCategory("series") },
                "Games" to { onOpenCategory("games") },
                "Music" to { onOpenCategory("music") },
                "Utiliti" to onOpenTools,
                "Input / HDMI" to { onOpenCategory("input") },
                "Settings" to onOpenSettings
            ).forEachIndexed { idx, (label, action) ->
                TvFocusCard(
                    onClick = action,
                    animationLevel = settings.animationLevel,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 10.dp
                ) {
                    Text(
                        text = label,
                        color = if (idx == 0) palette.accent else palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 40.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // BAHAGIAN ATAS: Aplikasi Disyorkan Besar (Animasi Perlahan Ke Kanan)
            if (recommendedApps.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Aplikasi Disyorkan",
                            color = palette.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bergerak perlahan ke kanan",
                            color = palette.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        state = recListState,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(end = 24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(count = totalRecItems) { idx ->
                            val app = recommendedApps[idx % recommendedApps.size]
                            TvFocusCard(
                                onClick = { onOpenApp(app) },
                                animationLevel = settings.animationLevel,
                                playSound = settings.navigationSoundsEnabled,
                                cornerRadius = 20.dp,
                                modifier = Modifier
                                    .width(310.dp)
                                    .height(134.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    AppLogoIcon(
                                        drawable = app.icon,
                                        label = app.label,
                                        size = 64.dp,
                                        cornerRadius = 16.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = if (app.isLeanback) "Disyorkan · TV" else "Disyorkan",
                                            color = palette.accent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = app.label,
                                            color = palette.textPrimary,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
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

            // BAHAGIAN TENGAH: IMRAN AI Hero + IMRAN MEDIA + Widget Sistem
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
                        .height(158.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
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
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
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
                        .height(158.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("IMRAN MEDIA", color = palette.accentViolet, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Column {
                            Text("Pusat Media", color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
                        .height(158.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("IMRAN SYSTEM", color = palette.accentBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Column {
                            Text("Tanix TX6", color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("4 GB · 55.26 GB · API 28", color = palette.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Aplikasi Kegemaran dengan logo aplikasi sebenar
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Aplikasi Kegemaran",
                    color = palette.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))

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
                                    .width(214.dp)
                                    .height(92.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AppLogoIcon(
                                        drawable = app.icon,
                                        label = app.label,
                                        size = 46.dp,
                                        cornerRadius = 12.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Text(
                                            text = if (app.isLeanback) "Android TV" else "Aplikasi",
                                            color = palette.accent,
                                            fontSize = 10.sp
                                        )
                                        Text(
                                            text = app.label,
                                            color = palette.textPrimary,
                                            fontSize = 15.sp,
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
            }

            // BAHAGIAN BAWAH: Pintasan Pusat Aplikasi, Control Center & Tetapan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DockActionCard("Pusat Aplikasi", "${apps.size} dikesan", onOpenLibrary, settings, Modifier.weight(1f))
                DockActionCard("Control Center", "Tema & bunyi pantas", onOpenControl, settings, Modifier.weight(1f))
                DockActionCard("Personalization", "18 Studio & Tema", onOpenPersonalization, settings, Modifier.weight(1f))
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
        modifier = modifier.height(74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = palette.textSecondary, fontSize = 12.sp)
        }
    }
}
