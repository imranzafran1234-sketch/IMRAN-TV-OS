package com.imran.tvos.ui.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.SoundEffectConstants
import android.view.View
import kotlin.math.PI
import kotlin.math.sin

enum class TvNavDirection(val startHz: Double, val endHz: Double, val fallbackConst: Int) {
    LEFT(450.0, 330.0, SoundEffectConstants.NAVIGATION_LEFT),
    RIGHT(520.0, 690.0, SoundEffectConstants.NAVIGATION_RIGHT),
    UP(590.0, 790.0, SoundEffectConstants.NAVIGATION_UP),
    DOWN(440.0, 290.0, SoundEffectConstants.NAVIGATION_DOWN),
    CONFIRM(460.0, 760.0, SoundEffectConstants.CLICK)
}

/**
 * Penjana bunyi navigasi Smart TV terbina dalam (PCM statik pantas).
 * Menggunakan AudioAttributes.USAGE_MEDIA supaya sentiasa berbunyi jelas pada
 * Tanix TX6 Android 9 (STREAM_MUSIC / HDMI TV) walaupun bunyi sentuhan sistem dimatikan.
 */
object TvSoundEffects {
    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var lastPlayedMs: Long = 0L

    private const val SAMPLE_RATE = 22050
    private val lock = Any()
    private val pcmCache = HashMap<TvNavDirection, ShortArray>()
    private val trackPool = HashMap<TvNavDirection, AudioTrack>()

    private fun buildTonePcm(dir: TvNavDirection): ShortArray {
        pcmCache[dir]?.let { return it }
        val durationSec = if (dir == TvNavDirection.CONFIRM) 0.105 else 0.082
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count.toDouble()
            val freq = dir.startHz + (dir.endHz - dir.startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val attack = (i / (SAMPLE_RATE * 0.005)).coerceIn(0.0, 1.0)
            val decay = (1.0 - t) * (1.0 - t)
            val env = attack * decay
            val wave = sin(phase) * 0.74 + sin(phase * 2.0) * 0.26
            samples[i] = (wave * env * 21000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        pcmCache[dir] = samples
        return samples
    }

    private fun getOrCreateTrack(dir: TvNavDirection): AudioTrack? {
        trackPool[dir]?.let { existing ->
            if (existing.state == AudioTrack.STATE_INITIALIZED) return existing
            runCatching { existing.release() }
            trackPool.remove(dir)
        }
        val pcm = buildTonePcm(dir)
        val bytes = pcm.size * 2
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
        }.getOrNull() ?: return null

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            return null
        }
        track.write(pcm, 0, pcm.size)
        trackPool[dir] = track
        return track
    }

    fun playMove(direction: TvNavDirection, fallbackView: View? = null) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val minInterval = if (direction == TvNavDirection.CONFIRM) 30L else 68L
        if (now - lastPlayedMs < minInterval) return
        lastPlayedMs = now

        val played = runCatching {
            synchronized(lock) {
                val track = getOrCreateTrack(direction) ?: error("AudioTrack unavailable")
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.reloadStaticData()
                track.play()
            }
        }.isSuccess

        if (!played) {
            runCatching { fallbackView?.playSoundEffect(direction.fallbackConst) }
        }
    }
}
