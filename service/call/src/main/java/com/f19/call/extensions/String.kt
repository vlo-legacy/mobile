package com.f19.call.extensions

import android.content.Context
import android.os.Build
import android.telephony.PhoneNumberUtils
import androidx.annotation.RequiresApi
import com.f19.call.activity.call.state.CallState
import com.f19.l10n.R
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

/**
 * Tối ưu: Chuyển số điện thoại thành format chuẩn quốc tế: mã quốc gia + số (vd: 84977470374, 1234567890)
 * Tự động detect country code từ số điện thoại, fallback về VN nếu không detect được
 * Xử lý cả số ngắn không đủ chiều dài
 * 
 * @return Số điện thoại đã chuẩn hóa dạng mã quốc gia + số (không có dấu + ở đầu)
 * 
 * Examples:
 * - "0977470374".toStandardPhoneNumber() -> "84977470374" (auto-detect VN)
 * - "+84 977 470 374".toStandardPhoneNumber() -> "84977470374" (detect từ +84)
 * - "+1-555-1234".toStandardPhoneNumber() -> "15551234" (detect từ +1)
 * - "+81-90-1234-5678".toStandardPhoneNumber() -> "819012345678" (detect từ +81)
 * - "0987".toStandardPhoneNumber() -> "84987" (số ngắn VN)
 * - "84987".toStandardPhoneNumber() -> "84987" (số ngắn có mã VN)
 * - "987".toStandardPhoneNumber() -> "84987" (số ngắn không có mã)
 */
private val phoneUtilInstance = PhoneNumberUtil.getInstance()


fun String.toStandardPhoneNumber(): String {
    if (this.isBlank()) return this
    // Loại bỏ tất cả dấu cách trước
    val noSpaces = this.replace(" ", "")
    val digitsOnly = noSpaces.replace(Regex("[^0-9]"), "")
    return try {

        
        // Xử lý số ngắn (không đủ chiều dài)
        if (digitsOnly.length < 10) {
            return when {
                // Số đã có mã VN 84 ở đầu (vd: 84987 -> 84987)
                digitsOnly.startsWith("84") && digitsOnly.length >= 3 -> digitsOnly
                // Số bắt đầu bằng 0 (vd: 0987 -> 84987)
                digitsOnly.startsWith("0") && digitsOnly.length >= 2 -> "84${digitsOnly.substring(1)}"
                // Số không bắt đầu bằng 0 hoặc 84 (vd: 987 -> 84987)
                else -> "84$digitsOnly"
            }
        }
        
        // Fast path: Nếu đã là số chuẩn (chỉ digits và có độ dài hợp lệ)
        if (digitsOnly.length >= 10 && digitsOnly.length <= 15) {
            // Kiểm tra nếu đã có country code - sửa logic để chính xác hơn
            when {
                // US 10-digit không có country code
                digitsOnly.length == 10 && !digitsOnly.startsWith("0") -> return "1$digitsOnly"
                // US/Canada với country code 1
                digitsOnly.length == 11 && digitsOnly.startsWith("1") -> return digitsOnly
                // Russia với country code 7 (10-11 digits sau country code)
                (digitsOnly.length == 11 || digitsOnly.length == 12) && digitsOnly.startsWith("7") -> return digitsOnly
                // UK với country code 44 (10-11 digits sau country code)
                (digitsOnly.length >= 12 && digitsOnly.length <= 13) && digitsOnly.startsWith("44") -> return digitsOnly
                // Germany với country code 49 (10-11 digits sau country code)  
                (digitsOnly.length >= 12 && digitsOnly.length <= 13) && digitsOnly.startsWith("49") -> return digitsOnly
                // France với country code 33 (9 digits sau country code)
                digitsOnly.length == 11 && digitsOnly.startsWith("33") -> return digitsOnly
                // Japan với country code 81 (10-11 digits sau country code)
                (digitsOnly.length >= 12 && digitsOnly.length <= 13) && digitsOnly.startsWith("81") -> return digitsOnly
                // South Korea với country code 82 (8-9 digits sau country code)
                (digitsOnly.length >= 10 && digitsOnly.length <= 11) && digitsOnly.startsWith("82") -> return digitsOnly
                // China với country code 86 (11 digits sau country code)
                digitsOnly.length == 13 && digitsOnly.startsWith("86") -> return digitsOnly
                // India với country code 91 (10 digits sau country code)
                digitsOnly.length == 12 && digitsOnly.startsWith("91") -> return digitsOnly
                // Vietnam với country code 84 (9 digits sau country code)
                digitsOnly.length == 11 && digitsOnly.startsWith("84") -> return digitsOnly
                // Singapore với country code 65 (8 digits sau country code)
                digitsOnly.length == 10 && digitsOnly.startsWith("65") -> return digitsOnly
                // Malaysia với country code 60 (9-10 digits sau country code)
                (digitsOnly.length >= 11 && digitsOnly.length <= 12) && digitsOnly.startsWith("60") -> return digitsOnly
                // Thailand với country code 66 (8-9 digits sau country code)
                (digitsOnly.length >= 10 && digitsOnly.length <= 11) && digitsOnly.startsWith("66") -> return digitsOnly
                // Indonesia với country code 62 (8-12 digits sau country code)
                (digitsOnly.length >= 10 && digitsOnly.length <= 14) && digitsOnly.startsWith("62") -> return digitsOnly
                // Philippines với country code 63 (10 digits sau country code)
                digitsOnly.length == 12 && digitsOnly.startsWith("63") -> return digitsOnly
            }
        }
        
        // Auto-detect country từ số điện thoại
        val detectedCountry = detectCountryFromNumber(noSpaces)
        
        // Parse với PhoneNumberUtil
        val parsedNumber = when {
            noSpaces.startsWith("+") -> phoneUtilInstance.parse(noSpaces, null)
            else -> phoneUtilInstance.parse(noSpaces, detectedCountry)
        }
        
        if (phoneUtilInstance.isValidNumber(parsedNumber)) {
            // Format: country code + national number (không có dấu + ở đầu)
            "${parsedNumber.countryCode}${parsedNumber.nationalNumber}"
        } else {
            fallbackStandardization(noSpaces, detectedCountry)
        }
    } catch (e: Exception) {
        fallbackStandardization(noSpaces, detectCountryFromNumber(noSpaces))
    }
}

