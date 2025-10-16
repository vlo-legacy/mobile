package com.f19.common.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract.PhoneLookup
import android.provider.Telephony
import androidx.core.content.ContextCompat

/**
 * Utility function để lấy tên danh bạ từ số điện thoại
 * @param context Android context
 * @param phoneNumber Số điện thoại cần tìm tên
 * @return Tên danh bạ hoặc null nếu không tìm thấy
 */
object ContactUtils{

    fun hasContactPermission(context: Context): Boolean {
        val hasReadPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        val hasWritePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        return hasReadPermission && hasWritePermission
    }

    fun isDefaultDialerApp(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)
            roleManager?.isRoleHeld(android.app.role.RoleManager.ROLE_DIALER) ?: false
        } else {
            val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
            defaultSmsPackage == context.packageName
        }
    }

    fun getContactNameFromPhoneNumber(context: Context, phoneNumber: String): String? {
        return try {
            val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
            val projection = arrayOf(PhoneLookup.DISPLAY_NAME)

            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(PhoneLookup.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        val name = cursor.getString(nameIndex)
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
}
