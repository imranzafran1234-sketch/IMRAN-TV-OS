package com.imran.tvos.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.data.model.AppCategoryFilter
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.ui.components.AppLogoIcon
import com.imran.tvos.ui.components.SmartTvHeader
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun AppLibraryScreen(
    apps: List<TvApp>,
    favoritePackages: Set<String>,
    recentPackages: List<String>,
    isLoading: Boolean,
    settings: AppSettings,
    onOpenApp: (TvApp) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(AppCategoryFilter.ALL) }

    val recentApps = remember(apps, recentPackages) {
        val byPkg = apps.associateBy { it.packageName }
        recentPackages.mapNotNull { byPkg[it] }.take(8)
    }

    val filtered = remember(apps, query, activeFilter, favoritePackages, recentPackages) {
        apps.filter { app ->
            val matchesFilter = when (activeFilter) {
                AppCategoryFilter.ALL -> true
                AppCategoryFilter.FAVORITES -> favoritePackages.contains(app.packageName)
                AppCategoryFilter.RECENT -> recentPackages.contains(app.packageName)
                AppCategoryFilter.LEANBACK -> app.isLeanback
                AppCategoryFilter.OTHER -> !app.isLeanback
            }
            val matchesQuery = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 22.dp)
    ) {
        SmartTvHeader(
            sectionLabel = "IMRAN APP LIBRARY 2.0",
            subtitle = "${filtered.size} daripada ${apps.size} aplikasi sebenar terpasang · ${favoritePackages.size} kegemaran",
            animationLevel = settings.animationLevel,
            playSound = settings.navigationSoundsEnabled,
            onBack = onBack,
            rightAction = {
                TvFocusCard(
                    onClick = onRefresh,
                    animationLevel = settings.animationLevel,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = "Muat Semula",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Carian + Penapis Kategori
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari nama aplikasi atau pakej...", color = palette.textSecondary) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppCategoryFilter.entries.forEach { cat ->
                    val selected = activeFilter == cat
                    TvFocusCard(
                        onClick = { activeFilter = cat },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = if (selected) "✓ ${cat.displayName}" else cat.displayName,
                            color = if (selected) palette.accent else palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Barisan Aplikasi Baru Digunakan
        if (recentApps.isNotEmpty() && query.isBlank() && activeFilter == AppCategoryFilter.ALL) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Baru Digunakan",
                color = palette.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                items(recentApps, key = { "recent-${it.packageName}" }) { app ->
                    TvFocusCard(
                        onClick = { onOpenApp(app) },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .width(200.dp)
                            .height(68.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppLogoIcon(drawable = app.icon, label = app.label, size = 38.dp, cornerRadius = 10.dp)
                            Text(
                                text = app.label,
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = palette.accent)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Mengimbas aplikasi terpasang...", color = palette.textSecondary)
            }
        } else if (filtered.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Tiada aplikasi sepadan dengan pilihan ini.",
                    color = palette.textSecondary,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 236.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    val isFav = favoritePackages.contains(app.packageName)
                    TvFocusCard(
                        onClick = { onOpenApp(app) },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        modifier = Modifier.height(114.dp)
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
                                size = 50.dp,
                                cornerRadius = 13.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (app.isLeanback) "Leanback TV" else "Standard",
                                    color = palette.accent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = app.label,
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.packageName,
                                    color = palette.textSecondary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TvFocusCard(
                                onClick = { onToggleFavorite(app.packageName) },
                                animationLevel = settings.animationLevel,
                                playSound = settings.navigationSoundsEnabled,
                                cornerRadius = 10.dp
                            ) {
                                Text(
                                    text = if (isFav) "★" else "☆",
                                    color = if (isFav) palette.accent else palette.textSecondary,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
