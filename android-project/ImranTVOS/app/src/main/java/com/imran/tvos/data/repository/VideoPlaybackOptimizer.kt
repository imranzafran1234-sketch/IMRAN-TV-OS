package com.imran.tvos.data.repository

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.MediaCodecList
import android.os.Build
import android.provider.Settings
import android.view.Display
import android.view.WindowManager

data class CodecSupportInfo(
    val h264Hardware: Boolean = false,
    val hevc4kHardware: Boolean = false,
    val vp9Hardware: Boolean = false,
    val av1Hardware: Boolean = false,
    val activeResolution: String = "-",
    val maxSupportedModeLabel: String = "-",
    val supports4kOutput: Boolean = false,
    val hdrSupported: Boolean = false,
    val summary: String = "Menyemak sokongan video 4K / HD..."
)

/**
 * Mengesan keupayaan penyahkod perkakasan (hardware video decoder) dan mod output HDMI
 * sebenar pada Tanix TX6 (Allwinner H6, Android 9 / API 28), serta mengoptimumkan
 * tetingkap pelancar agar main balik video 4K / HD kekal lancar dalam mana-mana aplikasi.
 */
object VideoPlaybackOptimizer {

    fun inspect(context: Context): CodecSupportInfo {
        val h264 = hasHardwareDecoder("video/avc")
        val hevc = hasHardwareDecoder("video/hevc")
        val vp9 = hasHardwareDecoder("video/x-vnd.on2.vp9")
        val av1 = hasHardwareDecoder("video/av01")

        var activeRes = "-"
        var maxModeLabel = "-"
        var supports4k = false
        var hdr = false

        runCatching {
            val display = getPrimaryDisplay(context)
            if (display != null) {
                val mode = display.mode
                activeRes = "${mode.physicalWidth}×${mode.physicalHeight} @ ${mode.refreshRate.toInt()}Hz"

                val bestMode = display.supportedModes.maxWithOrNull(
                    compareBy<Display.Mode>(
                        { it.physicalWidth.toLong() * it.physicalHeight.toLong() },
                        { it.refreshRate }
                    )
                )
                if (bestMode != null) {
                    maxModeLabel = "${bestMode.physicalWidth}×${bestMode.physicalHeight} @ ${bestMode.refreshRate.toInt()}Hz"
                    supports4k = bestMode.physicalWidth >= 3840 || bestMode.physicalHeight >= 2160
                }

                hdr = display.hdrCapabilities?.supportedHdrTypes?.isNotEmpty() == true
            }
        }

        val summary = buildString {
            val activeCodecs = buildList {
                if (h264) add("H.264")
                if (hevc) add("HEVC/H.265")
                if (vp9) add("VP9")
                if (av1) add("AV1")
            }
            if (activeCodecs.isNotEmpty()) {
                append("Penyahkod perkakasan: ${activeCodecs.joinToString(", ")}")
            } else {
                append("Menggunakan penyahkod lalai sistem Android")
            }
            if (maxModeLabel != "-") {
                append(" · Output HDMI maks: $maxModeLabel")
            }
            if (hdr) {
                append(" · HDR")
            }
        }

        return CodecSupportInfo(
            h264Hardware = h264,
            hevc4kHardware = hevc,
            vp9Hardware = vp9,
            av1Hardware = av1,
            activeResolution = activeRes,
            maxSupportedModeLabel = maxModeLabel,
            supports4kOutput = supports4k,
            hdrSupported = hdr,
            summary = summary
        )
    }

    /**
     * Memilih mod paparan tertinggi yang disokong oleh TV HDMI (contohnya 4K@60Hz / 1080p@60Hz)
     * apabila Mod Lancar 4K / HD diaktifkan. Selamat & tidak mengubah tetapan firmware secara kekal.
     */
    fun applyWindowVideoOptimization(activity: Activity, enabled: Boolean) {
        runCatching {
            if (enabled) {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
            }
            val display = getPrimaryDisplay(activity) ?: return@runCatching
            val params = activity.window.attributes
            if (enabled) {
                val bestMode = display.supportedModes.maxWithOrNull(
                    compareBy<Display.Mode>(
                        { it.physicalWidth.toLong() * it.physicalHeight.toLong() },
                        { it.refreshRate }
                    )
                )
                if (bestMode != null && params.preferredDisplayModeId != bestMode.modeId) {
                    params.preferredDisplayModeId = bestMode.modeId
                    activity.window.attributes = params
                }
            } else if (params.preferredDisplayModeId != 0) {
                params.preferredDisplayModeId = 0
                activity.window.attributes = params
            }
        }
    }

    /**
     * Membebaskan tekanan memori pelancar apabila pengguna membuka aplikasi video/penstriman lain
     * (YouTube, Netflix, VLC, Kodi, dsb.) supaya peranti Tanix TX6 mempunyai RAM & GPU lebih lapang.
     */
    fun yieldLauncherResources() {
        runCatching {
            System.gc()
        }
    }

    fun openDisplaySettings(context: Context): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            }
        }.getOrDefault(false)
    }

    fun resolutionBadge(width: Int, height: Int): String {
        val longSide = maxOf(width, height)
        return when {
            longSide >= 3800 -> "4K UHD"
            longSide >= 2500 -> "2K QHD"
            longSide >= 1900 -> "Full HD"
            longSide >= 1200 -> "HD"
            longSide > 0 -> "SD"
            else -> "AUTO"
        }
    }

    private fun hasHardwareDecoder(mimeType: String): Boolean {
        return runCatching {
            val codecs = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
            codecs.any { info ->
                if (info.isEncoder) return@any false
                val nameLower = info.name.lowercase()
                val isSoftware = nameLower.startsWith("omx.google.") ||
                    nameLower.startsWith("c2.android.") ||
                    nameLower.contains(".sw.") ||
                    nameLower.contains("ffmpeg")
                if (isSoftware) return@any false
                info.supportedTypes.any { it.equals(mimeType, ignoreCase = true) }
            }
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    private fun getPrimaryDisplay(context: Context): Display? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && context is Activity) {
            context.display
        } else {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            wm?.defaultDisplay
        }
    }
}
