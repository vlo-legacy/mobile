package com.f19.callscreening.extensions

import android.content.Context
import com.f19.callscreening.database.ContactsDatabase
import com.f19.callscreening.helpers.ContactsHelper
import com.f19.callscreening.helpers.DEFAULT_MIMETYPE
import com.f19.callscreening.helpers.PERMISSION_READ_CONTACTS
import com.f19.callscreening.helpers.PERMISSION_WRITE_CONTACTS
import com.f19.callscreening.helpers.SMT_PRIVATE
import com.f19.callscreening.interfaces.ContactsDao
import com.f19.callscreening.interfaces.GroupsDao
import com.f19.callscreening.model.contacts.Contact
import com.f19.callscreening.model.contacts.ContactSource
import com.f19.callscreening.model.contacts.Organization

val Context.contactsDB: ContactsDao get() = ContactsDatabase.getInstance(applicationContext).ContactsDao()
val Context.groupsDB: GroupsDao get() = ContactsDatabase.getInstance(applicationContext).GroupsDao()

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