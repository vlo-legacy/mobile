package com.f19.common.extensions

import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

/**
 * Lấy ký tự đầu tiên của chuỗi và viết hoa nó
 * @return Ký tự đầu tiên đã viết hoa, hoặc chuỗi rỗng nếu chuỗi gốc rỗng
 */
fun String.getFirstCharacterCapitalized(): String {
    return if (this.isNotEmpty()) {
        this.first().uppercaseChar().toString()
    } else {
        ""
    }
}

fun String.toNationalPhoneNumber():String {
    // Kiểm tra chuỗi rỗng hoặc null
    if (this.isBlank()) {
        return this
    }
    
    return try {
        val phoneUtil = PhoneNumberUtil.getInstance()
        val country = Locale.getDefault().country

        val parsedNumber = phoneUtil.parse(this, country)

        if (phoneUtil.isValidNumber(parsedNumber)) {
            val national = phoneUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.NATIONAL)
            return (national.replace(Regex("[\\s().-]"), ""))
        }
        this
    } catch (e: Exception) {
        // Nếu không thể parse được số điện thoại, trả về chuỗi gốc
        this
    }
}
