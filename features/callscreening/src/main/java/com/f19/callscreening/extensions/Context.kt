package com.f19.callscreening.extensions

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.ContactsContract.CommonDataKinds.BaseTypes
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.loader.content.CursorLoader
import com.f19.callscreening.helpers.BaseConfig
import com.f19.callscreening.helpers.Config
import com.f19.callscreening.helpers.MyContactsContentProvider
import com.f19.callscreening.helpers.PERMISSION_ACCESS_COARSE_LOCATION
import com.f19.callscreening.helpers.PERMISSION_ACCESS_FINE_LOCATION
import com.f19.callscreening.helpers.PERMISSION_CALL_PHONE
import com.f19.callscreening.helpers.PERMISSION_CAMERA
import com.f19.callscreening.helpers.PERMISSION_GET_ACCOUNTS
import com.f19.callscreening.helpers.PERMISSION_MEDIA_LOCATION
import com.f19.callscreening.helpers.PERMISSION_POST_NOTIFICATIONS
import com.f19.callscreening.helpers.PERMISSION_READ_CALENDAR
import com.f19.callscreening.helpers.PERMISSION_READ_CALL_LOG
import com.f19.callscreening.helpers.PERMISSION_READ_CONTACTS
import com.f19.callscreening.helpers.PERMISSION_READ_MEDIA_AUDIO
import com.f19.callscreening.helpers.PERMISSION_READ_MEDIA_IMAGES
import com.f19.callscreening.helpers.PERMISSION_READ_MEDIA_VIDEO
import com.f19.callscreening.helpers.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED
import com.f19.callscreening.helpers.PERMISSION_READ_PHONE_STATE
import com.f19.callscreening.helpers.PERMISSION_READ_SMS
import com.f19.callscreening.helpers.PERMISSION_READ_STORAGE
import com.f19.callscreening.helpers.PERMISSION_READ_SYNC_SETTINGS
import com.f19.callscreening.helpers.PERMISSION_RECORD_AUDIO
import com.f19.callscreening.helpers.PERMISSION_SEND_SMS
import com.f19.callscreening.helpers.PERMISSION_WRITE_CALENDAR
import com.f19.callscreening.helpers.PERMISSION_WRITE_CALL_LOG
import com.f19.callscreening.helpers.PERMISSION_WRITE_CONTACTS
import com.f19.callscreening.helpers.PERMISSION_WRITE_STORAGE
import com.f19.callscreening.helpers.PREFS_KEY
import com.f19.callscreening.helpers.isQPlus

//import com.f19.callscreening.helpers.Config

val Context.config: Config get() = Config.newInstance(applicationContext)

fun Context.getSharedPrefs() = getSharedPreferences(PREFS_KEY, Context.MODE_PRIVATE)

val Context.audioManager: AudioManager get() = getSystemService(Context.AUDIO_SERVICE) as AudioManager

val Context.powerManager: PowerManager get() = getSystemService(Context.POWER_SERVICE) as PowerManager

val Context.notificationManager: NotificationManager get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

fun Context.getMyContactsCursor(favoritesOnly: Boolean, withPhoneNumbersOnly: Boolean) = try {
    val getFavoritesOnly = if (favoritesOnly) "1" else "0"
    val getWithPhoneNumbersOnly = if (withPhoneNumbersOnly) "1" else "0"
    val args = arrayOf(getFavoritesOnly, getWithPhoneNumbersOnly)
    CursorLoader(this, MyContactsContentProvider.CONTACTS_CONTENT_URI, null, null, args, null).loadInBackground()
} catch (e: Exception) {
    null
}

//
fun Context.hasPermission(permId: Int) = ContextCompat.checkSelfPermission(this, getPermissionString(permId)) == PackageManager.PERMISSION_GRANTED

val Context.baseConfig: BaseConfig get() = BaseConfig.newInstance(this)
//val Context.sdCardPath: String get() = baseConfig.sdCardPath
//val Context.internalStoragePath: String get() = baseConfig.internalStoragePath
//val Context.otgPath: String get() = baseConfig.OTGPath

