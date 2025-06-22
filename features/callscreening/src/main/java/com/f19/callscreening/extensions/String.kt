package com.f19.callscreening.extensions

import android.telephony.PhoneNumberUtils
import com.f19.callscreening.activity.call.state.CallState
import java.text.Normalizer
import java.util.Locale

val normalizeRegex = "\\p{InCombiningDiacriticalMarks}+".toRegex()

// remove diacritics, for example č -> c
fun String.normalizeString() = Normalizer.normalize(this, Normalizer.Form.NFD).replace(normalizeRegex, "")

fun String.normalizePhoneNumber() = PhoneNumberUtils.normalizeNumber(this)

fun String.formatPhoneNumber(minimumLength: Int = 4): String {
    val country = Locale.getDefault().country
    return if (this.length >= minimumLength) {
        PhoneNumberUtils.formatNumber(this, country)?.toString() ?: this
    } else {
        this
    }
}

operator fun String.times(x: Int): String {
    val stringBuilder = StringBuilder()
    for (i in 1..x) {
        stringBuilder.append(this)
    }
    return stringBuilder.toString()
}

fun CallState.getDisplayText(): String {
    return when (this) {
        CallState.RINGING -> "Đang đổ chuông"
        CallState.CONNECTING -> "Đang kết nối"
        CallState.ACTIVE -> "Đang gọi"
        CallState.DISCONNECTED -> "Đã kết thúc"
    }
}

fun Int.getFormattedDuration(): String {
    val minutes = this / 60
    val seconds = this % 60
    return String.format("%02d:%02d", minutes, seconds)
}