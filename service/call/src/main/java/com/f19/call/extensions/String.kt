package com.f19.call.extensions

import android.os.Build
import android.telephony.PhoneNumberUtils
import androidx.annotation.RequiresApi
import com.f19.call.activity.call.state.CallState
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.toString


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

fun String.phoneNumberStandardization(phone: String, countryIso: String = "VN"): String? {
    val phoneUtil = PhoneNumberUtil.getInstance()
    return try {
        val numberProto = phoneUtil.parse(phone, countryIso)
        if (phoneUtil.isValidNumber(numberProto)) {
            phoneUtil.format(numberProto, PhoneNumberUtil.PhoneNumberFormat.E164)
        } else {
            null
        }
    } catch (e: NumberParseException) {
        null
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

fun String.isPhoneNumber(): Boolean {
    return this.matches("^[0-9+\\-\\)\\( *#]+\$".toRegex())
}

fun String.trimToComparableNumber(): String {
    // don't trim if it's not a phone number
    if (!this.isPhoneNumber()) {
        return this
    }
    val normalizedNumber = this.normalizeString()
    val startIndex = Math.max(0, normalizedNumber.length - 9)
    return normalizedNumber.substring(startIndex)
}

fun String.isBlockedNumberPattern() = contains("*")

fun String.getNameLetter() = normalizeString().toCharArray().getOrNull(0)?.toString()?.uppercase(Locale.getDefault()) ?: "A"

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
fun formatDayCode(timestamp: Long): String {
    val inputDate = LocalDate.ofInstant(
        Instant.ofEpochMilli(timestamp),
        ZoneId.systemDefault()
    )

    val today = LocalDate.now()
    val yesterday = today.minusDays(1)

    return when (inputDate) {
        today -> "Hôm nay"
        yesterday -> "Hôm qua"
        else -> inputDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }
}
