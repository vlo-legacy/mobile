package com.f19.common.utils

import com.f19.common.logging.AppLogger
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

//import android.net.Uri
//import android.provider.ContactsContract.PhoneLookup
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.remember
//import androidx.compose.ui.platform.LocalContext
//
//@Composable
//fun getContactNameFromPhoneNumber(phoneNumber: String): String? {
//    val context = LocalContext.current
//    return remember(phoneNumber) {
//        try {
//            // Cache contact names để tránh query database nhiều lần
//            val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
//            val projection = arrayOf(PhoneLookup.DISPLAY_NAME)
//
//            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
//                if (cursor.moveToFirst()) {
//                    val nameIndex = cursor.getColumnIndex(PhoneLookup.DISPLAY_NAME)
//                    if (nameIndex >= 0) {
//                        val name = cursor.getString(nameIndex)
//                        // Chỉ trả về tên nếu khác với số điện thoại
//                        if (name != null && name != phoneNumber) {
//                            return@remember name
//                        }
//                    }
//                }
//            }
//            null
//        } catch (e: Exception) {
//            android.util.Log.e("MessageScreen", "Error getting contact name: ${e.message}")
//            null
//        }
//    }
//}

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