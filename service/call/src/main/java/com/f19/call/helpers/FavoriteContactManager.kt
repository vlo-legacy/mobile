package com.f19.call.helpers

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import androidx.core.content.ContextCompat
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.ImageHelper.bitmapToBase64
import com.f19.call.model.contacts.Contact
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.CreateMultipleFavoriteContactsUseCase
import com.f19.domain.usecase.contact.impl.GetFavoriteContactsUseCase
import com.f19.domain.usecase.contact.impl.RemoveFavoriteContactUseCase
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.model.ContactLocal
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateContactRequest
import com.f19.model.request.PhotoData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoriteContactManager (
    private val context: Context,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val createMultipleFavoriteContactsUseCase: CreateMultipleFavoriteContactsUseCase?,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase?,
    private val removeFavoriteContactUseCase: RemoveFavoriteContactUseCase,
) {

    suspend fun isPhoneInFavorite(phone: String): Boolean{
        return favoriteContactLocalRepository.isPhoneNumberInFavorites(phone.toStandardPhoneNumberWithPlus());
    }

    /**
     * Khởi tạo favorite contacts theo logic:
     * - Lần đầu: Lưu FavoriteContact vào DB local, check server có data không, nếu không có thì đồng bộ lên server
     * - Những lần sau: Lấy FavoriteContact từ local DB để đọc
     */
    fun initializeFavoriteContacts(
        coroutineScope: CoroutineScope,
    ){
        coroutineScope.launch {
            try {
                val isFirstTime = !context.baseConfig.isFirstTimeSetupFavoriteContactsComplete
                if (isFirstTime) {
                    // Lần đầu tiên: Lấy từ device, lưu vào DB local, check server và đồng bộ nếu cần
                    Log.d("FavoriteContacts", "First time setup - loading from device contacts")
                    loadFavoriteContactsFromDeviceAndSyncToServer()
                }
                else {
                    // Những lần sau: Chỉ lấy từ local DB để đọc
                    Log.d("FavoriteContacts", "Subsequent setup - loading from local DB")
                    loadFavoriteContactsFromLocalDB()
                }
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Error in initializeFavoriteContacts", e)
//                onError(e)
            }
        }
    }

    /**
     * Lần đầu tiên: Lấy favorite contacts từ device, lưu vào DB local, check server và đồng bộ nếu cần
     */
    private suspend fun loadFavoriteContactsFromDeviceAndSyncToServer(
//        onSuccess: (List<ContactLocal>) -> Unit,
//        onError: (Exception) -> Unit
    ) {
        try {
            // Lấy favorite contacts từ device
            val deviceFavorites = getFavoriteContactsFromDevice()
            val contactLocals = deviceFavorites.map { contact ->
                ContactLocal(
                    id = contact.id.toString(),
                    name = contact.name,
                    phoneNumbers = contact.phoneNumbers.firstOrNull()?.value?.toStandardPhoneNumberWithPlus()
                        ?: "",
                    photoUri = contact.photoUri,
                    starred = contact.starred,
//                    lookupKey = "db local",
//                    contactId = contact.contactId.toLong()
                )
            }

            // Lưu vào local database
            try {
                favoriteContactLocalRepository.insertAllFavoriteContacts(contactLocals)
            }catch (e: Exception){
                Log.d("FavoriteContactsError", e.toString())
            }

            // Check server có data không, nếu không có thì đồng bộ lên server
            checkServerAndSyncIfNeeded(deviceFavorites)

            // Đánh dấu đã setup xong
            context.baseConfig.isFirstTimeSetupFavoriteContactsComplete=true

            Log.d("FavoriteContacts", "First time setup completed successfully")
        } catch (e: Exception) {
            context.baseConfig.isFirstTimeSetupFavoriteContactsComplete=false
        }
    }

    /**
     * Check server có data không, nếu không có thì đồng bộ lên server
     */
    private suspend fun checkServerAndSyncIfNeeded(deviceFavorites: List<Contact>) {
        try {
            // Check server có data không
            getFavoriteContactsUseCase?.execute()?.onSuccess { response ->
                if (response.data.content.isEmpty()) {
                    // Server không có data, đồng bộ lên server
                    Log.d("FavoriteContacts", "Server is empty, syncing device favorites to server")
                    syncFavoriteContactsToServer(deviceFavorites)
                } else {
                    Log.d(
                        "FavoriteContacts",
                        "Server already has ${response.data.content.size} contacts, skipping sync"
                    )
                }
            }?.onError { ex ->
                Log.e("FavoriteContacts", "Failed to check server, syncing to server anyway", ex)
                // Nếu không check được server, đồng bộ lên server để đảm bảo
                syncFavoriteContactsToServer(deviceFavorites)
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error checking server", e)
            // Nếu có lỗi, đồng bộ lên server để đảm bảo
            syncFavoriteContactsToServer(deviceFavorites)
        }
    }

    /**
     * Fallback: Load từ local database
     */
    suspend fun loadFavoriteContactsFromLocalDB(
    ) : List<ContactLocal>{

        suspend fun loadFromDeviceAsLocal(): List<ContactLocal> {
            val deviceFavorites = getFavoriteContactsFromDevice()
            return deviceFavorites.map { contact ->
                ContactLocal(
                    id = contact.id.toString(),
                    name = contact.name,
                    phoneNumbers = contact.phoneNumbers.firstOrNull()?.value ?: "",
                    photoUri = contact.photoUri,
                    starred = contact.starred,
//                    lookupKey = "db local",
//                    contactId = contact.contactId.toLong()
                )
            }
        }

        return try {
            val localFavorites =favoriteContactLocalRepository.getStarredFavoriteContacts().firstOrNull() ?: emptyList()

            if (localFavorites.isNotEmpty()) {
                Log.d("FavoriteContacts", "Loaded ${localFavorites.size} favorites from local DB")
                localFavorites
            } else {
                Log.d("FavoriteContacts", "Local DB empty, fallback to device")
                loadFromDeviceAsLocal()
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error loading from local DB", e)

            loadFromDeviceAsLocal()
        }
    }

    /**
     * Lấy favorite contacts từ device
     */
    private suspend fun getFavoriteContactsFromDevice(): List<Contact> {
        return withContext(Dispatchers.IO) {
            val contacts = mutableListOf<Contact>()

            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { allContacts ->
                var deviceContacts = allContacts

                if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                    val privateCursor = context.getMyContactsCursor(
                        favoritesOnly = true,
                        withPhoneNumbersOnly = true
                    )
                    val privateContacts =
                        MyContactsContentProvider.getContacts(context, privateCursor).map {
                            it.copy(starred = 1)
                        }
                    if (privateContacts.isNotEmpty()) {
                        deviceContacts.addAll(privateContacts)
                        deviceContacts.sort()
                    }
                }

                val favorites = deviceContacts.filter { it.starred == 1 }
                contacts.addAll(favorites)
            }

            contacts
        }
    }

    /**
     * Đồng bộ favorite contacts lên server
     */
    private suspend fun syncFavoriteContactsToServer(contacts: List<Contact>) {
        try {
            val requests = contacts.map { contact ->
                CreateContactRequest(
                    contactId = contact.contactId.toString(),
                    primaryPhone = contact.phoneNumbers[0].value.toStandardPhoneNumberWithPlus(),
                    fileAs = contact.name,
                )
            }

            createMultipleFavoriteContactsUseCase?.execute(requests)?.onSuccess { response ->
                Log.d("FavoriteContacts", "Successfully synced ${requests.size} contacts to server")
            }?.onError { ex ->
                Log.e("FavoriteContacts", "Failed to sync contacts to server", ex)
                context.baseConfig.isFirstTimeSetupFavoriteContactsComplete=false
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error syncing to server", e)
        }
    }

    /**
     * Thêm contact vào favorite
     */
    fun addToFavorites(
        coroutineScope: CoroutineScope,
        phoneNumber: String,
        name: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        coroutineScope.launch {
            try {
                val request = CreateContactRequest(
                    contactId = phoneNumber,
                    primaryPhone = phoneNumber,
                    fileAs = name,
                )

                createFavoriteContactUseCase.execute(request).onSuccess { response ->
                    Log.d("FavoriteContacts", "Successfully created favorite contact: ${response.data?.name}")

                    val favoriteContact = ContactLocal(
                        id = response.data.id,
                        name = response.data.name,
                        phoneNumbers = (if (response.data.phone.toStandardPhoneNumberWithPlus()
                                .isNotEmpty()
                        ) {
                            response.data.phone.toStandardPhoneNumberWithPlus()
                        } else phoneNumber.toStandardPhoneNumberWithPlus()).toString(),
                        photoUri = response.data.photo,
                        starred = 1,
//                        lookupKey = "db local",
//                        contactId = 0L
                    )

                    // Lưu vào local database
                    favoriteContactLocalRepository.insertFavoriteContact(favoriteContact)

                    onSuccess()
                }.onError {   ex ->
                    Log.e("FavoriteContacts", "Failed to create favorite contact", ex)
                    onError("Lỗi: ${ex.message ?: "Không thể thêm vào danh sách yêu thích"}")
                }
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Exception creating favorite contact", e)
                onError("Lỗi: ${e.message ?: "Không thể thêm vào danh sách yêu thích"}")
            }
        }
    }

    /**
     * Xóa contact khỏi favorite
     */
    fun removeFromFavorites(
        coroutineScope: CoroutineScope,
        phoneNumber: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        coroutineScope.launch {
            try {
                // Gọi API để xóa khỏi server trước
                removeFavoriteContactUseCase.execute(phoneNumber).onSuccess { response ->
                    Log.d("FavoriteContacts", "Successfully removed favorite contact from server: $phoneNumber")
                    
                    // Chỉ xóa khỏi local DB khi API thành công
                    favoriteContactLocalRepository.removeFavoriteContactByPhone(phoneNumber.toStandardPhoneNumberWithPlus())
                    removeFromDeviceContactsIfStarred(phoneNumber)

                    onSuccess()
                }.onError { ex ->
                    Log.e("FavoriteContacts", "Failed to remove favorite contact from server", ex)
                    onError("Lỗi: ${ex.message ?: "Không thể xóa khỏi danh sách yêu thích trên server"}")
                }
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Error removing favorite contact", e)
                onError("Lỗi: ${e.message ?: "Không thể xóa khỏi danh sách yêu thích"}")
            }
        }
    }

    /**
     * Quan sát sự thay đổi trong database favorite contacts
     * Trả về Flow để các màn hình có thể tự động cập nhật khi có thay đổi
     */
    suspend fun observeFavoriteContacts(): Flow<List<ContactLocal>> {
        return try {
            favoriteContactLocalRepository.getStarredFavoriteContacts()
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error observing favorite contacts", e)
            // Trả về Flow rỗng nếu có lỗi
            flowOf(emptyList())
        }
    }

    /**
     * Kiểm tra và xóa contact khỏi danh bạ mặc định nếu nó được đánh dấu sao
     */
    private suspend fun removeFromDeviceContactsIfStarred(phoneNumber: String) {
        try {
            // Kiểm tra quyền WRITE_CONTACTS
            if (!hasWriteContactsPermission()) {
                Log.d("FavoriteContacts", "No WRITE_CONTACTS permission, skipping device contact removal")
                return
            }
            val contactInfo = getContactInfoFromDevice(phoneNumber)
            if (contactInfo != null && contactInfo.starred) {
                unstarContactByPhone(phoneNumber)
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error checking/removing device contact", e)
        }
    }

    /**
     * Kiểm tra quyền WRITE_CONTACTS
     */
    private fun hasWriteContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Lấy thông tin contact từ danh bạ mặc định
     */
    private suspend fun getContactInfoFromDevice(phoneNumber: String): ContactInfo? {
        return withContext(Dispatchers.IO) {
            try {
                // Chuẩn hóa số điện thoại đầu vào
                val normalizedInputPhone = phoneNumber.toStandardPhoneNumberWithPlus()
                
                val uri = Uri.withAppendedPath(
                    ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                    Uri.encode(phoneNumber)
                )
                val projection = arrayOf(
                    ContactsContract.PhoneLookup._ID,
                    ContactsContract.PhoneLookup.DISPLAY_NAME,
                    ContactsContract.PhoneLookup.NUMBER,
                    ContactsContract.PhoneLookup.PHOTO_URI,
                    ContactsContract.PhoneLookup.STARRED
                )

                context.contentResolver.query(uri, projection, null, null, null).use { cursor ->
                    if (cursor != null && cursor.moveToFirst()) {
                        val contactId = cursor.getLong(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup._ID))
                        val starred = cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.STARRED)) == 1
                        val devicePhoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.NUMBER)) ?: phoneNumber
                        
                        // Chuẩn hóa số điện thoại từ danh bạ
                        val normalizedDevicePhone = devicePhoneNumber.toStandardPhoneNumberWithPlus()
                        
                        // So sánh số điện thoại đã chuẩn hóa
                        if (normalizedInputPhone == normalizedDevicePhone) {
                            return@withContext ContactInfo(
                                id = contactId,
                                name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.DISPLAY_NAME)) ?: "",
                                phoneNumber = devicePhoneNumber,
                                photoUri = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.PHOTO_URI)),
                                starred = starred,
                                firstName = "",
                                lastName = "",
                                countryCode = ""
                            )
                        }
                    }
                }
                null
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Error getting contact info from device", e)
                null
            }
        }
    }

    /**
     * Xóa contact khỏi danh bạ mặc định
     */
    private suspend fun unstarContactByPhone(phoneNumber: String): Boolean = withContext(Dispatchers.IO) {
        val normalized = phoneNumber.toStandardPhoneNumberWithPlus()
        val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(normalized))
        val projection = arrayOf(ContactsContract.PhoneLookup.CONTACT_ID)

        context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
            if (!c.moveToFirst()) return@withContext false
            var ok = false
            do {
                val contactId = c.getLong(0)
                val values = ContentValues().apply {
                    put(ContactsContract.Contacts.STARRED, 0)
                }
                val rows = context.contentResolver.update(
                    ContactsContract.Contacts.CONTENT_URI,
                    values,
                    "${ContactsContract.Contacts._ID}=?",
                    arrayOf(contactId.toString())
                )
                // fallback cấp raw nếu cần
                if (rows == 0) {
                    val rawValues = ContentValues().apply { put(ContactsContract.RawContacts.STARRED, 0) }
                    val rawRows = context.contentResolver.update(
                        ContactsContract.RawContacts.CONTENT_URI,
                        rawValues,
                        "${ContactsContract.RawContacts.CONTACT_ID}=?",
                        arrayOf(contactId.toString())
                    )
                    if (rawRows > 0) ok = true
                } else ok = true
            } while (c.moveToNext())
            return@withContext ok
        }
        false
    }


    /**
     * Data class để lưu thông tin contact từ danh bạ mặc định
     */
    private data class ContactInfo(
        val id: Long,
        val name: String,
        val phoneNumber: String,
        val photoUri: String?,
        val starred: Boolean,
        val firstName: String,
        val lastName: String,
        val countryCode: String
    )
}