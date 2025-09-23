package com.f19.common.utils

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

object PhoneUtil {
    private val phoneNumberUtil = PhoneNumberUtil.getInstance()

    fun formatPhoneToE164(phoneNumber: String, regionCode: String): String? {
        return try {
            val parsedNumber = phoneNumberUtil.parse(phoneNumber, regionCode)
            if (phoneNumberUtil.isValidNumber(parsedNumber)) {
                phoneNumberUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.E164)
            } else {
                null
            }
        } catch (e: NumberParseException) {
            null
        }
    }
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
        val phoneUtil = PhoneNumberUtil.getInstance()
        return try {
            val numberProto = phoneUtil.parse(phone, defaultRegion)
            val regionCode = phoneUtil.getRegionCodeForNumber(numberProto) // ví dụ: "VN"
            regionCode?.let { Locale("", it).displayCountry } // trả về "Vietnam"
        } catch (e: NumberParseException) {
            null
        }
    }

}