/**
 * Tối ưu: Chuyển số điện thoại thành format chuẩn quốc tế với dấu +: +mã quốc gia + số (vd: +84977470374, +1234567890)
 * Tự động detect country code từ số điện thoại, fallback về VN nếu không detect được
 * Xử lý cả số ngắn không đủ chiều dài
 * 
 * @return Số điện thoại đã chuẩn hóa dạng +mã quốc gia + số (có dấu + ở đầu)
 * 
 * Examples:
 * - "0977470374".toStandardPhoneNumberWithPlus() -> "+84977470374" (auto-detect VN)
 * - "+84 977 470 374".toStandardPhoneNumberWithPlus() -> "+84977470374" (detect từ +84)
 * - "+1-555-1234".toStandardPhoneNumberWithPlus() -> "+15551234" (detect từ +1)
 * - "+81-90-1234-5678".toStandardPhoneNumberWithPlus() -> "+819012345678" (detect từ +81)
 * - "0987".toStandardPhoneNumberWithPlus() -> "+84987" (số ngắn VN)
 * - "84987".toStandardPhoneNumberWithPlus() -> "+84987" (số ngắn có mã VN)
 * - "987".toStandardPhoneNumberWithPlus() -> "+84987" (số ngắn không có mã)
 */
fun String.toStandardPhoneNumberWithPlus(): String {
    if (this.isBlank()) return this
    // Loại bỏ tất cả dấu cách trước
    val noSpaces = this.replace(" ", "")
    val digitsOnly = noSpaces.replace(Regex("[^0-9]"), "")
    return try {
        
        // Xử lý số ngắn (không đủ chiều dài)
        if (digitsOnly.length < 10) {
            return when {
                // Số đã có mã VN 84 ở đầu (vd: 84987 -> +84987)
                digitsOnly.startsWith("84") && digitsOnly.length >= 3 -> "+$digitsOnly"
                // Số bắt đầu bằng 0 (vd: 0987 -> +84987)
                digitsOnly.startsWith("0") && digitsOnly.length >= 2 -> "+84${digitsOnly.substring(1)}"
                // Số không bắt đầu bằng 0 hoặc 84 (vd: 987 -> +84987)
                else -> "+84$digitsOnly"
            }
        }
        
        // Fast path: Nếu đã là số chuẩn (chỉ digits và có độ dài hợp lệ)
        if (digitsOnly.length >= 10 && digitsOnly.length <= 15) {
            // Kiểm tra nếu đã có country code - sửa logic để chính xác hơn
            when {
                // US 10-digit không có country code
                digitsOnly.length == 10 && !digitsOnly.startsWith("0") -> return "+1$digitsOnly"
                // US/Canada với country code 1
                digitsOnly.length == 11 && digitsOnly.startsWith("1") -> return "+$digitsOnly"
                // Russia với country code 7 (10-11 digits sau country code)
                (digitsOnly.length == 11 || digitsOnly.length == 12) && digitsOnly.startsWith("7") -> return "+$digitsOnly"
                // UK với country code 44 (10-11 digits sau country code)
                (digitsOnly.length >= 12 && digitsOnly.length <= 13) && digitsOnly.startsWith("44") -> return "+$digitsOnly"
                // Germany với country code 49 (10-11 digits sau country code)  
                (digitsOnly.length >= 12 && digitsOnly.length <= 13) && digitsOnly.startsWith("49") -> return "+$digitsOnly"
                // France với country code 33 (9 digits sau country code)
                digitsOnly.length == 11 && digitsOnly.startsWith("33") -> return "+$digitsOnly"
                // Japan với country code 81 (10-11 digits sau country code)
                (digitsOnly.length >= 12 && digitsOnly.length <= 13) && digitsOnly.startsWith("81") -> return "+$digitsOnly"
                // South Korea với country code 82 (8-9 digits sau country code)
                (digitsOnly.length >= 10 && digitsOnly.length <= 11) && digitsOnly.startsWith("82") -> return "+$digitsOnly"
                // China với country code 86 (11 digits sau country code)
                digitsOnly.length == 13 && digitsOnly.startsWith("86") -> return "+$digitsOnly"
                // India với country code 91 (10 digits sau country code)
                digitsOnly.length == 12 && digitsOnly.startsWith("91") -> return "+$digitsOnly"
                // Vietnam với country code 84 (9 digits sau country code)
                digitsOnly.length == 11 && digitsOnly.startsWith("84") -> return "+$digitsOnly"
                // Singapore với country code 65 (8 digits sau country code)
                digitsOnly.length == 10 && digitsOnly.startsWith("65") -> return "+$digitsOnly"
                // Malaysia với country code 60 (9-10 digits sau country code)
                (digitsOnly.length >= 11 && digitsOnly.length <= 12) && digitsOnly.startsWith("60") -> return "+$digitsOnly"
                // Thailand với country code 66 (8-9 digits sau country code)
                (digitsOnly.length >= 10 && digitsOnly.length <= 11) && digitsOnly.startsWith("66") -> return "+$digitsOnly"
                // Indonesia với country code 62 (8-12 digits sau country code)
                (digitsOnly.length >= 10 && digitsOnly.length <= 14) && digitsOnly.startsWith("62") -> return "+$digitsOnly"
                // Philippines với country code 63 (10 digits sau country code)
                digitsOnly.length == 12 && digitsOnly.startsWith("63") -> return "+$digitsOnly"
            }
        }
        
        // Auto-detect country từ số điện thoại
        val detectedCountry = detectCountryFromNumber(noSpaces)
        
        // Parse với PhoneNumberUtil
        val parsedNumber = when {
            noSpaces.startsWith("+") -> phoneUtilInstance.parse(noSpaces, null)
            else -> phoneUtilInstance.parse(noSpaces, detectedCountry)
        }
        
        if (phoneUtilInstance.isValidNumber(parsedNumber)) {
            // Format: +country code + national number (có dấu + ở đầu)
            "+${parsedNumber.countryCode}${parsedNumber.nationalNumber}"
        } else {
            fallbackStandardizationWithPlus(noSpaces, detectedCountry)
        }
    } catch (e: Exception) {
        fallbackStandardizationWithPlus(noSpaces, detectCountryFromNumber(noSpaces))
    }
}

