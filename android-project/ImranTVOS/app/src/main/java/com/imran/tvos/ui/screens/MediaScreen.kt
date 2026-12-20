package com.imran.tvos.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.MediaCategory
import com.imran.tvos.data.model.MediaEntry
import com.imran.tvos.data.repository.VideoPlaybackOptimizer
import com.imran.tvos.ui.components.SmartTvHeader
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette

@Composable
fun MediaScreen(
    mediaItems: List<MediaEntry>,
    isLoading: Boolean,
    settings: AppSettings,
    onScanMedia: () -> Unit,
    onOpenMedia: (MediaEntry) -> Unit,
    onOpenLibrary: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current

    val requiredPermissions = remember {
        if (Build.VERSION.SDK_INT >= 33) {
            arrayOf(
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    var hasPermission by remember {
        mutableStateOf(
            requiredPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result.values.any { it }
        if (hasPermission) {
            onScanMedia()
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            onScanMedia()
        }
    }

    var activeCategory by remember { mutableStateOf(MediaCategory.ALL) }
    var query by remember { mutableStateOf("") }

    val filtered = remember(mediaItems, activeCategory, query) {
        mediaItems.filter { entry ->
            val catOk = activeCategory == MediaCategory.ALL || entry.category == activeCategory
            val qOk = query.isBlank() || entry.title.contains(query, ignoreCase = true) ||
                entry.folderLabel.contains(query, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 22.dp)
    ) {
        SmartTvHeader(
            sectionLabel = "IMRAN MEDIA",
            subtitle = "Fail sebenar daripada storan dalaman & pemacu USB melalui Android MediaStore.",
            animationLevel = settings.animationLevel,
            playSound = settings.navigationSoundsEnabled,
            onBack = onBack,
            rightAction = {
                TvFocusCard(
                    onClick = {
                        if (hasPermission) onScanMedia() else permissionLauncher.launch(requiredPermissions)
                    },
                    animationLevel = settings.animationLevel,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = if (hasPermission) "Imbas Semula" else "Beri Akses Storan",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari video, muzik atau gambar...", color = palette.textSecondary) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            MediaCategory.entries.forEach { cat ->
                val active = activeCategory == cat
                TvFocusCard(
                    onClick = { activeCategory = cat },
                    animationLevel = settings.animationLevel,
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text(
                        text = if (active) "✓ ${cat.displayName}" else cat.displayName,
                        color = if (active) palette.accent else palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        when {
            !hasPermission -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Kebenaran membaca storan diperlukan untuk mengimbas fail sebenar.",
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tiada media palsu dipaparkan dalam IMRAN SMART TV.",
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TvFocusCard(
                        onClick = { permissionLauncher.launch(requiredPermissions) },
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = "Benarkan Akses Media",
                            color = palette.accent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }
                }
            }
            isLoading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = palette.accent)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Mengimbas storan dalaman & USB...", color = palette.textSecondary)
                }
            }
            filtered.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Tiada fail media ditemui pada storan atau USB.", color = palette.textPrimary, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Letakkan fail video, muzik atau gambar pada peranti / USB, atau buka pemain pilihan.",
                        color = palette.textSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    TvFocusCard(
                        onClick = onOpenLibrary,
                        animationLevel = settings.animationLevel,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = "Buka App Library 2.0",
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp)
                        )
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 248.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filtered, key = { "${it.category.name}-${it.id}" }) { entry ->
                        val sizeMb = String.format("%.2f MB", entry.sizeBytes / (1024f * 1024f))
                        val resTag = if (entry.category == MediaCategory.VIDEO && (entry.width > 0 || entry.height > 0)) {
                            " · ${VideoPlaybackOptimizer.resolutionBadge(entry.width, entry.height)}"
                        } else {
                            ""
                        }
                        TvFocusCard(
                            onClick = { onOpenMedia(entry) },
                            animationLevel = settings.animationLevel,
                            playSound = settings.navigationSoundsEnabled,
                            modifier = Modifier.height(118.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${entry.category.displayName}$resTag · ${entry.folderLabel}",
                                    color = palette.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.title,
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$sizeMb · ${entry.mimeType}",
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
