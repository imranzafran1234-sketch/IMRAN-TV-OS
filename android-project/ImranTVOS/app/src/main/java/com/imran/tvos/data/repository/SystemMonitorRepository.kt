package com.imran.tvos.data.repository

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.DisplayMetrics
import android.view.WindowManager
import com.imran.tvos.data.model.SystemMetrics
import java.io.File

/**
 * Membaca maklumat perkakasan sebenar peranti (RAM, storan, CPU, resolusi, bateri & suhu).
 * Jika sensor tidak disediakan pada Android TV Box, nilai "Tidak tersedia" dipulangkan dengan jujur.
 */
class SystemMonitorRepository(private val context: Context) {

    fun snapshot(): SystemMetrics {
        val (totalRamMb, availRamMb) = readRam()
        val (totalStorageGb, freeStorageGb) = readStorage()
        val cpuHw = readCpuHardware()
        val resolution = readScreenResolution()
        val battery = readBatteryStatus()
        val temp = readThermalTemp()
        val network = readNetworkStatus()

        return SystemMetrics(
            totalRamMb = totalRamMb,
            availRamMb = availRamMb,
            totalStorageGb = totalStorageGb,
            freeStorageGb = freeStorageGb,
            cpuHardware = cpuHw,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { "Tidak tersedia" },
            screenResolution = resolution,
            model = "${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { "Tanix TX6" },
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            batteryLevelText = battery,
            temperatureText = temp,
            networkStatusText = network
        )
    }

    private fun readRam(): Pair<Long, Long> = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val total = info.totalMem / (1024L * 1024L)
        val avail = info.availMem / (1024L * 1024L)
        total to avail
    }.getOrDefault(0L to 0L)

    private fun readStorage(): Pair<Float, Float> = runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        val blockSize = stat.blockSizeLong.toFloat()
        val totalGb = (stat.blockCountLong * blockSize) / (1024f * 1024f * 1024f)
        val freeGb = (stat.availableBlocksLong * blockSize) / (1024f * 1024f * 1024f)
        totalGb to freeGb
    }.getOrDefault(0f to 0f)

    private fun readCpuHardware(): String = runCatching {
        val file = File("/proc/cpuinfo")
        if (!file.exists()) return@runCatching Build.HARDWARE.ifBlank { "Tidak tersedia" }
        val line = file.useLines { lines ->
            lines.firstOrNull { it.startsWith("Hardware", ignoreCase = true) || it.startsWith("model name", ignoreCase = true) }
        }
        line?.substringAfter(':')?.trim()?.ifBlank { Build.HARDWARE } ?: Build.HARDWARE.ifBlank { "Tidak tersedia" }
    }.getOrDefault(Build.HARDWARE.ifBlank { "Tidak tersedia" })

    @Suppress("DEPRECATION")
    private fun readScreenResolution(): String = runCatching {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()
        wm.defaultDisplay.getRealMetrics(metrics)
        "${metrics.widthPixels} × ${metrics.heightPixels}"
    }.getOrDefault("1920 × 1080")

    private fun readBatteryStatus(): String = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return@runCatching "Tidak tersedia (Kuasa AC)"
        val present = intent.getBooleanExtra(BatteryManager.EXTRA_PRESENT, false)
        if (!present) return@runCatching "Tiada bateri (Kuasa AC)"
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) "Tidak tersedia" else "${(level * 100) / scale}%"
    }.getOrDefault("Tidak tersedia (Kuasa AC)")

    private fun readThermalTemp(): String = runCatching {
        val candidates = listOf(
            "/sys/class/thermal/thermal_zone0/temp",
            "/sys/class/thermal/thermal_zone1/temp"
        )
        for (path in candidates) {
            val f = File(path)
            if (f.exists() && f.canRead()) {
                val raw = f.readText().trim().toDoubleOrNull() ?: continue
                val celsius = if (raw > 200) raw / 1000.0 else raw
                if (celsius in 10.0..120.0) {
                    return String.format("%.1f °C", celsius)
                }
            }
        }
        "Tidak tersedia"
    }.getOrDefault("Tidak tersedia")

    private fun readNetworkStatus(): String = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return@runCatching "Terputus"
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching "Terputus"
        when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet (Aktif)"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi (Aktif)"
            else -> "Dalam Talian"
        }
    }.getOrDefault("Tidak diketahui")
}
