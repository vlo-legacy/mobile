package com.f19.call.extensions

//import com.f19.call.handler.INTENT_COMMAND
//import com.f19.call.model.SIMInfo
import android.Manifest
import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.app.Activity
import android.app.Dialog
import android.app.KeyguardManager
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Context.KEYGUARD_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.BlockedNumberContract.BlockedNumbers
import android.provider.CallLog
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.PhoneNumberUtils
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.loader.content.CursorLoader
import com.f19.call.handler.ImportSpamForegroundService
import com.f19.call.helpers.BaseConfig
import com.f19.call.helpers.Config
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.PERMISSION_ACCESS_COARSE_LOCATION
import com.f19.call.helpers.PERMISSION_ACCESS_FINE_LOCATION
import com.f19.call.helpers.PERMISSION_CALL_PHONE
import com.f19.call.helpers.PERMISSION_CAMERA
import com.f19.call.helpers.PERMISSION_GET_ACCOUNTS
import com.f19.call.helpers.PERMISSION_MEDIA_LOCATION
import com.f19.call.helpers.PERMISSION_POST_NOTIFICATIONS
import com.f19.call.helpers.PERMISSION_READ_CALENDAR
import com.f19.call.helpers.PERMISSION_READ_CALL_LOG
import com.f19.call.helpers.PERMISSION_READ_CONTACTS
import com.f19.call.helpers.PERMISSION_READ_MEDIA_AUDIO
import com.f19.call.helpers.PERMISSION_READ_MEDIA_IMAGES
import com.f19.call.helpers.PERMISSION_READ_MEDIA_VIDEO
import com.f19.call.helpers.PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED
import com.f19.call.helpers.PERMISSION_READ_PHONE_STATE
import com.f19.call.helpers.PERMISSION_READ_SMS
import com.f19.call.helpers.PERMISSION_READ_STORAGE
import com.f19.call.helpers.PERMISSION_READ_SYNC_SETTINGS
import com.f19.call.helpers.PERMISSION_RECORD_AUDIO
import com.f19.call.helpers.PERMISSION_SEND_SMS
import com.f19.call.helpers.PERMISSION_WRITE_CALENDAR
import com.f19.call.helpers.PERMISSION_WRITE_CALL_LOG
import com.f19.call.helpers.PERMISSION_WRITE_CONTACTS
import com.f19.call.helpers.PERMISSION_WRITE_STORAGE
import com.f19.call.helpers.PREFS_KEY
import com.f19.call.helpers.isNougatPlus
import com.f19.call.helpers.isQPlus
import com.f19.call.model.BlockedNumber
import com.f19.call.model.ContactInfo
import com.f19.call.model.SIMAccount
import com.f19.common.utils.formatPhoneToE164
import com.f19.local.mapper.toModel
import com.f19.model.SIMInfo
import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

//import com.f19.callscreening.helpers.Config

val Context.config: Config get() = Config.newInstance(applicationContext)

fun Context.getSharedPrefs() = getSharedPreferences(PREFS_KEY, Context.MODE_PRIVATE)

val Context.audioManager: AudioManager get() = getSystemService(Context.AUDIO_SERVICE) as AudioManager

val Context.powerManager: PowerManager get() = getSystemService(Context.POWER_SERVICE) as PowerManager

val Context.notificationManager: NotificationManager get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

val Context.telecomManager: TelecomManager get() = getSystemService(Context.TELECOM_SERVICE) as TelecomManager

val Context.subManager: SubscriptionManager get() = getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager

fun Context.isPhoneInContacts(phoneNumber: String): Boolean {
    // Kiểm tra quyền READ_CONTACTS trước khi truy cập Contacts Provider
    if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) 
        != PackageManager.PERMISSION_GRANTED) {
        Log.w("SpamHelper", "Không có quyền READ_CONTACTS để kiểm tra số ${formatPhoneToE164(phoneNumber)}")
        return false
    }
    
    val uri = Uri.withAppendedPath(
        ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
        Uri.encode(phoneNumber)
    )
    Log.d("SpamHelper", "Số ${formatPhoneToE164(phoneNumber)}")

    val projection = arrayOf(ContactsContract.PhoneLookup._ID)
    contentResolver.query(uri, projection, null, null, null).use { cursor ->
        return cursor != null && cursor.moveToFirst()
    }
}




/**
 * Lấy thông tin chi tiết của số điện thoại trong danh bạ
 * @param phoneNumber Số điện thoại cần kiểm tra
 * @return ContactInfo nếu số điện thoại có trong danh bạ, null nếu không tìm thấy
 */

