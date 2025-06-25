package com.f19.call.extensions

import android.graphics.Color
import androidx.core.graphics.ColorUtils

fun Int.getContrastColor(): Int {
    val luminance = ColorUtils.calculateLuminance(this)
    return if (luminance > 0.5) 0xFF333333.toInt() else Color.WHITE
}