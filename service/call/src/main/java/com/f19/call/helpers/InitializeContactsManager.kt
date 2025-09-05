package com.f19.call.helpers

import android.content.Context
import android.util.Log
import com.f19.call.extensions.baseConfig
import com.f19.call.helpers.ImageHelper.bitmapToBase64
import com.f19.call.model.contacts.Contact
import com.f19.domain.usecase.contact.impl.GetContactsStatusUseCase
import com.f19.domain.usecase.contact.impl.SyncContactsUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.SyncContactsRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InitializeContactsManager(
    private val context: Context,
    private val syncContactsUseCase: SyncContactsUseCase,
    private val getContactsStatusUseCase: GetContactsStatusUseCase,
) {
    fun initializeContactsSync(
        coroutineScope: CoroutineScope,
    ) {
        coroutineScope.launch {
            try {
                val isFirstTime = checkIfFirstTimeContactsSync()

                if (isFirstTime) {
                    // Lần đầu: Đồng bộ toàn bộ danh bạ
                    Log.d("ContactsSync", "First time sync - syncing all contacts")
                    syncAllContactsToServer()
                } else {
                    // Những lần sau: Kiểm tra xem có cần đồng bộ không (sau 7 ngày)
                    val shouldSync = checkIfShouldSyncContacts()
                    if (shouldSync) {
                        Log.d("ContactsSync", "7 days passed - checking for contacts to sync")
                        syncContactsBasedOnStatus()
                    } else {
                        Log.d("ContactsSync", "No need to sync contacts yet")
                    }
                }

                // Cập nhật thời gian truy cập cuối
                updateLastAppAccessTime()

            } catch (e: Exception) {
                Log.e("ContactsSync", "Error in initializeContactsSync", e)
            }
        }
    }

    /**
     * Đồng bộ toàn bộ danh bạ lên server (lần đầu)
     */
    private suspend fun syncAllContactsToServer() {
        try {
            Log.d("ContactsSync", "Starting full contacts sync")

            // Lấy toàn bộ danh bạ từ device
            val allContacts = getAllContactsFromDevice()
            Log.d("ContactsSync", "Found ${allContacts.size} contacts on device")

            if (allContacts.isNotEmpty()) {
                // Chuyển đổi thành SyncContactsRequest
                val syncRequest = createSyncContactsRequest(allContacts)

                // Gọi API đồng bộ
                syncContactsUseCase.execute(syncRequest).onSuccess { response ->
                    Log.d(
                        "ContactsSync",
                        "Successfully synced ${allContacts.size} contacts to server"
                    )

                    // Đánh dấu đã đồng bộ lần đầu
                    markFirstTimeContactsSyncComplete()
                }.onError { ex ->
                    Log.e("ContactsSync", "Failed to sync contacts to server", ex)
                }
            } else {
                Log.d("ContactsSync", "No contacts found on device")
                markFirstTimeContactsSyncComplete()
            }

        } catch (e: Exception) {
            Log.e("ContactsSync", "Error in syncAllContactsToServer", e)
        }
    }

    /**
     * Đồng bộ danh bạ dựa trên status từ server
     */
    private suspend fun syncContactsBasedOnStatus() {
        try {
            Log.d("ContactsSync", "Checking contacts status from server")

            // Lấy danh sách skipUpdateIds từ server
            getContactsStatusUseCase.execute().onSuccess { response ->
                val skipUpdateIds = response.data.skipUpdateIds
                Log.d("ContactsSync", "Server skipUpdateIds: $skipUpdateIds")

                // Lấy toàn bộ danh bạ từ device
                val allContacts = getAllContactsFromDevice()
                Log.d("ContactsSync", "Found ${allContacts.size} contacts on device")

                // Lọc ra các contact cần đồng bộ (không có trong skipUpdateIds)
                val contactsToSync = allContacts.filter { contact ->
                    val contactId = contact.id.toString()
                    !skipUpdateIds.contains(contactId)
                }

                Log.d(
                    "ContactsSync",
                    "Contacts to sync: ${contactsToSync.size} out of ${allContacts.size}"
                )

                if (contactsToSync.isNotEmpty()) {
                    // Chuyển đổi thành SyncContactsRequest
                    val syncRequest = createSyncContactsRequest(contactsToSync)

                    // Gọi API đồng bộ
                    syncContactsUseCase.execute(syncRequest).onSuccess { response ->
                        Log.d(
                            "ContactsSync",
                            "Successfully synced ${contactsToSync.size} contacts to server"
                        )
                    }.onError { ex ->
                        Log.e("ContactsSync", "Failed to sync contacts to server", ex)
                    }
                } else {
                    Log.d("ContactsSync", "No contacts need to be synced")
                }

            }.onError { ex ->
                Log.e("ContactsSync", "Failed to get contacts status from server", ex)
            }

        } catch (e: Exception) {
            Log.e("ContactsSync", "Error in syncContactsBasedOnStatus", e)
        }
    }

    private suspend fun getAllContactsFromDevice(): List<Contact> {
        return withContext(Dispatchers.IO) {
            val contacts = mutableListOf<Contact>()

            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { allContacts ->
                contacts.addAll(allContacts)
            }

            contacts
        }
    }


    private suspend fun markFirstTimeContactsSyncComplete() {
        try {
            context.baseConfig.hasSyncedContactsBefore=true
            Log.d("ContactsSync", "First time contacts sync completed and marked")
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error marking first time contacts sync complete", e)
        }
    }

    private suspend fun checkIfFirstTimeContactsSync(): Boolean {
        return try {
            !context.baseConfig.hasSyncedContactsBefore
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error checking first time contacts sync", e)
            true
        }
    }

    private suspend fun updateLastAppAccessTime() {
        try {
            context.baseConfig.lastAppAccessTime = System.currentTimeMillis()
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error updating last app access time", e)
        }
    }

    private suspend fun checkIfShouldSyncContacts(): Boolean {
        return try {
            val lastAccessTime = context.baseConfig.lastAppAccessTime
            val currentTime = System.currentTimeMillis()
            val sevenDaysInMillis = 7 * 24 * 60 * 60 * 1000L

            (currentTime - lastAccessTime) >= sevenDaysInMillis
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error checking if should sync contacts", e)
            true
        }
    }

    private fun createSyncContactsRequest(contacts: List<Contact>): SyncContactsRequest {
        val contactSyncDataList = contacts.map { contact ->
            com.f19.model.request.ContactSyncData(
                contactId = contact.id.toString(),
                primaryPhone = contact.phoneNumbers.firstOrNull()?.value,
                namePrefix = contact.prefix,
                firstName = contact.firstName,
                phoneticFirstName = null,
                middleName = contact.middleName,
                phoneticMiddleName = null,
                lastName = contact.surname,
                phoneticLastName = null,
                nameSuffix = contact.suffix,
                nickname = contact.nickname,
                fileAs = contact.name,
                givenName = null,
                company = contact.organization.company,
                department = contact.organization.jobPosition,
                title = null,
                birthday = contact.birthdays.firstOrNull(),
                nonGregorianBirthday = null,
                website = contact.websites.firstOrNull(),
                notes = contact.notes,
                photoData = if (contact.photoUri.isNotEmpty()) {
                    com.f19.model.request.PhotoData(
                        filename = contact.photoUri + ".bmp",
                        data = bitmapToBase64(contact.photoUri, context) ?: ""
                    )
                } else null,
                labels = null,
                phoneNumbers = if (contact.phoneNumbers.isNotEmpty()) {
                    contact.phoneNumbers.map { phoneNumber ->
                        com.f19.model.request.PhoneNumber(
                            label = phoneNumber.label,
                            number = phoneNumber.value
                        )
                    }
                } else null,
                emails = if (contact.emails.isNotEmpty()) {
                    contact.emails.map { email ->
                        com.f19.model.request.Email(
                            label = email.label,
                            value = email.value
                        )
                    }
                } else null,
                addresses = if (contact.addresses.isNotEmpty()) {
                    contact.addresses.map { address ->
                        com.f19.model.request.Address(
                            detail = address.value,
                            street = address.street,
                            city = address.city,
                            region = address.region,
                            postalCode = address.postcode,
                            country = address.country
                        )
                    }
                } else null,
                relatedPersons = null,
                relatedPersonsNumber = null,
                customFields = null,
                socialProfiles = null,
                instantMessages = null,
                dates = null,
                blocked = false,
                favorite = contact.starred == 1,
                organization = false
            )
        }

        return SyncContactsRequest(contacts = contactSyncDataList)
    }
}