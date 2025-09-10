package com.f19.common.extensions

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