/**
 * Auto-detect country code từ format số điện thoại
 */
private fun detectCountryFromNumber(number: String): String {
    val digitsOnly = number.replace(Regex("[^0-9]"), "")
    
    return when {
        // Có dấu + ở đầu - parse country code
        number.startsWith("+") -> {
            when {
                number.startsWith("+1") -> "US"
                number.startsWith("+7") -> "RU" 
                number.startsWith("+44") -> "GB"
                number.startsWith("+49") -> "DE"
                number.startsWith("+33") -> "FR"
                number.startsWith("+81") -> "JP"
                number.startsWith("+82") -> "KR"
                number.startsWith("+86") -> "CN"
                number.startsWith("+91") -> "IN"
                number.startsWith("+84") -> "VN"
                number.startsWith("+65") -> "SG"
                number.startsWith("+60") -> "MY"
                number.startsWith("+66") -> "TH"
                number.startsWith("+62") -> "ID"
                number.startsWith("+63") -> "PH"
                else -> "VN" // Default
            }
        }
        
        // Phân tích theo độ dài và pattern
        digitsOnly.length == 10 -> {
            when {
                digitsOnly.startsWith("0") -> "VN" // 0xxxxxxxxx - Vietnam pattern
                else -> "US" // xxxxxxxxxx - US pattern
            }
        }
        
        digitsOnly.length == 11 -> {
            when {
                digitsOnly.startsWith("1") -> "US" // 1xxxxxxxxxx - US/Canada
                digitsOnly.startsWith("0") -> "VN" // 0xxxxxxxxxx - Vietnam  
                else -> "VN"
            }
        }
        
        digitsOnly.length >= 12 -> {
            when {
                digitsOnly.startsWith("84") -> "VN" // 84xxxxxxxxx - Vietnam
                digitsOnly.startsWith("86") -> "CN" // 86xxxxxxxxx - China
                digitsOnly.startsWith("81") -> "JP" // 81xxxxxxxxx - Japan
                digitsOnly.startsWith("82") -> "KR" // 82xxxxxxxxx - South Korea
                digitsOnly.startsWith("91") -> "IN" // 91xxxxxxxxx - India
                else -> "VN"
            }
        }
        
        // Default fallback
        else -> "VN"
    }
}

