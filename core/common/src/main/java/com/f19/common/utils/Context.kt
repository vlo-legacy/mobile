package com.f19.common.utils

import android.content.Context
import android.telephony.TelephonyManager
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

fun Context.formatPhoneToE164(phoneNumber: String, regionCode: String? = null): String {
    return try {
        val phoneNumberUtil = PhoneNumberUtil.getInstance()
        val region = regionCode ?: getDefaultRegionCode()
        val parsedNumber = if (phoneNumber.startsWith("+")) {
            phoneNumberUtil.parse(phoneNumber, null)
        } else {
            phoneNumberUtil.parse(phoneNumber, region)
        }

        phoneNumberUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.E164)
    } catch (e: NumberParseException) {
        phoneNumber
    }
}

private fun Context.getDefaultRegionCode(): String {
    // Thử lấy từ TelephonyManager trước (SIM và Network)
    return try {
        val telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        
        // Ưu tiên 1: Lấy từ SIM (chính xác nhất)
        val simCountryIso = telephonyManager?.simCountryIso
        if (!simCountryIso.isNullOrEmpty()) {
            return simCountryIso.uppercase()
        }
        
        // Ưu tiên 2: Lấy từ mạng di động
        val networkCountryIso = telephonyManager?.networkCountryIso
        if (!networkCountryIso.isNullOrEmpty()) {
            return networkCountryIso.uppercase()
        }
        
        // Ưu tiên 3: Lấy từ Locale
        val localeCountry = Locale.getDefault().country
        if (localeCountry.isNotEmpty()) {
            return localeCountry
        }
        
        // Fallback cuối cùng
        "VN"
        
    } catch (e: SecurityException) {
        // Không có quyền READ_PHONE_STATE, thử Locale
        val localeCountry = Locale.getDefault().country
        if (localeCountry.isNotEmpty()) {
            localeCountry
        } else {
            "VN"
        }
    } catch (e: Exception) {
        // Lỗi khác, thử Locale
        val localeCountry = Locale.getDefault().country
        if (localeCountry.isNotEmpty()) {
            localeCountry
        } else {
            "VN"
        }
    }
}