fun Context.getContactInfo(phoneNumber: String): ContactInfo? {
    val uri = Uri.withAppendedPath(
        ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
        Uri.encode(formatPhoneToE164(phoneNumber))
    )
    val projection = arrayOf(
        ContactsContract.PhoneLookup._ID,
        ContactsContract.PhoneLookup.DISPLAY_NAME,
        ContactsContract.PhoneLookup.NUMBER,
        ContactsContract.PhoneLookup.PHOTO_URI,
        ContactsContract.PhoneLookup.STARRED
    )

    contentResolver.query(uri, projection, null, null, null).use { cursor ->
        if (cursor != null && cursor.moveToFirst()) {
            val contactId = cursor.getLong(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup._ID))

            val firstName = getContactFirstName(contactId)
            val lastName = getContactLastName(contactId)
            val countryCode = getContactCountryCode(contactId, phoneNumber)
            val profileImageUri = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.PHOTO_URI))

            return ContactInfo(
                id = contactId,
                name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.DISPLAY_NAME)) ?: "",
                phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.NUMBER)) ?: phoneNumber,
                photoUri = profileImageUri,
                starred = cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.STARRED)) == 1,
                firstName = firstName,
                lastName = lastName,
                countryCode = countryCode,
            )
        }
        return null
    }
}

/**
 * Lấy firstName của contact
 */
private fun Context.getContactFirstName(contactId: Long): String? {
    val uri = ContactsContract.Data.CONTENT_URI
    val projection = arrayOf(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME)
    val selection = "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?"
    val selectionArgs = arrayOf(contactId.toString(), ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)

    contentResolver.query(uri, projection, selection, selectionArgs, null).use { cursor ->
        if (cursor != null && cursor.moveToFirst()) {
            return cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME))
        }
    }
    return null
}

/**
 * Lấy lastName của contact
 */
private fun Context.getContactLastName(contactId: Long): String? {
    val uri = ContactsContract.Data.CONTENT_URI
    val projection = arrayOf(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME)
    val selection = "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?"
    val selectionArgs = arrayOf(contactId.toString(), ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)

    contentResolver.query(uri, projection, selection, selectionArgs, null).use { cursor ->
        if (cursor != null && cursor.moveToFirst()) {
            return cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME))
        }
    }
    return null
}

/**
 * Lấy country code từ số điện thoại hoặc từ contact data
 */
private fun Context.getContactCountryCode(contactId: Long, phoneNumber: String): String? {
    // Thử lấy country code từ số điện thoại trước
    val phoneUtil = PhoneNumberUtil.getInstance()
    try {
        val phoneNumberProto = phoneUtil.parse(phoneNumber, "VN")
        val countryCode = "+${phoneNumberProto.countryCode}"
        return countryCode
    } catch (e: NumberParseException) {
        // Nếu không parse được, thử lấy từ contact data
        val uri = ContactsContract.Data.CONTENT_URI
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val selection = "${ContactsContract.Data.RAW_CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?"
        val selectionArgs = arrayOf(contactId.toString(), ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)

        contentResolver.query(uri, projection, selection, selectionArgs, null).use { cursor ->
            if (cursor != null && cursor.moveToFirst()) {
                val fullNumber = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                try {
                    val phoneNumberProto = phoneUtil.parse(fullNumber, "VN")
                    return "+${phoneNumberProto.countryCode}"
                } catch (e: NumberParseException) {
                    // Fallback: thử đoán country code từ số điện thoại
                    return getCountryCodeFromNumber(phoneNumber)
                }
            }
        }
    }
    return getCountryCodeFromNumber(phoneNumber)
}

/**
 * Helper function để đoán country code từ số điện thoại
 */