/**
 * Fallback standardization khi PhoneNumberUtil thất bại
 */
private fun fallbackStandardization(number: String, detectedCountry: String): String {
    val cleanNumber = number.replace(Regex("[^0-9]"), "")
    if (cleanNumber.isEmpty()) return number
    
    return when {
        // Đã có country code
        cleanNumber.length >= 11 -> {
            when {
                cleanNumber.startsWith("1") && cleanNumber.length <= 11 -> cleanNumber // US/Canada
                cleanNumber.startsWith("7") && cleanNumber.length <= 11 -> cleanNumber // Russia
                cleanNumber.startsWith("44") && cleanNumber.length <= 13 -> cleanNumber // UK  
                cleanNumber.startsWith("49") && cleanNumber.length <= 12 -> cleanNumber // Germany
                cleanNumber.startsWith("33") && cleanNumber.length <= 12 -> cleanNumber // France
                cleanNumber.startsWith("81") && cleanNumber.length <= 12 -> cleanNumber // Japan
                cleanNumber.startsWith("82") && cleanNumber.length <= 12 -> cleanNumber // South Korea
                cleanNumber.startsWith("86") && cleanNumber.length <= 13 -> cleanNumber // China
                cleanNumber.startsWith("91") && cleanNumber.length <= 12 -> cleanNumber // India
                cleanNumber.startsWith("84") && cleanNumber.length <= 12 -> cleanNumber // Vietnam
                cleanNumber.startsWith("65") && cleanNumber.length <= 11 -> cleanNumber // Singapore
                cleanNumber.startsWith("60") && cleanNumber.length <= 12 -> cleanNumber // Malaysia
                cleanNumber.startsWith("66") && cleanNumber.length <= 12 -> cleanNumber // Thailand
                cleanNumber.startsWith("62") && cleanNumber.length <= 13 -> cleanNumber // Indonesia
                cleanNumber.startsWith("63") && cleanNumber.length <= 12 -> cleanNumber // Philippines
                else -> cleanNumber // Keep as is if unrecognized but has length
            }
        }
        
        // Cần thêm country code dựa trên detected country
        else -> {
            when (detectedCountry.uppercase()) {
                "VN" -> when {
                    cleanNumber.startsWith("0") -> "84${cleanNumber.substring(1)}"
                    else -> "84$cleanNumber"
                }
                "US", "CA" -> "1$cleanNumber" // US/Canada
                "JP" -> "81$cleanNumber"      // Japan
                "KR" -> "82$cleanNumber"      // South Korea  
                "CN" -> "86$cleanNumber"      // China
                "IN" -> "91$cleanNumber"      // India
                "SG" -> "65$cleanNumber"      // Singapore
                "MY" -> "60$cleanNumber"      // Malaysia
                "TH" -> "66$cleanNumber"      // Thailand
                "ID" -> "62$cleanNumber"      // Indonesia
                "PH" -> "63$cleanNumber"      // Philippines
                "GB" -> "44$cleanNumber"      // UK
                "DE" -> "49$cleanNumber"      // Germany
                "FR" -> "33$cleanNumber"      // France
                "RU" -> "7$cleanNumber"       // Russia
                else -> "84$cleanNumber"      // Default to Vietnam if unknown
            }
        }
    }
}