fun Context.getPermissionString(id: Int) = when (id) {
    PERMISSION_READ_STORAGE -> Manifest.permission.READ_EXTERNAL_STORAGE
    PERMISSION_WRITE_STORAGE -> Manifest.permission.WRITE_EXTERNAL_STORAGE
    PERMISSION_CAMERA -> Manifest.permission.CAMERA
    PERMISSION_RECORD_AUDIO -> Manifest.permission.RECORD_AUDIO
    PERMISSION_READ_CONTACTS -> Manifest.permission.READ_CONTACTS
    PERMISSION_WRITE_CONTACTS -> Manifest.permission.WRITE_CONTACTS
    PERMISSION_READ_CALENDAR -> Manifest.permission.READ_CALENDAR
    PERMISSION_WRITE_CALENDAR -> Manifest.permission.WRITE_CALENDAR
    PERMISSION_CALL_PHONE -> Manifest.permission.CALL_PHONE
    PERMISSION_READ_CALL_LOG -> Manifest.permission.READ_CALL_LOG
    PERMISSION_WRITE_CALL_LOG -> Manifest.permission.WRITE_CALL_LOG
    PERMISSION_GET_ACCOUNTS -> Manifest.permission.GET_ACCOUNTS
    PERMISSION_READ_SMS -> Manifest.permission.READ_SMS
    PERMISSION_SEND_SMS -> Manifest.permission.SEND_SMS
    PERMISSION_READ_PHONE_STATE -> Manifest.permission.READ_PHONE_STATE
    PERMISSION_MEDIA_LOCATION -> if (isQPlus()) Manifest.permission.ACCESS_MEDIA_LOCATION else ""
    PERMISSION_POST_NOTIFICATIONS -> Manifest.permission.POST_NOTIFICATIONS
    PERMISSION_READ_MEDIA_IMAGES -> Manifest.permission.READ_MEDIA_IMAGES
    PERMISSION_READ_MEDIA_VIDEO -> Manifest.permission.READ_MEDIA_VIDEO
    PERMISSION_READ_MEDIA_AUDIO -> Manifest.permission.READ_MEDIA_AUDIO
    PERMISSION_ACCESS_COARSE_LOCATION -> Manifest.permission.ACCESS_COARSE_LOCATION
    PERMISSION_ACCESS_FINE_LOCATION -> Manifest.permission.ACCESS_FINE_LOCATION
    PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED -> Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    PERMISSION_READ_SYNC_SETTINGS -> Manifest.permission.READ_SYNC_SETTINGS
    else -> ""
}

fun Context.getPhoneNumberTypeText(type: Int, label: String): String {
    return label
//    return if (type == BaseTypes.TYPE_CUSTOM) {
//        label
//    } else {
//        getString(
//            when (type) {
//                Phone.TYPE_MOBILE -> R.string.mobile
//                Phone.TYPE_HOME -> R.string.home
//                Phone.TYPE_WORK -> R.string.work
//                Phone.TYPE_MAIN -> R.string.main_number
//                Phone.TYPE_FAX_WORK -> R.string.work_fax
//                Phone.TYPE_FAX_HOME -> R.string.home_fax
//                Phone.TYPE_PAGER -> R.string.pager
//                else -> R.string.other
//            }
//        )
//    }
}

fun Context.toast(id: Int, length: Int = Toast.LENGTH_SHORT) {
    toast(getString(id), length)
}

fun Context.toast(msg: String, length: Int = Toast.LENGTH_SHORT) {
//    try {
//        if (isOnMainThread()) {
//            doToast(this, msg, length)
//        } else {
//            Handler(Looper.getMainLooper()).post {
//                doToast(this, msg, length)
//            }
//        }
//    } catch (e: Exception) {
//    }
}

fun Context.showErrorToast(msg: String, length: Int = Toast.LENGTH_LONG) {
    toast(String.format("khoatest", msg), length)
}

fun Context.showErrorToast(exception: Exception, length: Int = Toast.LENGTH_LONG) {
    showErrorToast(exception.toString(), length)
}

fun Context.queryCursor(
    uri: Uri,
    projection: Array<String>,
    selection: String? = null,
    selectionArgs: Array<String>? = null,
    sortOrder: String? = null,
    showErrors: Boolean = false,
    callback: (cursor: Cursor) -> Unit
) {
    try {
        val cursor = contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
        cursor?.use {
            if (cursor.moveToFirst()) {
                do {
                    callback(cursor)
                } while (cursor.moveToNext())
            }
        }
    } catch (e: Exception) {
        if (showErrors) {
            showErrorToast(e)
        }
    }
}

