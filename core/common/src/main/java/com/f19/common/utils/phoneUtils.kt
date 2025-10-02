package com.f19.common.utils

import android.content.Context
import android.icu.util.ULocale
import android.os.Build
import android.telephony.TelephonyManager
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

object PhoneUtil {
    private val phoneNumberUtil = PhoneNumberUtil.getInstance()

//    fun formatPhoneToE164(phoneNumber: String, regionCode: String? = null): String {
//        return try {
//            val region = regionCode ?: Locale.getDefault().country
//            val parsedNumber = if (phoneNumber.startsWith("+")) {
//                phoneNumberUtil.parse(phoneNumber, null)
//            } else {
//                phoneNumberUtil.parse(phoneNumber, region)
//            }
//
//            phoneNumberUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.E164)
//        } catch (e: NumberParseException) {
//           phoneNumber
//        }
//    }

    fun formatPhoneToLocal(phoneNumber: String, regionCode: String): String? {
        return try {
            val parsedNumber = phoneNumberUtil.parse(phoneNumber, regionCode)
            if (phoneNumberUtil.isValidNumber(parsedNumber)) {
                phoneNumberUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.NATIONAL)
            } else {
                null
            }
        } catch (e: NumberParseException) {
            null
        }
    }

    fun getCountryNameFromPhone(phone: String, defaultRegion: String = "VN"): String? {
        return try {
            val numberProto = phoneNumberUtil.parse(phone, defaultRegion)
            if (phoneNumberUtil.isValidNumber(numberProto)) {
                val regionCode = phoneNumberUtil.getRegionCodeForNumber(numberProto) // ví dụ: "VN"
                regionCode?.let { Locale("", it).displayCountry } // trả về "Vietnam"
            } else {
                null
            }
        } catch (e: NumberParseException) {
            null
        }
    }

    fun checkPhoneValid(phoneNumber: String, regionCode: String? = null): Boolean {
        return try {
            val parsedNumber = phoneNumberUtil.parse(phoneNumber, regionCode)
            phoneNumberUtil.isValidNumber(parsedNumber)
        } catch (e: NumberParseException) {
            false
        }
    }
}