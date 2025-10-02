package com.f19.call.extensions

import android.content.Context
import com.f19.call.database.ContactsDatabase
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.DEFAULT_MIMETYPE
import com.f19.call.helpers.PERMISSION_READ_CONTACTS
import com.f19.call.helpers.PERMISSION_WRITE_CONTACTS
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.interfaces.ContactsDao
import com.f19.call.interfaces.GroupsDao
import com.f19.call.model.contacts.Contact
import com.f19.call.model.contacts.ContactSource
import com.f19.call.model.contacts.Organization
import com.f19.local.dao.BlockContactOffDAO
import com.f19.local.dao.BlockContactOffDatabase
import com.f19.local.dao.BlockByCountryDAO
import com.f19.local.dao.BlockByCountryDatabase
import com.f19.local.dao.BlockBySerialDAO
import com.f19.local.dao.BlockBySerialDatabase
import com.f19.local.dao.ContactVloBlockDAO
import com.f19.local.dao.ContactVloBlockDatabase
import com.f19.local.dao.FavoriteContactDAO
import com.f19.local.dao.FavoriteContactDatabase
import com.f19.local.dao.ApiPhoneCacheDAO
import com.f19.local.dao.ApiPhoneCacheDatabase
import com.f19.local.dao.BlockContactBasicDAO
import com.f19.local.dao.BlockContactBasicDatabase
import com.f19.local.dao.BlockContactMaxDAO
import com.f19.local.dao.BlockContactMaxDatabase
import com.f19.local.dao.ProfileDao
import com.f19.local.dao.ProfileDatabase
import com.f19.local.dao.UserSettingDAO
import com.f19.local.dao.UserSettingDatabase

val Context.contactsDB: ContactsDao get() = ContactsDatabase.getInstance(applicationContext).ContactsDao()
val Context.groupsDB: GroupsDao get() = ContactsDatabase.getInstance(applicationContext).GroupsDao()
//usersetting
val Context.userDb:UserSettingDAO get() =UserSettingDatabase.getInstance(applicationContext,getSharedPrefs()).userSettingDao()
//db danh sách số chặn mode off của vlo
val Context.blockContactOffDB: BlockContactOffDAO get() = BlockContactOffDatabase.getInstance(applicationContext,getSharedPrefs()).BlockContactOffDAO()
//db danh sách số chặn mode basic của vlo
val Context.blockContactBasicDB: BlockContactBasicDAO get() = BlockContactBasicDatabase.getInstance(applicationContext,getSharedPrefs()).BlockContactBasicDAO()
//db danh sách số chặn mode max của vlo
val Context.blockContactMaxDB: BlockContactMaxDAO get() = BlockContactMaxDatabase.getInstance(applicationContext,getSharedPrefs()).BlockContactMaxDAO()
//db số chặn user tự thêm
val Context.contactVloBlockDB: ContactVloBlockDAO get() = ContactVloBlockDatabase.getInstance(applicationContext,getSharedPrefs()).contactVloBlockDAO()
//db chặn theo seri vs chặn vs đầu số, đuôi số, có chứa kí tự
val Context.blockBySerialDB: BlockBySerialDAO get() = BlockBySerialDatabase.getInstance(applicationContext,getSharedPrefs()).blockBySerialDAO()
// db chặn quốc gia
val Context.blockByCountryDB: BlockByCountryDAO get() = BlockByCountryDatabase.getInstance(applicationContext,getSharedPrefs()).blockByCountryDAO()
// db so yeu thich
val Context.favouriteLocalDB: FavoriteContactDAO get() = FavoriteContactDatabase.getInstance(applicationContext,getSharedPrefs()).favoriteContactDAO()
// db cache data từ API
val Context.apiPhoneCacheDB: ApiPhoneCacheDAO get() = ApiPhoneCacheDatabase.getInstance(applicationContext,getSharedPrefs()).apiPhoneCacheDAO()
// db Profile data
val Context.profileDB: ProfileDao get() = ProfileDatabase.getInstance(applicationContext,getSharedPrefs()).profileDao()
// db UserSettingVlo
val Context.userSettingVlo: UserSettingDAO get() = UserSettingDatabase.getInstance(applicationContext,getSharedPrefs()).userSettingDao()
fun Context.getAllContactSources(): ArrayList<ContactSource> {
    val sources = ContactsHelper(this).getDeviceContactSources()
    sources.add(getPrivateContactSource())
    return sources.toMutableList() as ArrayList<ContactSource>
}

fun Context.getEmptyContact(): Contact {
    val originalContactSource = if (hasContactPermissions()) baseConfig.lastUsedContactSource else SMT_PRIVATE
    val organization = Organization("", "")
    return Contact(
        0, "", "", "", "", "", "", "", ArrayList(), ArrayList(), ArrayList(), ArrayList(), originalContactSource, 0, 0, "",
        null, "", ArrayList(), organization, ArrayList(), ArrayList(), DEFAULT_MIMETYPE, null
    )
}

fun Context.hasContactPermissions() = hasPermission(PERMISSION_READ_CONTACTS) && hasPermission(PERMISSION_WRITE_CONTACTS)

fun Context.getPrivateContactSource() = ContactSource(SMT_PRIVATE, SMT_PRIVATE, "Phone storage (not visible by other apps)")

fun Context.getVisibleContactSources(): ArrayList<String> {
    val sources = getAllContactSources()
    val ignoredContactSources = baseConfig.ignoredContactSources
    return ArrayList(sources).filter { !ignoredContactSources.contains(it.getFullIdentifier()) }
        .map { it.name }.toMutableList() as ArrayList<String>
}