private fun getCountryCodeFromNumber(phoneNumber: String): String {
    return when {
        phoneNumber.startsWith("+84") || phoneNumber.startsWith("84") -> "+84"
        phoneNumber.startsWith("+1") || phoneNumber.startsWith("1") -> "+1"
        phoneNumber.startsWith("+44") || phoneNumber.startsWith("44") -> "+44"
        phoneNumber.startsWith("+33") || phoneNumber.startsWith("33") -> "+33"
        phoneNumber.startsWith("+49") || phoneNumber.startsWith("49") -> "+49"
        phoneNumber.startsWith("+39") || phoneNumber.startsWith("39") -> "+39"
        phoneNumber.startsWith("+34") || phoneNumber.startsWith("34") -> "+34"
        phoneNumber.startsWith("+81") || phoneNumber.startsWith("81") -> "+81"
        phoneNumber.startsWith("+86") || phoneNumber.startsWith("86") -> "+86"
        phoneNumber.startsWith("+91") || phoneNumber.startsWith("91") -> "+91"
        phoneNumber.startsWith("+61") || phoneNumber.startsWith("61") -> "+61"
        phoneNumber.startsWith("+55") || phoneNumber.startsWith("55") -> "+55"
        phoneNumber.startsWith("+7") || phoneNumber.startsWith("7") -> "+7"
        phoneNumber.startsWith("+82") || phoneNumber.startsWith("82") -> "+82"
        phoneNumber.startsWith("+52") || phoneNumber.startsWith("52") -> "+52"
        phoneNumber.startsWith("+31") || phoneNumber.startsWith("31") -> "+31"
        phoneNumber.startsWith("+46") || phoneNumber.startsWith("46") -> "+46"
        phoneNumber.startsWith("+41") || phoneNumber.startsWith("41") -> "+41"
        phoneNumber.startsWith("+32") || phoneNumber.startsWith("32") -> "+32"
        phoneNumber.startsWith("+47") || phoneNumber.startsWith("47") -> "+47"
        phoneNumber.startsWith("+45") || phoneNumber.startsWith("45") -> "+45"
        phoneNumber.startsWith("+48") || phoneNumber.startsWith("48") -> "+48"
        phoneNumber.startsWith("+420") || phoneNumber.startsWith("420") -> "+420"
        phoneNumber.startsWith("+36") || phoneNumber.startsWith("36") -> "+36"
        phoneNumber.startsWith("+30") || phoneNumber.startsWith("30") -> "+30"
        phoneNumber.startsWith("+351") || phoneNumber.startsWith("351") -> "+351"
        phoneNumber.startsWith("+353") || phoneNumber.startsWith("353") -> "+353"
        phoneNumber.startsWith("+358") || phoneNumber.startsWith("358") -> "+358"
        phoneNumber.startsWith("+372") || phoneNumber.startsWith("372") -> "+372"
        phoneNumber.startsWith("+371") || phoneNumber.startsWith("371") -> "+371"
        phoneNumber.startsWith("+370") || phoneNumber.startsWith("370") -> "+370"
        phoneNumber.startsWith("+421") || phoneNumber.startsWith("421") -> "+421"
        phoneNumber.startsWith("+386") || phoneNumber.startsWith("386") -> "+386"
        phoneNumber.startsWith("+385") || phoneNumber.startsWith("385") -> "+385"
        phoneNumber.startsWith("+387") || phoneNumber.startsWith("387") -> "+387"
        phoneNumber.startsWith("+389") || phoneNumber.startsWith("389") -> "+389"
        phoneNumber.startsWith("+380") || phoneNumber.startsWith("380") -> "+380"
        phoneNumber.startsWith("+375") || phoneNumber.startsWith("375") -> "+375"
        else -> "+84" // Default to Vietnam
    }
}

fun Context.getMyContactsCursor(favoritesOnly: Boolean, withPhoneNumbersOnly: Boolean) = try {
    val getFavoritesOnly = if (favoritesOnly) "1" else "0"
    val getWithPhoneNumbersOnly = if (withPhoneNumbersOnly) "1" else "0"
    val args = arrayOf(getFavoritesOnly, getWithPhoneNumbersOnly)
    CursorLoader(
        this,
        MyContactsContentProvider.CONTACTS_CONTENT_URI,
        null,
        null,
        args,
        null
    ).loadInBackground()
} catch (e: Exception) {
    null
}

//
fun Context.hasPermission(permId: Int) = ContextCompat.checkSelfPermission(
    this,
    getPermissionString(permId)
) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
fun Context.areMultipleSIMsAvailable(): Boolean {
    return try {
        telecomManager.callCapablePhoneAccounts.size > 1
    } catch (ignored: Exception) {
        false
    }
}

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
    callback: (cursor: Cursor) -> Unit,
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

fun Context.isNumberBlocked(
    number: String,
    blockedNumbers: ArrayList<BlockedNumber> = getBlockedNumbers(),
): Boolean {
    if (!isNougatPlus()) {
        return false
    }

    val numberToCompare = number.trimToComparableNumber()

    return blockedNumbers.any {
        numberToCompare == it.numberToCompare ||
                numberToCompare == it.number ||
                PhoneNumberUtils.stripSeparators(number) == it.number
    } || isNumberBlockedByPattern(number, blockedNumbers)
}

