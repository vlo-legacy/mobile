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
/**
 * Tiện ích xử lý số điện thoại
 * - Bỏ số 0 đầu nếu có
 * - Giữ lại 9 số
 * - Thêm mã quốc gia ở đầu
 */
fun String.formatPhoneNumber(countryCode: String): String {
    // Loại bỏ tất cả ký tự không phải số
    val digitsOnly = this.replace(Regex("[^0-9]"), "")

    // Bỏ số 0 đầu nếu có
    val withoutLeadingZero = if (digitsOnly.startsWith("0")) {
        digitsOnly.substring(1)
    } else {
        digitsOnly
    }

    // Giữ lại 9 số đầu tiên
    val nineDigits = if (withoutLeadingZero.length > 9) {
        withoutLeadingZero.substring(0, 9)
    } else {
        withoutLeadingZero
    }

    // Thêm mã quốc gia ở đầu
    return "$countryCode$nineDigits"
}

/**
 * Tiện ích kiểm tra số điện thoại hợp lệ
 */
fun String.isValidPhoneNumber(): Boolean {
    val digitsOnly = this.replace(Regex("[^0-9]"), "")
    val withoutLeadingZero = if (digitsOnly.startsWith("0")) {
        digitsOnly.substring(1)
    } else {
        digitsOnly
    }
    return withoutLeadingZero.length >= 9 && withoutLeadingZero.length <= 10
}

fun String?.orDots(): String {
    return if (this.isNullOrBlank()) "..." else this
}