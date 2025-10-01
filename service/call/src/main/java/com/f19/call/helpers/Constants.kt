package com.f19.call.helpers

import android.os.Build
import android.os.Looper
import android.provider.ContactsContract
import androidx.annotation.ChecksSdkIntAtLeast
import com.f19.call.model.contacts.LocalContact
import com.f19.call.extensions.times

//
const val REQUEST_CODE_SET_DEFAULT_DIALER = 1007
const val REMEMBER_SIM_PREFIX = "remember_sim_"

//
const val DEFAULT_MIMETYPE = ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE

// shared preferences
const val PREFS_KEY = "Prefs"
const val SPEED_DIAL = "speed_dial"
const val FORMAT_PHONE_NUMBERS = "format_phone_numbers"
const val WAS_LOCAL_ACCOUNT_INITIALIZED = "was_local_account_initialized"
const val IGNORED_CONTACT_SOURCES = "ignored_contact_sources_2"
const val MERGE_DUPLICATE_CONTACTS = "merge_duplicate_contacts"
const val START_NAME_WITH_SURNAME = "start_name_with_surname"
const val LAST_USED_CONTACT_SOURCE = "last_used_contact_source"
const val ALWAYS_SHOW_FULLSCREEN = "always_show_fullscreen"
const val DISABLE_PROXIMITY_SENSOR = "disable_proximity_sensor"
const val GROUP_SUBSEQUENT_CALLS = "group_subsequent_calls"
const val BLOCK_UNKNOWN_NUMBERS = "block_unknown_numbers"
const val BLOCK_HIDDEN_NUMBERS = "block_hidden_numbers"
const val USE_MAIN_SIM = "use_main_sim"
const val KEY_IMPORT_DONE = "import_done"
const val KEY_LAST_IMPORT_TIME = "last_import_time"
const val FIRST_TIME_SETUP_FAVORITE_CONTACTS_COMPLETE = "first_time_setup_favorite_contacts_complete"
const val FIRST_TIME_SETUP_BLOCK_CONTACTS_COMPLETE = "first_time_setup_block_contacts_complete"
const val HAS_SYNCED_CONTACTS_BEFORE="has_synced_contacts_before"
const val LAST_APP_ACCESS_TIME="last_app_access_time"
const val HAS_SYNCED_CALL_LOG_BEFORE="has_synced_call_log_before"

// Advanced blocking cache keys
const val USER_COUNTRY_VLO = "user_country_vlo"
const val BLOCK_STATUS_VLO = "block_status_vlo"
const val BLOCK_UNKNOWN_NUMBERS_VLO = "block_unknown_numbers_vlo"
const val BLOCK_FOREIGN_NUMBERS_VLO = "block_foreign_numbers_vlo"

const val USER_SET_LANGUAGE = "user_set_language"

// apps with special handling
const val TELEGRAM_PACKAGE = "org.telegram.messenger"
const val SIGNAL_PACKAGE = "org.thoughtcrime.securesms"
const val WHATSAPP_PACKAGE = "com.whatsapp"
const val VIBER_PACKAGE = "com.viber.voip"
const val THREEMA_PACKAGE = "ch.threema.app"

fun isOnMainThread() = Looper.myLooper() == Looper.getMainLooper()

fun ensureBackgroundThread(callback: () -> Unit) {
    if (isOnMainThread()) {
        Thread {
            callback()
        }.start()
    } else {
        callback()
    }
}

const val HOUR_MINUTES = 60
const val DAY_MINUTES = 24 * HOUR_MINUTES
const val WEEK_MINUTES = DAY_MINUTES * 7
const val MONTH_MINUTES = DAY_MINUTES * 30
const val YEAR_MINUTES = DAY_MINUTES * 365

const val MINUTE_SECONDS = 60
const val HOUR_SECONDS = HOUR_MINUTES * 60
const val DAY_SECONDS = DAY_MINUTES * 60
const val WEEK_SECONDS = WEEK_MINUTES * 60
const val MONTH_SECONDS = MONTH_MINUTES * 60
const val YEAR_SECONDS = YEAR_MINUTES * 60

