package com.f19.common.utils

import android.os.Build
import android.telephony.PhoneNumberUtils
import androidx.annotation.RequiresApi
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun String.normalizePhoneNumber() = PhoneNumberUtils.normalizeNumber(this)

operator fun String.times(x: Int): String {
    val stringBuilder = StringBuilder()
    for (i in 1..x) {
        stringBuilder.append(this)
    }
    return stringBuilder.toString()
}