fun Context.isNumberBlockedByPattern(
    number: String,
    blockedNumbers: ArrayList<BlockedNumber> = getBlockedNumbers(),
): Boolean {
    for (blockedNumber in blockedNumbers) {
        val num = blockedNumber.number
        if (num.isBlockedNumberPattern()) {
            val pattern = num.replace("+", "\\+").replace("*", ".*")
            if (number.matches(pattern.toRegex())) {
                return true
            }
        }
    }
    return false
}

fun Context.isDefaultDialer(): Boolean {
    return if (!packageName.startsWith("com.f19.call") && !packageName.startsWith("mobi.vlo.callerid")) {
        true
    } else if ((packageName.startsWith("com.f19.call") || packageName.startsWith("mobi.vlo.callerid")) && isQPlus()) {
        val roleManager = getSystemService(RoleManager::class.java)
        roleManager!!.isRoleAvailable(RoleManager.ROLE_DIALER) && roleManager.isRoleHeld(RoleManager.ROLE_DIALER)
    } else {
        telecomManager.defaultDialerPackage == packageName
    }
}

fun Context.isDefaultCallScreening(): Boolean {
    return if (!packageName.startsWith("com.f19.call") && !packageName.startsWith("mobi.vlo.callerid")) {
        true
    } else if ((packageName.startsWith("com.f19.call") || packageName.startsWith("mobi.vlo.callerid")) && isQPlus()) {
        val roleManager = getSystemService(RoleManager::class.java)
        roleManager!!.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) && roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    } else {
        // Call Screening chỉ có từ Android Q+, nên trả về false cho Android 9 trở xuống
        false
    }
}

fun Context.hasPhonePermissions(): Boolean {
    val hasReadPhoneState = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.READ_PHONE_STATE
    ) == PackageManager.PERMISSION_GRANTED

    val hasReadPhoneNumbers = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.READ_PHONE_NUMBERS
    ) == PackageManager.PERMISSION_GRANTED

    return hasReadPhoneState && hasReadPhoneNumbers
}

fun Context.hasContactsPermissions(): Boolean {
    val hasReadContacts = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.READ_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED

    val hasWriteContacts = ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.WRITE_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED

    return hasReadContacts && hasWriteContacts
}

@TargetApi(Build.VERSION_CODES.N)
fun Context.getBlockedNumbers(): ArrayList<BlockedNumber> {
    val blockedNumbers = ArrayList<BlockedNumber>()
    if (!isNougatPlus() || !isDefaultDialer()) {
        return blockedNumbers
    }

    val uri = BlockedNumbers.CONTENT_URI
    val projection = arrayOf(
        BlockedNumbers.COLUMN_ID,
        BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
        BlockedNumbers.COLUMN_E164_NUMBER
    )

    queryCursor(uri, projection) { cursor ->
        val id = cursor.getLongValue(BlockedNumbers.COLUMN_ID)
        val number = cursor.getStringValue(BlockedNumbers.COLUMN_ORIGINAL_NUMBER) ?: ""
        val normalizedNumber = cursor.getStringValue(BlockedNumbers.COLUMN_E164_NUMBER) ?: number
        val comparableNumber = normalizedNumber.trimToComparableNumber()
        val blockedNumber = BlockedNumber(id, number, normalizedNumber, comparableNumber)
        blockedNumbers.add(blockedNumber)
    }

    return blockedNumbers
}

@TargetApi(Build.VERSION_CODES.N)
fun Context.addBlockedNumber(number: String): Boolean {
    ContentValues().apply {
        put(BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number)
        if (number.isPhoneNumber()) {
            put(BlockedNumbers.COLUMN_E164_NUMBER, PhoneNumberUtils.normalizeNumber(number))
        }
        try {
            contentResolver.insert(BlockedNumbers.CONTENT_URI, this)
        } catch (e: Exception) {
            showErrorToast(e)
            return false
        }
    }
    return true
}

@TargetApi(Build.VERSION_CODES.N)
fun Context.deleteBlockedNumber(number: String): Boolean {
    val selection = "${BlockedNumbers.COLUMN_ORIGINAL_NUMBER} = ?"
    val selectionArgs = arrayOf(number)

    return if (isNumberBlocked(number)) {
        val deletedRowCount =
            contentResolver.delete(BlockedNumbers.CONTENT_URI, selection, selectionArgs)

        deletedRowCount > 0
    } else {
        true
    }
}

