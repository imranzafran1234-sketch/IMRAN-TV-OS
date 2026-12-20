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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.ui.components.AppLogoIcon
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun AppLibraryScreen(
    apps: List<TvApp>,
    isLoading: Boolean,
    settings: AppSettings,
    onOpenApp: (TvApp) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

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
                Text(
                    text = "IMRAN APP LIBRARY",
                    color = palette.textPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filtered.size} daripada ${apps.size} aplikasi terpasang pada peranti",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvFocusCard(onClick = onRefresh, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                    Text("Muat Semula", color = palette.textPrimary, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                }
                TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                    Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari nama aplikasi atau pakej...", color = palette.textSecondary) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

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
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 220.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    TvFocusCard(
                        onClick = { onOpenApp(app) },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        modifier = Modifier.height(112.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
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
