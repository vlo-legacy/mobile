package com.f19.call.extensions

import android.text.format.DateFormat
import java.util.Calendar
import java.util.Locale

fun Long.toDayCode(format: String = "ddMMyy"): String {
    val cal = Calendar.getInstance(Locale.ENGLISH)
    cal.timeInMillis = this
    return DateFormat.format(format, cal).toString()
}
