package com.f19.common.utils

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup

/**
 * Utility function để lấy tên danh bạ từ số điện thoại
 * @param context Android context
 * @param phoneNumber Số điện thoại cần tìm tên
 * @return Tên danh bạ hoặc null nếu không tìm thấy
 */
fun getContactNameFromPhoneNumber(context: Context, phoneNumber: String): String? {
    return try {
        val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
        val projection = arrayOf(PhoneLookup.DISPLAY_NAME)
        
        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(PhoneLookup.DISPLAY_NAME)
                if (nameIndex >= 0) {
                    val name = cursor.getString(nameIndex)
                    // Chỉ trả về tên nếu khác với số điện thoại
                    if (name != null && name != phoneNumber) {
                        return name
                    }
                }
            }
        }
        null
    } catch (e: Exception) {
        android.util.Log.e("ContactUtils", "Error getting contact name: ${e.message}")
        null
    }
} 