@SuppressLint("MissingPermission")
fun Context.getAvailableSIMCardLabels(): List<SIMAccount> {
    val simAccounts = mutableListOf<SIMAccount>()
    try {
        telecomManager.callCapablePhoneAccounts.forEachIndexed { index, account ->
            val phoneAccount = telecomManager.getPhoneAccount(account)
            var label = phoneAccount.label.toString()
            var address = phoneAccount.address.toString()
            if (address.startsWith("tel:") && address.substringAfter("tel:").isNotEmpty()) {
                address = Uri.decode(address.substringAfter("tel:"))
                label += " ($address)"
            }

            simAccounts.add(
                SIMAccount(
                    id = index + 1,
                    handle = phoneAccount.accountHandle,
                    label = label,
                    phoneNumber = address.substringAfter("tel:"),
                    color = phoneAccount.highlightColor
                )
            )
        }
    } catch (ignored: Exception) {
    }

    return simAccounts
}

fun Context.getAlertDialogBuilder() = MaterialAlertDialogBuilder(this)

//fun Context.setupDialogStuff(
//    view: View,
//    dialog: AlertDialog.Builder,
//    titleId: Int = 0,
//    titleText: String = "",
//    cancelOnTouchOutside: Boolean = true,
//    callback: ((alertDialog: AlertDialog) -> Unit)? = null
//) {
//    if (isDestroyed || isFinishing) {
//        return
//    }
//
//    val textColor = getProperTextColor()
//    val backgroundColor = getProperBackgroundColor()
//    val primaryColor = getProperPrimaryColor()
//    if (view is ViewGroup) {
//        updateTextColors(view)
//    } else if (view is MyTextView) {
//        view.setColors(textColor, primaryColor, backgroundColor)
//    }
//
//    if (dialog is MaterialAlertDialogBuilder) {
//        dialog.create().apply {
//            if (titleId != 0) {
//                setTitle(titleId)
//            } else if (titleText.isNotEmpty()) {
//                setTitle(titleText)
//            }
//
//            setView(view)
//            setCancelable(cancelOnTouchOutside)
//            if (!isFinishing) {
//                show()
//            }
//            getButton(Dialog.BUTTON_POSITIVE)?.setTextColor(primaryColor)
//            getButton(Dialog.BUTTON_NEGATIVE)?.setTextColor(primaryColor)
//            getButton(Dialog.BUTTON_NEUTRAL)?.setTextColor(primaryColor)
//            callback?.invoke(this)
//        }
//    } else {
//        var title: DialogTitleBinding? = null
//        if (titleId != 0 || titleText.isNotEmpty()) {
//            title = DialogTitleBinding.inflate(layoutInflater, null, false)
//            title.dialogTitleTextview.apply {
//                if (titleText.isNotEmpty()) {
//                    text = titleText
//                } else {
//                    setText(titleId)
//                }
//                setTextColor(textColor)
//            }
//        }
//
//        // if we use the same primary and background color, use the text color for dialog confirmation buttons
//        val dialogButtonColor = if (primaryColor == baseConfig.backgroundColor) {
//            textColor
//        } else {
//            primaryColor
//        }
//
//        dialog.create().apply {
//            setView(view)
//            requestWindowFeature(Window.FEATURE_NO_TITLE)
//            setCustomTitle(title?.root)
//            setCanceledOnTouchOutside(cancelOnTouchOutside)
//            if (!isFinishing) {
//                show()
//            }
//            getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(dialogButtonColor)
//            getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(dialogButtonColor)
//            getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(dialogButtonColor)
//
//            val bgDrawable = when {
//                isBlackAndWhiteTheme() -> resources.getDrawable(R.drawable.black_dialog_background, theme)
//                isDynamicTheme() -> resources.getDrawable(R.drawable.dialog_you_background, theme)
//                else -> resources.getColoredDrawableWithColor(R.drawable.dialog_bg, baseConfig.backgroundColor)
//            }
//
//            window?.setBackgroundDrawable(bgDrawable)
//            callback?.invoke(this)
//        }
//    }
//}

@SuppressLint("MissingPermission")
fun Context.getSimInfo(): List<SIMInfo> {
    val simInfos = mutableListOf<SIMInfo>()
    try {

        val subs: List<SubscriptionInfo> =
            subManager.activeSubscriptionInfoList ?: emptyList()

        subs.map { subInfo ->
            val slot = subInfo.simSlotIndex

            simInfos.add(
                SIMInfo(
                    id = slot,
                    label = subInfo.displayName.toString(),
                    phoneNumber = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        subManager.getPhoneNumber(subInfo.subscriptionId)
                    } else {
                        subInfo.number
                    }, color = subInfo.iconTint
                )
            )
        }
    } catch (ignored: Exception) {
    }

    return simInfos
}

