package com.f19.callscreening.extensions

import android.telephony.PhoneNumberUtils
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