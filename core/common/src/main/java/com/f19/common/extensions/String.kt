package com.f19.common.extensions

import com.f19.common.utils.PhoneUtil
import com.f19.common.utils.normalizePhoneNumber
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

//fun String.toNationalPhoneNumber(): String {
//    if (this.isBlank()) {
//        return this
//    }
//
//    val country = Locale.getDefault().country
//    val localPhoneNumber = PhoneUtil.formatPhoneToLocal(this, country) ?: this
//    return localPhoneNumber.normalizePhoneNumber()
//}