fun Context.getRegionAuto(phone: String, defaultRegion: String = "VN"): String? {
    val phoneUtil = PhoneNumberUtil.getInstance()
    val trimmed = phone.trim().replace(" ", "")
    return try {
        // Nếu bắt đầu bằng + hoặc 00 (chuẩn quốc tế), để region "ZZ" cho libphonenumber tự bắt prefix
        val region = if (trimmed.startsWith("+") || trimmed.startsWith("00")) "ZZ" else defaultRegion
        val proto = phoneUtil.parse(trimmed, region)
        phoneUtil.getRegionCodeForNumber(proto)
    } catch (e: NumberParseException) {
        null
    }
}

fun Context.foregroundStartService(command: String) {
    val intent = Intent(this, ImportSpamForegroundService::class.java)
    if (command == "Start") {
//        intent.putExtra(INTENT_COMMAND, command)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    } else if (command == "Exit") {
//        intent.putExtra(INTENT_COMMAND, command)

        stopService(intent)
    }
}

fun Context.shareNativeModel(body: String, title: String? = null) {
    val intent = Intent(Intent.ACTION_SEND)
    intent.setType("text/plain")
    title?.let {
        intent.putExtra(
            Intent.EXTRA_SUBJECT,
            title
        )
    }
    intent.putExtra(Intent.EXTRA_TEXT, body)
    val chooserIntent = Intent.createChooser(intent, "")
    chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(chooserIntent)
}

fun Context.openOnGoogleSearch(queryString: String) {
    val intent = Intent(Intent.ACTION_VIEW)
    intent.data = "https://www.google.com/search?q=$queryString".toUri()
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Context.getLastCallEndTime(): Long? {
    return try {
        val uri = android.provider.CallLog.Calls.CONTENT_URI
        val projection = arrayOf(android.provider.CallLog.Calls.DATE)

        contentResolver.query(
            uri,
            projection,
            null,
            null,
            android.provider.CallLog.Calls.DATE + " DESC"
        )?.use { c ->
            if (c.moveToFirst()) {
                return c.getLong(c.getColumnIndexOrThrow(android.provider.CallLog.Calls.DATE))
            }
        }
        null
    } catch (e: Exception) {
        android.util.Log.e("Context", "Error getting last call end time", e)
        null
    }
}

fun Context.getLastCallType(): Int? {
    return try {
        val uri = android.provider.CallLog.Calls.CONTENT_URI
        val projection = arrayOf(android.provider.CallLog.Calls.TYPE)

        contentResolver.query(
            uri,
            projection,
            null,
            null,
            android.provider.CallLog.Calls.DATE + " DESC"
        )?.use { c ->
            if (c.moveToFirst()) {
                return c.getInt(c.getColumnIndexOrThrow(android.provider.CallLog.Calls.TYPE))
            }
        }
        null
    } catch (e: Exception) {
        android.util.Log.e("Context", "Error getting last call type", e)
        null
    }
}

@RequiresApi(Build.VERSION_CODES.P)
fun Context.getCarrierNameForCall(call: Call): String? {
    val telecom = getSystemService(Context.TELECOM_SERVICE) as TelecomManager
    val phoneAccount = telecom.getPhoneAccount(call.details.accountHandle) ?: return null

    // Cách 1: Lấy label người dùng đặt cho SIM (vd: "SIM 1 – Viettel")
    phoneAccount.label?.toString()?.let { return it }

    // Cách 2: Lấy carrier thực từ TelephonyManager
    val tm = getSystemService(TelephonyManager::class.java)
    val tmForHandle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        tm.createForPhoneAccountHandle(call.details.accountHandle)
    } else tm

    return tmForHandle?.simCarrierIdName?.toString() ?: tmForHandle?.simOperatorName
}