// permissions
const val PERMISSION_READ_STORAGE = 1
const val PERMISSION_WRITE_STORAGE = 2
const val PERMISSION_CAMERA = 3
const val PERMISSION_RECORD_AUDIO = 4
const val PERMISSION_READ_CONTACTS = 5
const val PERMISSION_WRITE_CONTACTS = 6
const val PERMISSION_READ_CALENDAR = 7
const val PERMISSION_WRITE_CALENDAR = 8
const val PERMISSION_CALL_PHONE = 9
const val PERMISSION_READ_CALL_LOG = 10
const val PERMISSION_WRITE_CALL_LOG = 11
const val PERMISSION_GET_ACCOUNTS = 12
const val PERMISSION_READ_SMS = 13
const val PERMISSION_SEND_SMS = 14
const val PERMISSION_READ_PHONE_STATE = 15
const val PERMISSION_MEDIA_LOCATION = 16
const val PERMISSION_POST_NOTIFICATIONS = 17
const val PERMISSION_READ_MEDIA_IMAGES = 18
const val PERMISSION_READ_MEDIA_VIDEO = 19
const val PERMISSION_READ_MEDIA_AUDIO = 20
const val PERMISSION_ACCESS_COARSE_LOCATION = 21
const val PERMISSION_ACCESS_FINE_LOCATION = 22
const val PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED = 23
const val PERMISSION_READ_SYNC_SETTINGS = 24


//sort
const val SORT_BY_FIRST_NAME = 128
const val SORT_BY_MIDDLE_NAME = 256
const val SORT_BY_SURNAME = 512
const val SORT_DESCENDING = 1024
const val SORT_BY_FULL_NAME = 65536

const val SMT_PRIVATE =
    "smt_private"

const val SHOW_ONLY_CONTACTS_WITH_NUMBERS = "show_only_contacts_with_numbers"

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.N)
fun isNougatPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.N_MR1)
fun isNougatMR1Plus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.O)
fun isOreoPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.O_MR1)
fun isOreoMr1Plus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.P)
fun isPiePlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.Q)
fun isQPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.R)
fun isRPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
fun isSPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

const val FIRST_CONTACT_ID = 1000000
const val FIRST_GROUP_ID = 10000L

fun getEmptyLocalContact() = LocalContact(
    0,
    "",
    "",
    "",
    "",
    "",
    "",
    null,
    "",
    ArrayList(),
    ArrayList(),
    ArrayList(),
    0,
    ArrayList(),
    "",
    ArrayList(),
    "",
    "",
    ArrayList(),
    ArrayList(),
    null
)

// sorting
const val SORT_ORDER = "sort_order"

private const val PATH = "mobi.vlo.callerid.action."//dinh danh path den man call
const val ACCEPT_CALL = PATH + "accept_call"
const val DECLINE_CALL = PATH + "decline_call"
const val DIALPAD_TONE_LENGTH_MS = 150L // The length of DTMF tones in milliseconds

val letterBackgroundColors = arrayListOf(
    0xCCD32F2F,
    0xCCC2185B,
    0xCC1976D2,
    0xCC0288D1,
    0xCC0097A7,
    0xCC00796B,
    0xCC388E3C,
    0xCC689F38,
    0xCCF57C00,
    0xCCE64A19
)

fun getQuestionMarks(size: Int) = ("?," * size).trimEnd(',')

//type off call
const val UNKNOWN = "0"
const val NORMAL = "1"
const val WARNING = "2"
const val SPAM = "3"
const val SCAM = "4"
const val ADVERTISING = "5"

/**
 * Chuyển đổi số thành String type of call tương ứng
 * @param typeNumber Số type (0-5)
 * @return String type of call hoặc "UNKNOWN" nếu không hợp lệ
 */
fun getCallTypeString(typeNumber: String): String {
    return when (typeNumber) {
        "0" -> "UNKNOWN"
        "1" -> "NORMAL"
        "2" -> "WARNING"
        "3" -> "SPAM"
        "4" -> "SCAM"
        "5" -> "ADVERTISING"
        else -> "UNKNOWN"
    }
}

fun getCallTypeStringV2(typeNumber: String): String {
    return when (typeNumber) {
        "UNKNOWN"->"0"
        "NORMAL"->"1"
        "WARNING"->"2"
        "SPAM"->"3"
        "SCAM"->"4"
        "ADVERTISING"->"5"
        else -> "UNKNOWN"
    }
}

fun getPhoneTypeString(typeNumber: String): String {
    return when (typeNumber) {
        "0" -> "PERSONAL"
        "1" -> "BUSINESS"
        "2" -> "UNKNOWN"
        "3" -> "HOTLINES"
        else -> "UNKNOWN"
    }
}

fun getPhoneTypeStringV2(typeString: String): String {
    return when (typeString) {
        "PERSONAL" ->"0"
        "BUSINESS" ->"1"
        "UNKNOWN" ->"2"
        "HOTLINES" ->"3"
        else -> "2"
    }
}

/**
 * Chuyển đổi String type thành số tương ứng
 * @param typeString String type of call
 * @return Số type (0-5) hoặc 0 nếu không hợp lệ
 */
fun getCallTypeNumber(typeString: String): Int {
    return when (typeString) {
        UNKNOWN -> 0
        NORMAL -> 1
        WARNING -> 2
        SPAM -> 3
        SCAM -> 4
        ADVERTISING -> 5
        else -> 0
    }
}

