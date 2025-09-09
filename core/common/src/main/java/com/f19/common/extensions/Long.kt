package com.f19.common.extensions

import java.text.SimpleDateFormat
import java.util.*

fun Long.toDateString(pattern: String = "dd/MM/yyyy", locale: Locale = Locale.getDefault()): String {
    val date = Date(this)
    val sdf = SimpleDateFormat(pattern, locale)
    return sdf.format(date)
}
