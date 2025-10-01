package com.f19.call.helpers

import android.content.Context
import com.f19.call.extensions.getSharedPrefs
import kotlin.apply
import java.util.Locale


open class BaseConfig(val context: Context) {
    protected val prefs = context.getSharedPrefs()

    companion object {
        fun newInstance(context: Context) = BaseConfig(context)
    }

    var speedDial: String
        get() = prefs.getString(SPEED_DIAL, "")!!
        set(speedDial) = prefs.edit().putString(SPEED_DIAL, speedDial).apply()

    var formatPhoneNumbers: Boolean
        get() = prefs.getBoolean(FORMAT_PHONE_NUMBERS, true)
        set(formatPhoneNumbers) = prefs.edit().putBoolean(FORMAT_PHONE_NUMBERS, formatPhoneNumbers).apply()

    var showOnlyContactsWithNumbers: Boolean
        get() = prefs.getBoolean(SHOW_ONLY_CONTACTS_WITH_NUMBERS, false)
        set(showOnlyContactsWithNumbers) = prefs.edit().putBoolean(SHOW_ONLY_CONTACTS_WITH_NUMBERS, showOnlyContactsWithNumbers).apply()

    var wasLocalAccountInitialized: Boolean
        get() = prefs.getBoolean(WAS_LOCAL_ACCOUNT_INITIALIZED, false)
        set(wasLocalAccountInitialized) = prefs.edit().putBoolean(WAS_LOCAL_ACCOUNT_INITIALIZED, wasLocalAccountInitialized).apply()

    var ignoredContactSources: HashSet<String>
        get() = prefs.getStringSet(IGNORED_CONTACT_SOURCES, hashSetOf(".")) as HashSet
        set(ignoreContactSources) = prefs.edit().remove(IGNORED_CONTACT_SOURCES).putStringSet(IGNORED_CONTACT_SOURCES, ignoreContactSources).apply()

    var mergeDuplicateContacts: Boolean
        get() = prefs.getBoolean(MERGE_DUPLICATE_CONTACTS, true)
        set(mergeDuplicateContacts) = prefs.edit().putBoolean(MERGE_DUPLICATE_CONTACTS, mergeDuplicateContacts).apply()

    var sorting: Int
        get() = prefs.getInt(SORT_ORDER, 1)
        set(sorting) = prefs.edit().putInt(SORT_ORDER, sorting).apply()

    var startNameWithSurname: Boolean
        get() = prefs.getBoolean(START_NAME_WITH_SURNAME, false)
        set(startNameWithSurname) = prefs.edit().putBoolean(START_NAME_WITH_SURNAME, startNameWithSurname).apply()

    var lastUsedContactSource: String
        get() = prefs.getString(LAST_USED_CONTACT_SOURCE, "")!!
        set(lastUsedContactSource) = prefs.edit().putString(LAST_USED_CONTACT_SOURCE, lastUsedContactSource).apply()

    var blockUnknownNumbers: Boolean
        get() = prefs.getBoolean(BLOCK_UNKNOWN_NUMBERS, false)
        set(blockUnknownNumbers) = prefs.edit().putBoolean(BLOCK_UNKNOWN_NUMBERS, blockUnknownNumbers).apply()

    var blockHiddenNumbers: Boolean
        get() = prefs.getBoolean(BLOCK_HIDDEN_NUMBERS, false)
        set(blockHiddenNumbers) = prefs.edit().putBoolean(BLOCK_HIDDEN_NUMBERS, blockHiddenNumbers).apply()

    var useMainSIM: String?
        get() = prefs.getString(USE_MAIN_SIM,  null)
        set(useMainSIM) = prefs.edit().putString(USE_MAIN_SIM, useMainSIM).apply()

    var isImportDone: Boolean
        get() = prefs.getBoolean(KEY_IMPORT_DONE, false)
        set(isImportDone) = prefs.edit().putBoolean(KEY_IMPORT_DONE, isImportDone).apply()

    var lastImportTime: Long
        get() = prefs.getLong(KEY_LAST_IMPORT_TIME, 0L)
        set(lastImportTime) = prefs.edit().putLong(KEY_LAST_IMPORT_TIME, lastImportTime).apply()

    var userCountryVlo: String?
        get() = prefs.getString(USER_COUNTRY_VLO,  null)
        set(userCountryVlo) = prefs.edit().putString(USER_COUNTRY_VLO, userCountryVlo).apply()

    var blockStatusVlo: String?
        get() = prefs.getString(BLOCK_STATUS_VLO,  null)
        set(blockStatusVlo) = prefs.edit().putString(BLOCK_STATUS_VLO, blockStatusVlo).apply()

    var isBlockUnknownNumbersVlo: Boolean
        get() = prefs.getBoolean(BLOCK_UNKNOWN_NUMBERS_VLO, false)
        set(isBlockUnknownNumbersVlo) = prefs.edit().putBoolean(BLOCK_UNKNOWN_NUMBERS_VLO, isBlockUnknownNumbersVlo).apply()

    var isBlockForeignNumbersVlo: Boolean
        get() = prefs.getBoolean(BLOCK_FOREIGN_NUMBERS_VLO, false)
        set(isBlockForeignNumbersVlo) = prefs.edit().putBoolean(BLOCK_FOREIGN_NUMBERS_VLO, isBlockForeignNumbersVlo).apply()

    var isFirstTimeSetupFavoriteContactsComplete: Boolean
        get() = prefs.getBoolean(FIRST_TIME_SETUP_FAVORITE_CONTACTS_COMPLETE, false)
        set(isFirstTimeSetupFavoriteContactsComplete) = prefs.edit().putBoolean(FIRST_TIME_SETUP_FAVORITE_CONTACTS_COMPLETE, isFirstTimeSetupFavoriteContactsComplete).apply()

    var isFirstTimeSetupBlockContactsComplete: Boolean
        get() = prefs.getBoolean(FIRST_TIME_SETUP_BLOCK_CONTACTS_COMPLETE, false)
        set(isFirstTimeSetupBlockContactsComplete) = prefs.edit().putBoolean(FIRST_TIME_SETUP_BLOCK_CONTACTS_COMPLETE, isFirstTimeSetupBlockContactsComplete).apply()

    var hasSyncedContactsBefore: Boolean
        get() = prefs.getBoolean(HAS_SYNCED_CONTACTS_BEFORE, false)
        set(hasSyncedContactsBefore) = prefs.edit().putBoolean(HAS_SYNCED_CONTACTS_BEFORE, hasSyncedContactsBefore).apply()

    var lastAppAccessTime: Long
        get() = prefs.getLong(LAST_APP_ACCESS_TIME, 0L)
        set(lastAppAccessTime) = prefs.edit().putLong(LAST_APP_ACCESS_TIME, lastAppAccessTime).apply()

    var hasSyncedCallLogBefore: Boolean
        get() = prefs.getBoolean(HAS_SYNCED_CALL_LOG_BEFORE, false)
        set(hasSyncedCallLogBefore) = prefs.edit().putBoolean(HAS_SYNCED_CALL_LOG_BEFORE, hasSyncedCallLogBefore).apply()

    var userSetLanguage: String?
        get() = prefs.getString(USER_SET_LANGUAGE, Locale.getDefault().language)
        set(userSetLanguage) = prefs.edit().putString(USER_SET_LANGUAGE, userSetLanguage).apply()
}