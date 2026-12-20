package com.imran.tvos.data.model

import android.graphics.drawable.Drawable

data class TvApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val isLeanback: Boolean = false,
    val launchCount: Int = 0
)
