package com.imran.tvos.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.KeyEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.imran.tvos.data.model.AppSettings
import com.imran.tvos.data.model.MediaEntry
import com.imran.tvos.data.repository.VideoPlaybackOptimizer
import com.imran.tvos.ui.components.TvFocusCard
import com.imran.tvos.ui.theme.LocalImranPalette
import kotlinx.coroutines.delay

/**
 * Pemain video 4K / HD perkakasan (hardware-accelerated) terbina dalam IMRAN SMART TV.
 * Menggunakan SurfaceView terus kepada Hardware Composer (HWC) Allwinner H6 untuk
 * main balik lancar dengan beban GPU minimum serta kawalan penuh alat kawalan jauh TV.
 */
@Composable
fun VideoPlayerScreen(
    entry: MediaEntry,
    settings: AppSettings,
    onOpenExternal: (MediaEntry) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalImranPalette.current
    val context = LocalContext.current

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var durationMs by remember { mutableIntStateOf(entry.durationMs.toInt().coerceAtLeast(0)) }
    var positionMs by remember { mutableIntStateOf(0) }
    var videoWidth by remember { mutableIntStateOf(entry.width) }
    var videoHeight by remember { mutableIntStateOf(entry.height) }
    var showControls by remember { mutableStateOf(true) }
    var lastInteractionTick by remember { mutableIntStateOf(0) }

    BackHandler(onBack = onBack)

    fun togglePlayPause() {
        val player = mediaPlayerRef ?: return
        if (!isPrepared) return
        runCatching {
            if (player.isPlaying) {
                player.pause()
                isPlaying = false
            } else {
                player.start()
                isPlaying = true
            }
        }
        showControls = true
        lastInteractionTick++
    }

    fun seekRelative(deltaMs: Int) {
        val player = mediaPlayerRef ?: return
        if (!isPrepared) return
        runCatching {
            val target = (player.currentPosition + deltaMs).coerceIn(0, player.duration.coerceAtLeast(0))
            player.seekTo(target)
            positionMs = target
        }
        showControls = true
        lastInteractionTick++
    }

    // Kemas kini bar masa semasa video dimainkan
    LaunchedEffect(isPrepared, isPlaying) {
        while (isPrepared && isPlaying) {
            runCatching {
                mediaPlayerRef?.let { mp ->
                    positionMs = mp.currentPosition
                    if (durationMs <= 0) durationMs = mp.duration.coerceAtLeast(0)
                }
            }
            delay(500L)
        }
    }

    // Sembunyikan kawalan secara automatik selepas 5 saat semasa main balik aktif
    LaunchedEffect(showControls, isPlaying, lastInteractionTick) {
        if (showControls && isPlaying && errorMessage == null) {
            delay(5_000L)
            showControls = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayerRef?.stop()
                mediaPlayerRef?.release()
            }
            mediaPlayerRef = null
        }
    }

    val badge = VideoPlaybackOptimizer.resolutionBadge(videoWidth, videoHeight)
    val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusable()
            .clickable {
                showControls = !showControls
                lastInteractionTick++
            }
            .onPreviewKeyEvent { ev ->
                if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (ev.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                    KeyEvent.KEYCODE_SPACE -> {
                        togglePlayPause()
                        true
                    }
                    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (!showControls) {
                            seekRelative(10_000)
                            true
                        } else {
                            lastInteractionTick++
                            false
                        }
                    }
                    KeyEvent.KEYCODE_MEDIA_REWIND,
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (!showControls) {
                            seekRelative(-10_000)
                            true
                        } else {
                            lastInteractionTick++
                            false
                        }
                    }
                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER -> {
                        if (!showControls) {
                            showControls = true
                            lastInteractionTick++
                            true
                        } else {
                            lastInteractionTick++
                            false
                        }
                    }
                    else -> false
                }
            }
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    keepScreenOn = true
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            runCatching {
                                val mp = MediaPlayer().apply {
                                    setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                            .build()
                                    )
                                    setDisplay(holder)
                                    setScreenOnWhilePlaying(true)
                                    setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                                    setDataSource(context, entry.contentUri)
                                    setOnPreparedListener { player ->
                                        isPrepared = true
                                        durationMs = player.duration.coerceAtLeast(0)
                                        if (player.videoWidth > 0) videoWidth = player.videoWidth
                                        if (player.videoHeight > 0) videoHeight = player.videoHeight
                                        player.start()
                                        isPlaying = true
                                    }
                                    setOnVideoSizeChangedListener { _, w, h ->
                                        if (w > 0) videoWidth = w
                                        if (h > 0) videoHeight = h
                                    }
                                    setOnCompletionListener {
                                        isPlaying = false
                                        showControls = true
                                    }
                                    setOnErrorListener { _, what, extra ->
                                        isPlaying = false
                                        showControls = true
                                        errorMessage =
                                            "Format video ini mungkin memerlukan pemain luar (kod $what/$extra). Tekan 'Pemain Luar (VLC/MX/Kodi)' untuk main balik perkakasan penuh."
                                        true
                                    }
                                    prepareAsync()
                                }
                                mediaPlayerRef = mp
                            }.onFailure { err ->
                                errorMessage = err.message ?: "Gagal memulakan pemain video perkakasan."
                                showControls = true
                            }
                        }

                        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                            // SurfaceView diselaraskan secara automatik oleh Hardware Composer
                        }

                        override fun surfaceDestroyed(holder: SurfaceHolder) {
                            runCatching {
                                mediaPlayerRef?.release()
                            }
                            mediaPlayerRef = null
                            isPrepared = false
                            isPlaying = false
                        }
                    })
                }
            }
        )

        if (showControls || errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xB8000000), Color.Transparent, Color(0xCC000000))
                        )
                    )
            )

            // Bar Atas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 36.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val resText = if (videoWidth > 0 && videoHeight > 0) "$videoWidth×$videoHeight · $badge" else badge
                    Text(
                        text = "$resText · Mod Perkakasan (SurfaceView HWC)",
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvFocusCard(
                        onClick = { onOpenExternal(entry) },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = "Pemain Luar (VLC/MX/Kodi)",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    TvFocusCard(
                        onClick = onBack,
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = "Kembali",
                            color = palette.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Bar Mesej Ralat Codec (jika ada)
            errorMessage?.let { msg ->
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 64.dp)
                        .background(Color(0xE60B1120), RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(msg, color = Color.White, fontSize = 16.sp)
                    TvFocusCard(
                        onClick = { onOpenExternal(entry) },
                        playSound = settings.navigationSoundsEnabled,
                        cornerRadius = 12.dp
                    ) {
                        Text(
                            text = "Buka dalam VLC / Kodi / MX Player",
                            color = palette.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // Bar Kawalan Bawah
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 36.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = palette.accent,
                    trackColor = Color(0x55FFFFFF)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatTimeMs(positionMs)} / ${formatTimeMs(durationMs)}",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvFocusCard(
                            onClick = { seekRelative(-10_000) },
                            playSound = settings.navigationSoundsEnabled,
                            cornerRadius = 12.dp
                        ) {
                            Text("-10s", color = Color.White, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                        }
                        TvFocusCard(
                            onClick = { togglePlayPause() },
                            playSound = settings.navigationSoundsEnabled,
                            cornerRadius = 12.dp
                        ) {
                            Text(
                                text = if (isPlaying) "Jeda" else "Main",
                                color = palette.accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                            )
                        }
                        TvFocusCard(
                            onClick = { seekRelative(10_000) },
                            playSound = settings.navigationSoundsEnabled,
                            cornerRadius = 12.dp
                        ) {
                            Text("+10s", color = Color.White, modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) {
        String.format("%d:%02d:%02d", h, m, s)
    } else {
        String.format("%02d:%02d", m, s)
    }
}