@SuppressLint("MissingPermission")
fun Context.getSimLabelForLastIncomingCall(): String {
    // 1) Kiểm tra quyền
    val hasCallLog = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
    val hasPhoneState = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
    if (!hasCallLog) return "Unknown" // Cần cấp READ_CALL_LOG trước

    // 2) Query CallLog: lấy cuộc gọi đến gần nhất (INCOMING/MISSED/REJECTED/ANSWERED_EXTERNALLY)
    val uri = CallLog.Calls.CONTENT_URI
    val projection = arrayOf(
        CallLog.Calls._ID,
        CallLog.Calls.DATE,
        CallLog.Calls.TYPE,
        CallLog.Calls.NUMBER,
        // các key để xác định SIM:
        CallLog.Calls.PHONE_ACCOUNT_ID,                  // String
        CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME,      // String (flattened ComponentName)
        // Một số máy có cột "subscription_id" (không có hằng số trong SDK cũ),
        // Nếu không tồn tại sẽ bỏ qua khi lấy index.
        "subscription_id"
    )

    val selection = "${CallLog.Calls.TYPE} IN (?, ?, ?, ?)"
    val args = arrayOf(
        CallLog.Calls.INCOMING_TYPE.toString(),
        CallLog.Calls.MISSED_TYPE.toString(),
        CallLog.Calls.REJECTED_TYPE.toString(),
        // với một số máy, answered externally cũng là incoming
        CallLog.Calls.ANSWERED_EXTERNALLY_TYPE.toString()
    )
    val sortOrder = "${CallLog.Calls.DATE} DESC" // không rely LIMIT, chỉ moveToFirst()

    val (subIdFromLog, phoneAccountId, phoneAccountComponent) = contentResolver.query(
        uri, projection, selection, args, sortOrder
    )?.use { c ->
        if (!c.moveToFirst()) return "Unknown"

        // Lấy cột an toàn theo index (có thể -1 nếu không tồn tại)
        val idxSubId = try { c.getColumnIndex("subscription_id") } catch (_: Throwable) { -1 }
        val idxPhoneAccountId = c.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_ID)
        val idxPhoneAccountComp = c.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME)

        val subIdStr = if (idxSubId != -1) c.getString(idxSubId) else null
        val paId = if (idxPhoneAccountId != -1) c.getString(idxPhoneAccountId) else null
        val paComp = if (idxPhoneAccountComp != -1) c.getString(idxPhoneAccountComp) else null
        Triple(subIdStr, paId, paComp)
    } ?: return "Unknown"

    // 3) Thử map qua SubscriptionManager nếu có subId
    if (hasPhoneState && !subIdFromLog.isNullOrBlank()) {
        val subId = subIdFromLog.toIntOrNull()
        if (subId != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            try {
                val sm = getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? android.telephony.SubscriptionManager
                // API hiện đại có getActiveSubscriptionInfo / getAllSubscriptionInfoList
                val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    sm?.getActiveSubscriptionInfo(subId)
                } else {
                    // Fallback: tự duyệt danh sách
                    sm?.activeSubscriptionInfoList?.firstOrNull { it.subscriptionId == subId }
                }
                val label = info?.displayName?.toString()?.takeIf { it.isNotBlank() }
                    ?: info?.carrierName?.toString()
                if (!label.isNullOrBlank()) return label
            } catch (_: SecurityException) {
                // Thiếu READ_PHONE_STATE thì ignore
            } catch (_: Throwable) { /* ignore */ }
        }
    }

    // 4) Thử map qua TelecomManager bằng PhoneAccountHandle (component + id)
    if (!phoneAccountId.isNullOrBlank() && !phoneAccountComponent.isNullOrBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val component = try { ComponentName.unflattenFromString(phoneAccountComponent) } catch (_: Throwable) { null }
        if (component != null) {
            try {
                val tcm = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val handle = PhoneAccountHandle(component, phoneAccountId)
                    val account = tcm?.getPhoneAccount(handle)
                    val label = account?.label?.toString()
                    if (!label.isNullOrBlank()) return label
                }
            } catch (_: Throwable) { /* ignore */ }
        }
    }

    // 5) Thử lấy theo SIM mặc định (phòng khi log không map được)
    try {
        val tcm = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val defHandle = tcm?.getDefaultOutgoingPhoneAccount(android.telecom.PhoneAccount.SCHEME_TEL)
            val defLabel = defHandle?.let { tcm.getPhoneAccount(it)?.label?.toString() }
            if (!defLabel.isNullOrBlank()) return defLabel
        }
    } catch (_: Throwable) { /* ignore */ }

    // 6) Cuối cùng fallback Unknown
    return "Unknown"
}

/**
 * Lấy thông tin SIM từ cuộc gọi gần nhất (có thể là incoming, outgoing, missed, etc.)
 * Trả về tên SIM hoặc "Unknown" nếu không tìm thấy
 */