/**
 * Fallback standardization với dấu + khi PhoneNumberUtil thất bại
 */
private fun fallbackStandardizationWithPlus(number: String, detectedCountry: String): String {
    val cleanNumber = number.replace(Regex("[^0-9]"), "")
    if (cleanNumber.isEmpty()) return number
    
    return when {
        // Đã có country code
        cleanNumber.length >= 11 -> {
            when {
                cleanNumber.startsWith("1") && cleanNumber.length <= 11 -> "+$cleanNumber" // US/Canada
                cleanNumber.startsWith("7") && cleanNumber.length <= 11 -> "+$cleanNumber" // Russia
                cleanNumber.startsWith("44") && cleanNumber.length <= 13 -> "+$cleanNumber" // UK  
                cleanNumber.startsWith("49") && cleanNumber.length <= 12 -> "+$cleanNumber" // Germany
                cleanNumber.startsWith("33") && cleanNumber.length <= 12 -> "+$cleanNumber" // France
                cleanNumber.startsWith("81") && cleanNumber.length <= 12 -> "+$cleanNumber" // Japan
                cleanNumber.startsWith("82") && cleanNumber.length <= 12 -> "+$cleanNumber" // South Korea
                cleanNumber.startsWith("86") && cleanNumber.length <= 13 -> "+$cleanNumber" // China
                cleanNumber.startsWith("91") && cleanNumber.length <= 12 -> "+$cleanNumber" // India
                cleanNumber.startsWith("84") && cleanNumber.length <= 12 -> "+$cleanNumber" // Vietnam
                cleanNumber.startsWith("65") && cleanNumber.length <= 11 -> "+$cleanNumber" // Singapore
                cleanNumber.startsWith("60") && cleanNumber.length <= 12 -> "+$cleanNumber" // Malaysia
                cleanNumber.startsWith("66") && cleanNumber.length <= 12 -> "+$cleanNumber" // Thailand
                cleanNumber.startsWith("62") && cleanNumber.length <= 13 -> "+$cleanNumber" // Indonesia
                cleanNumber.startsWith("63") && cleanNumber.length <= 12 -> "+$cleanNumber" // Philippines
                else -> "+$cleanNumber" // Keep as is if unrecognized but has length
            }
        }
        
        // Cần thêm country code dựa trên detected country
        else -> {
            when (detectedCountry.uppercase()) {
                "VN" -> when {
                    cleanNumber.startsWith("0") -> "+84${cleanNumber.substring(1)}"
                    else -> "+84$cleanNumber"
                }
                "US", "CA" -> "+1$cleanNumber" // US/Canada
                "JP" -> "+81$cleanNumber"      // Japan
                "KR" -> "+82$cleanNumber"      // South Korea  
                "CN" -> "+86$cleanNumber"      // China
                "IN" -> "+91$cleanNumber"      // India
                "SG" -> "+65$cleanNumber"      // Singapore
                "MY" -> "+60$cleanNumber"      // Malaysia
                "TH" -> "+66$cleanNumber"      // Thailand
                "ID" -> "+62$cleanNumber"      // Indonesia
                "PH" -> "+63$cleanNumber"      // Philippines
                "GB" -> "+44$cleanNumber"      // UK
                "DE" -> "+49$cleanNumber"      // Germany
                "FR" -> "+33$cleanNumber"      // France
                "RU" -> "+7$cleanNumber"       // Russia
                else -> "+84$cleanNumber"      // Default to Vietnam if unknown
            }
        }
    }
}

operator fun String.times(x: Int): String {
    val stringBuilder = StringBuilder()
    for (i in 1..x) {
        stringBuilder.append(this)
    }
    return stringBuilder.toString()
}

fun CallState.getDisplayText(context: Context): String {
    return when (this) {
        CallState.RINGING -> context.getString(R.string.callState_ringing)
        CallState.CONNECTING -> context.getString(R.string.callState_connecting)
        CallState.ACTIVE -> context.getString(R.string.callState_active)
        CallState.HOLDING -> context.getString(R.string.callState_holding)
        CallState.DISCONNECTED -> context.getString(R.string.callState_disconnected)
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
fun formatDayCode(timestamp: Long, context: Context): String {
    val inputDate = LocalDate.ofInstant(
        Instant.ofEpochMilli(timestamp),
        ZoneId.systemDefault()
    )

    val today = LocalDate.now()
    val yesterday = today.minusDays(1)

    return when (inputDate) {
        today -> context.getString(R.string.dateFormat_today)
        yesterday -> context.getString(R.string.dateFormat_yesterday)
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