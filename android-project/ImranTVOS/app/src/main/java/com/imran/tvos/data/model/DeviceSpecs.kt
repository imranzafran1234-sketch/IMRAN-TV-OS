package com.imran.tvos.data.model

import android.os.Build

data class DeviceSpecs(
    val model: String = Build.MODEL.ifBlank { "Tanix TX6" },
    val manufacturer: String = Build.MANUFACTURER.ifBlank { "Tanix" },
    val androidVersion: String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
    val processor: String = "Allwinner H6 · 4 Teras ARM Cortex-A53",
    val gpu: String = "ARM Mali-T720 MP2",
    val ramGb: String = "4 GB",
    val storageGb: String = "55.26 GB",
    val resolution: String = "1920 × 1080 (Landskap)",
    val appVersion: String = "IMRAN SMART TV V2.0.0"
)