@SuppressLint("MissingPermission")
fun Context.getSimLabelForLastCall(): String {
    // 1) Kiểm tra quyền
    val hasCallLog = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
    val hasPhoneState = ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
    if (!hasCallLog) return "Unknown" // Cần cấp READ_CALL_LOG trước

    // 2) Query CallLog: lấy cuộc gọi gần nhất (tất cả loại)
    val uri = CallLog.Calls.CONTENT_URI
    val projection = arrayOf(
        CallLog.Calls._ID,
        CallLog.Calls.DATE,
        CallLog.Calls.TYPE,
        CallLog.Calls.NUMBER,
        // các key để xác định SIM:
        CallLog.Calls.PHONE_ACCOUNT_ID,                  // String
        CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME,      // String (flattened ComponentName)
        // Một số máy có cột "subscription_id" (không có hằng số trong SDK cũ),
        // Nếu không tồn tại sẽ bỏ qua khi lấy index.
        "subscription_id"
    )

    val sortOrder = "${CallLog.Calls.DATE} DESC" // Lấy cuộc gọi gần nhất

    val (subIdFromLog, phoneAccountId, phoneAccountComponent) = contentResolver.query(
        uri, projection, null, null, sortOrder
    )?.use { c ->
        if (!c.moveToFirst()) return "Unknown"

        // Lấy cột an toàn theo index (có thể -1 nếu không tồn tại)
        val idxSubId = try { c.getColumnIndex("subscription_id") } catch (_: Throwable) { -1 }
        val idxPhoneAccountId = c.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_ID)
        val idxPhoneAccountComp = c.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME)

        val subIdStr = if (idxSubId != -1) c.getString(idxSubId) else null
        val paId = if (idxPhoneAccountId != -1) c.getString(idxPhoneAccountId) else null
        val paComp = if (idxPhoneAccountComp != -1) c.getString(idxPhoneAccountComp) else null
        Triple(subIdStr, paId, paComp)
    } ?: return "Unknown"

    // 3) Thử map qua SubscriptionManager nếu có subId
    if (hasPhoneState && !subIdFromLog.isNullOrBlank()) {
        val subId = subIdFromLog.toIntOrNull()
        if (subId != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            try {
                val sm = getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? android.telephony.SubscriptionManager
                // API hiện đại có getActiveSubscriptionInfo / getAllSubscriptionInfoList
                val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    sm?.getActiveSubscriptionInfo(subId)
                } else {
                    // Fallback: tự duyệt danh sách
                    sm?.activeSubscriptionInfoList?.firstOrNull { it.subscriptionId == subId }
                }
                val label = info?.displayName?.toString()?.takeIf { it.isNotBlank() }
                    ?: info?.carrierName?.toString()
                if (!label.isNullOrBlank()) return label
            } catch (_: SecurityException) {
                // Thiếu READ_PHONE_STATE thì ignore
            } catch (_: Throwable) { /* ignore */ }
        }
    }

    // 4) Thử map qua TelecomManager bằng PhoneAccountHandle (component + id)
    if (!phoneAccountId.isNullOrBlank() && !phoneAccountComponent.isNullOrBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val component = try { ComponentName.unflattenFromString(phoneAccountComponent) } catch (_: Throwable) { null }
        if (component != null) {
            try {
                val tcm = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val handle = PhoneAccountHandle(component, phoneAccountId)
                    val account = tcm?.getPhoneAccount(handle)
                    val label = account?.label?.toString()
                    if (!label.isNullOrBlank()) return label
                }
            } catch (_: Throwable) { /* ignore */ }
        }
    }

    // 5) Thử lấy theo SIM mặc định (phòng khi log không map được)
    try {
        val tcm = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val defHandle = tcm?.getDefaultOutgoingPhoneAccount(android.telecom.PhoneAccount.SCHEME_TEL)
            val defLabel = defHandle?.let { tcm.getPhoneAccount(it)?.label?.toString() }
            if (!defLabel.isNullOrBlank()) return defLabel
        }
    } catch (_: Throwable) { /* ignore */ }

    // 6) Cuối cùng fallback Unknown
    return "Unknown"
}

fun Context.isScreenLocked(): Boolean {
    val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    return keyguardManager.isKeyguardLocked
}

fun Context.hasReadSmsPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.READ_SMS
    ) == PackageManager.PERMISSION_GRANTED
}

fun Context.isUssdOrMmiCall(phoneNumber: String?): Boolean {
    if (phoneNumber.isNullOrBlank()) return false

    val num = phoneNumber.trim()

    // Loại trừ emergency numbers (110, 113, 115...)
    if (PhoneNumberUtils.isEmergencyNumber(num)) return false

    // Nếu bắt đầu bằng * hoặc # và chỉ chứa *, #, số
    val onlyMmiChars = num.all { it.isDigit() || it == '*' || it == '#' }
    val looksLikeMmi = (num.startsWith("*") || num.startsWith("#")) && onlyMmiChars

    return looksLikeMmi
}

fun Context.getAppVersion(): String {
    return try {
        val packageManager = packageManager
        val packageName = packageName
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
        } else {
            packageManager.getPackageInfo(packageName, 0)
        }
        packageInfo.versionName ?: "1.0.0"
    } catch (e: Exception) {
        "1.0.0"
    }
}