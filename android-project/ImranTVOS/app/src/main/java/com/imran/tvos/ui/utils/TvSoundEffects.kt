package com.imran.tvos.ui.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.view.SoundEffectConstants
import android.view.View
import kotlin.math.PI
import kotlin.math.sin

enum class TvNavDirection(val startHz: Double, val endHz: Double, val fallbackConst: Int) {
    LEFT(470.0, 360.0, SoundEffectConstants.NAVIGATION_LEFT),
    RIGHT(510.0, 650.0, SoundEffectConstants.NAVIGATION_RIGHT),
    UP(560.0, 740.0, SoundEffectConstants.NAVIGATION_UP),
    DOWN(460.0, 310.0, SoundEffectConstants.NAVIGATION_DOWN),
    CONFIRM(440.0, 720.0, SoundEffectConstants.CLICK)
}

/**
 * Penjana bunyi navigasi Smart TV terbina dalam (PCM ringan 68ms).
 * Tetap berbunyi dengan jelas pada Tanix TX6 Android 9 walaupun bunyi sentuhan sistem dimatikan.
 */
object TvSoundEffects {
    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var lastPlayedMs: Long = 0L

    private const val SAMPLE_RATE = 22050
    private val mainHandler = Handler(Looper.getMainLooper())
    private val pcmCache = HashMap<TvNavDirection, ShortArray>()

    private fun buildTonePcm(dir: TvNavDirection): ShortArray {
        pcmCache[dir]?.let { return it }
        val durationSec = if (dir == TvNavDirection.CONFIRM) 0.095 else 0.068
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count.toDouble()
            val freq = dir.startHz + (dir.endHz - dir.startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = (i / (SAMPLE_RATE * 0.006)).coerceIn(0.0, 1.0)
            val decay = (1.0 - t) * (1.0 - t)
            val env = attack * decay
            val wave = sin(phase) * 0.78 + sin(phase * 2.0) * 0.22
            samples[i] = (wave * env * 13500.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        pcmCache[dir] = samples
        return samples
    }

    fun playMove(direction: TvNavDirection, fallbackView: View? = null) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (direction != TvNavDirection.CONFIRM && now - lastPlayedMs < 55L) return
        lastPlayedMs = now

        val played = runCatching {
            val pcm = buildTonePcm(direction)
            val bytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bytes)
                .build()
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                error("AudioTrack failed to initialize")
            }
            track.write(pcm, 0, pcm.size)
            track.setNotificationMarkerPosition(pcm.size)
            track.setPlaybackPositionUpdateListener(
                object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack?) {
                        runCatching {
                            t?.stop()
                            t?.release()
                        }
                    }
                    override fun onPeriodicNotification(t: AudioTrack?) = Unit
                },
                mainHandler
            )
            track.play()
        }.isSuccess

        if (!played) {
            runCatching { fallbackView?.playSoundEffect(direction.fallbackConst) }
        }
    }
}
