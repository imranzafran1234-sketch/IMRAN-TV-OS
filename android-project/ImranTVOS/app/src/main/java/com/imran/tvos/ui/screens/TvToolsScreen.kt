package com.imran.tvos.ui.screens

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.media.tv.TvInputManager
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imran.tvos.R
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.TvApp
import com.imran.tvos.ui.components.AppLogoIcon
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun safeStart(context: Context, intent: Intent): Boolean {
    return runCatching {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            true
        } else {
            false
        }
    }.getOrDefault(false)
}

private fun readStorageSummary(): Triple<String, String, String> {
    return runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalGb = stat.totalBytes / (1024.0 * 1024.0 * 1024.0)
        val freeGb = stat.availableBytes / (1024.0 * 1024.0 * 1024.0)
        val usedGb = (totalGb - freeGb).coerceAtLeast(0.0)
        Triple(
            String.format(Locale.US, "%.1f GB", totalGb),
            String.format(Locale.US, "%.1f GB", usedGb),
            String.format(Locale.US, "%.1f GB", freeGb)
        )
    }.getOrDefault(Triple("-", "-", "-"))
}

@Composable
fun TvToolsScreen(
    settings: AppSettings,
    onOpenMedia: () -> Unit,
    onOpenScreensaver: () -> Unit,
    onClearChatCache: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current
    var urlDraft by remember { mutableStateOf("https://www.google.com") }
    val storage = remember { readStorageSummary() }
    val screenRecordSupported = remember(context) {
        runCatching {
            context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager != null
        }.getOrDefault(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 40.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("PUSAT UTILITI TV", color = palette.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Pelayar Web · File Manager · Mirroring/Cast · Galeri · Muzik · Rakaman Skrin · Penjimat Skrin · Storan",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
            TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
            }
        }

        // Baris 1: Pelayar Web
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
                .border(1.dp, palette.borderSubtle, RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Pelayar Web TV", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = urlDraft,
                    onValueChange = { urlDraft = it },
                    placeholder = { Text("https://...", color = palette.textSecondary) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                TvFocusCard(
                    onClick = {
                        val normalized = if (urlDraft.startsWith("http")) urlDraft.trim() else "https://${urlDraft.trim()}"
                        val ok = safeStart(context, Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
                        if (!ok) onShowMessage("Tiada pelayar web terpasang pada Tanix TX6.")
                    },
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 12.dp
                ) {
                    Text("Buka Laman", color = palette.accent, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "Google" to "https://www.google.com",
                    "YouTube TV" to "https://www.youtube.com/tv",
                    "Wikipedia" to "https://ms.wikipedia.org",
                    "Berita RTM" to "https://berita.rtm.gov.my"
                ).forEach { (label, url) ->
                    TvFocusCard(
                        onClick = {
                            val ok = safeStart(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            if (!ok) onShowMessage("Tiada pelayar web ditemui.")
                        },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 10.dp
                    ) {
                        Text(label, color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                }
            }
        }

        // Baris 2: File Manager, Screen Mirroring, Cast
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ToolActionCard(
                title = "File Manager",
                subtitle = "Buka fail dalaman & USB",
                onClick = {
                    val docIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                    }
                    val ok = safeStart(context, docIntent) ||
                        safeStart(context, Intent(Intent.ACTION_VIEW).setType("resource/folder")) ||
                        safeStart(context, Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
                    if (!ok) onShowMessage("Sila pasang aplikasi Pengurus Fail untuk melayari USB.")
                },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ToolActionCard(
                title = "Screen Mirroring",
                subtitle = "Miracast Tanix TX6 / Wi-Fi",
                onClick = {
                    val pm = context.packageManager
                    val miracast = pm.getLeanbackLaunchIntentForPackage("com.softwinner.miracastReceiver")
                        ?: pm.getLaunchIntentForPackage("com.softwinner.miracastReceiver")
                    val ok = (miracast != null && safeStart(context, miracast)) ||
                        safeStart(context, Intent(Settings.ACTION_CAST_SETTINGS)) ||
                        safeStart(context, Intent(Settings.ACTION_WIFI_SETTINGS))
                    if (!ok) onShowMessage("Tetapan Screen Mirroring tidak ditemui pada firmware ini.")
                },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ToolActionCard(
                title = "Cast Telefon ke TV",
                subtitle = "Buka Tetapan Cast / Rangkaian",
                onClick = {
                    val ok = safeStart(context, Intent(Settings.ACTION_CAST_SETTINGS)) ||
                        safeStart(context, Intent(Settings.ACTION_WIFI_SETTINGS))
                    if (!ok) onShowMessage("Sambungkan telefon & TX6 ke Wi-Fi yang sama untuk Cast.")
                },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
        }

        // Baris 3: Galeri, Pemain Muzik, Rakaman Skrin, Penjimat Skrin
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ToolActionCard(
                title = "Galeri Gambar & Video",
                subtitle = "Media tempatan & USB",
                onClick = onOpenMedia,
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ToolActionCard(
                title = "Pemain Muzik",
                subtitle = "Main audio tempatan (offline)",
                onClick = onOpenMedia,
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ToolActionCard(
                title = "Rakaman Skrin",
                subtitle = if (screenRecordSupported) "API tersedia (semak sistem)" else "Tidak disokong firmware",
                onClick = {
                    if (screenRecordSupported) {
                        val opened = safeStart(context, Intent("android.settings.SCREEN_RECORDING_SETTINGS")) ||
                            safeStart(context, Intent(Settings.ACTION_DISPLAY_SETTINGS))
                        if (!opened) {
                            onShowMessage("MediaProjection tersedia, tetapi perakam terbina dalam tidak ditemui pada TX6 Android 9.")
                        }
                    } else {
                        onShowMessage("Rakaman skrin tidak disokong pada peranti ini.")
                    }
                },
                settings = settings,
                modifier = Modifier.weight(1f)
            )
            ToolActionCard(
                title = "Penjimat Skrin",
                subtitle = "Jam & Gunung Bintang (offline)",
                onClick = onOpenScreensaver,
                settings = settings,
                modifier = Modifier.weight(1f)
            )
        }

        // Baris 4: Pengurusan Storan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
                .border(1.dp, palette.borderSubtle, RoundedCornerShape(18.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pengurusan Storan", color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Jumlah: ${storage.first}  ·  Digunakan: ${storage.second}  ·  Baki: ${storage.third}",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TvFocusCard(
                    onClick = {
                        onClearChatCache()
                        onShowMessage("Cache perbualan AI telah dikosongkan.")
                    },
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 10.dp
                ) {
                    Text("Kosongkan Cache AI", color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                }
                TvFocusCard(
                    onClick = {
                        val ok = safeStart(context, Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)) ||
                            safeStart(context, Intent(Settings.ACTION_SETTINGS))
                        if (!ok) onShowMessage("Tetapan storan tidak dapat dibuka.")
                    },
                    playSound = settings.navigationSoundsEnabled,
                    cornerRadius = 10.dp
                ) {
                    Text("Tetapan Storan Android", color = palette.accent, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                }
            }
        }
    }
}

@Composable
fun TvCategoryHubScreen(
    mode: String,
    apps: List<TvApp>,
    settings: AppSettings,
    onOpenApp: (TvApp) -> Unit,
    onOpenTools: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current

    val title = when (mode) {
        "live" -> "Live TV"
        "movies" -> "Movies"
        "series" -> "Series"
        "games" -> "Games"
        "music" -> "Music"
        "input" -> "Input / HDMI"
        else -> "Apps"
    }

    val subtitle = when (mode) {
        "live" -> "Aplikasi siaran langsung & saluran TV terpasang pada Tanix TX6."
        "movies" -> "Filem, pemain video & koleksi USB tempatan (offline/online)."
        "series" -> "Siri TV & penstriman hiburan keluarga."
        "games" -> "Permainan & emulator yang dipasang pada TV Box."
        "music" -> "Pemain muzik & aplikasi audio ruang tamu."
        "input" -> "Sumber paparan HDMI, AV & Screen Mirroring pada TV Box."
        else -> "Semua aplikasi terpasang."
    }

    val filtered = remember(apps, mode) {
        when (mode) {
            "games" -> apps.filter { it.label.contains("game", true) || it.packageName.contains("game", true) || it.packageName.contains("retro", true) }.ifEmpty { apps }
            "music" -> apps.filter { it.label.contains("music", true) || it.label.contains("spotify", true) || it.label.contains("audio", true) || it.packageName.contains("music", true) || it.packageName.contains("vlc", true) }.ifEmpty { apps }
            "live", "movies", "series" -> apps.filter { it.isLeanback }.ifEmpty { apps }
            else -> apps
        }
    }

    val tvInputs = remember(context, mode) {
        if (mode != "input") {
            emptyList()
        } else {
            runCatching {
                val mgr = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager
                mgr?.tvInputList?.map { info ->
                    val label = runCatching { info.loadLabel(context)?.toString() }.getOrNull()
                    label?.ifBlank { info.id } ?: info.id
                }.orEmpty()
            }.getOrDefault(emptyList())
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
                Text(title, color = palette.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = palette.textSecondary, fontSize = 13.sp)
            }
            TvFocusCard(onClick = onBack, playSound = settings.navigationSoundsEnabled, cornerRadius = 12.dp) {
                Text("Kembali", color = palette.accent, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (mode == "input") {
            val sources = if (tvInputs.isNotEmpty()) {
                tvInputs.map { it to "Sumber sistem dikesan oleh TV Box" }
            } else {
                listOf(
                    "HDMI 1 (Tanix TX6 Utama)" to "Output utama Android TV · 1920 × 1080",
                    "HDMI 2" to "Tukar input menggunakan alat kawalan TV",
                    "AV / Komposit" to "Input analog TV",
                    "Screen Mirroring / Cast" to "Cerminkan skrin telefon tanpa kabel"
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(sources) { (label, note) ->
                    TvFocusCard(
                        onClick = {
                            if (label.contains("Mirroring", true)) {
                                onOpenTools()
                            } else {
                                val ok = safeStart(context, Intent(Settings.ACTION_DISPLAY_SETTINGS)) ||
                                    safeStart(context, Intent(Settings.ACTION_SETTINGS))
                                if (!ok) onShowMessage("Gunakan butang Input/Source pada alat kawalan TV anda.")
                            }
                        },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 16.dp
                    ) {
                        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(label, color = palette.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(note, color = palette.textSecondary, fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    TvFocusCard(
                        onClick = { onOpenApp(app) },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 16.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppLogoIcon(drawable = app.icon, label = app.label, size = 46.dp, cornerRadius = 12.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = palette.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (app.isLeanback) "Android TV" else "Aplikasi",
                                    color = palette.accent,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvScreensaverOverlay(onDismiss: () -> Unit) {
    var nowText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale("ms", "MY"))
        val dateFmt = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("ms", "MY"))
        while (true) {
            val now = Date()
            nowText = timeFmt.format(now)
            dateText = dateFmt.format(now)
            delay(1000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusable()
            .clickable { onDismiss() }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    onDismiss()
                    true
                } else {
                    false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.imran_mountain_stars_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x5502040E), Color(0x3302040E), Color(0x9902040E))
                    )
                )
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(nowText, color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(dateText, color = Color(0xFFE2E8F0), fontSize = 20.sp)
            Spacer(modifier = Modifier.height(22.dp))
            Text("IMRAN SMART TV · Tekan mana-mana butang untuk kembali", color = Color(0xFFCBD5E1), fontSize = 13.sp)
        }
    }
}

@Composable
private fun ToolActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val palette = LocalImranPalette.current
    TvFocusCard(
        onClick = onClick,
        playSound = settings.navigationSoundsEnabled,
        cornerRadius = 16.dp,
        modifier = modifier.height(92.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, color = palette.textSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
