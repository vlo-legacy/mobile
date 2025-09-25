package com.f19.call.helpers

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import android.util.Log
import androidx.core.content.ContextCompat
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.model.contacts.Contact
import com.f19.call.model.PhoneNumber
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.CreateMultipleFavoriteContactsUseCase
import com.f19.domain.usecase.contact.impl.GetFavoriteContactsUseCase
import com.f19.domain.usecase.contact.impl.RemoveFavoriteContactUseCase
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.model.ContactLocal
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateContactRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.firstOrNull
import kotlin.text.firstOrNull

class FavoriteContactManager (
    private val context: Context,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val createMultipleFavoriteContactsUseCase: CreateMultipleFavoriteContactsUseCase?,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase?,
    private val removeFavoriteContactUseCase: RemoveFavoriteContactUseCase?,
) {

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
                loadFavoriteContactsFromLocalDBAndSyncToServer()
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Error in initializeFavoriteContacts", e)
            }
        }
    }

    /**
     * Load từ local database với logic kiểm tra và cập nhật từ device
     */
    suspend fun loadFavoriteContactsFromLocalDBAndSyncToServer(){
        // Bước 1: Luôn check danh sách yêu thích từ danh bạ
        val deviceFavorites = getFavoriteContactsFromDevice()
        val deviceContactsAsLocal = deviceFavorites.map { contact ->
            ContactLocal(
                id = contact.id.toString(),
                name = contact.name,
                phoneNumbers = contact.phoneNumbers.firstOrNull()?.normalizedNumber ?: "",
                photoUri = contact.photoUri,
                starred = contact.starred,
            )
        }
        
        // Bước 2: Thêm dữ liệu mới vào local DB
        try {
            favoriteContactLocalRepository.deleteAllFavoriteContacts()
            favoriteContactLocalRepository.insertAllFavoriteContacts(deviceContactsAsLocal)
            Log.d("FavoriteContacts", "Successfully synced device favorites to local DB")
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error syncing device favorites to local DB", e)
        }
        
        // Bước 3: Đồng bộ lên server (không quan tâm kết quả)
        try {
            syncFavoriteContactsToServer(deviceFavorites)
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error syncing to server (ignored)", e)
        }
        
        // Bước 4: Lấy dữ liệu từ local DB để trả về
//        return try {
//            // Sử dụng first() để lấy dữ liệu từ Flow
//            favoriteContactLocalRepository.getStarredFavoriteContacts().first()
//        } catch (e: Exception) {
//            Log.e("FavoriteContacts", "Error getting data from local DB", e)
//            // Fallback về dữ liệu từ device nếu có lỗi
//            deviceContactsAsLocal
//        }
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

//    /**
//     * Đồng bộ favorite contacts lên server
//     */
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
    fun addToFavoritesWithContact(
        coroutineScope: CoroutineScope,
        contact:Contact,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        coroutineScope.launch {
            try {
                val favoriteContact = ContactLocal(
                    id = contact.id.toString(),
                    name = contact.name,
                    phoneNumbers = contact.phoneNumbers.firstOrNull()?.value?.toStandardPhoneNumberWithPlus() ?: "",
                    photoUri = contact.photoUri,
                    starred = 1, // Luôn set starred = 1 khi thêm vào favorite
                )
                // Lưu vào local database
                favoriteContactLocalRepository.insertFavoriteContact(favoriteContact)

                // Đánh dấu sao contact trong danh bạ mặc định nếu có quyền
                if (hasWriteContactsPermission()) {
                    starContactById(contact.contactId.toLong())
                }

                val request = CreateContactRequest(
                    contactId = contact.contactId.toString(),
                    primaryPhone = contact.phoneNumbers.firstOrNull()?.value?.toStandardPhoneNumberWithPlus() ?: "",
                    fileAs = contact.name,
                )
                createFavoriteContactUseCase.execute(request).onSuccess { response ->
                    Log.d("FavoriteContacts", "Successfully created favorite contact: ${response.data?.name}")

                    onSuccess()
                }.onError {   ex ->
                    Log.e("FavoriteContacts", "Failed to create favorite contact", ex)
                    onError("Lỗi: ${ex.message ?: "Không thể thêm vào danh sách yêu thích"}")
                }
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Exception creating favorite contact", e)
            }
        }
    }

    fun addToFavoritesWithContactId(
        coroutineScope: CoroutineScope,
        contactId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        coroutineScope.launch {
            try {
                val contact=getContactByIdDirect(contactId)
                val favoriteContact = ContactLocal(
                    id = contactId.toString(),
                    name = contact?.name ?: "",
                    phoneNumbers = contact?.phoneNumbers?.toStandardPhoneNumberWithPlus() ?: "",
                    photoUri = contact?.photoUri,
                    starred = 1, // Luôn set starred = 1 khi thêm vào favorite
                )
                // Lưu vào local database
                favoriteContactLocalRepository.insertFavoriteContact(favoriteContact)

                // Đánh dấu sao contact trong danh bạ mặc định nếu có quyền
                if (hasWriteContactsPermission()) {
                    starContactById(contact?.contactId?.toLong()?:0L)
                }

                val request = CreateContactRequest(
                    contactId = contact?.contactId.toString(),
                    primaryPhone = contact?.phoneNumbers?.toStandardPhoneNumberWithPlus() ?: "",
                    fileAs = contact?.name,
                )
                createFavoriteContactUseCase.execute(request).onSuccess { response ->
                    Log.d("FavoriteContacts", "Successfully created favorite contact: ${response.data?.name}")

                    onSuccess()
                }.onError {   ex ->
                    Log.e("FavoriteContacts", "Failed to create favorite contact", ex)
                    onError("Lỗi: ${ex.message ?: "Không thể thêm vào danh sách yêu thích"}")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("FavoriteContacts", "Exception creating favorite contact", e)
                onError("Lỗi: ${e.message ?: "Không thể thêm vào danh sách yêu thích"}")
            }
        }
    }

    /**
     * Xóa contact khỏi favorite bằng số điện thoại
     */
    fun removeFromFavorites(
        coroutineScope: CoroutineScope,
        phoneNumber: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        coroutineScope.launch {
            try {
                val needToRemove=favoriteContactLocalRepository.getFavoriteContactByPhone(phoneNumber.toStandardPhoneNumberWithPlus())
                favoriteContactLocalRepository.removeFavoriteContactByPhone(phoneNumber.toStandardPhoneNumberWithPlus())
                if (hasWriteContactsPermission()) {
                    unstarContactById(needToRemove?.id?.toLong() ?: 0L)
                }

                removeFavoriteContactUseCase?.execute(phoneNumber.toStandardPhoneNumberWithPlus())?.onSuccess { response ->
                    onSuccess()
                }?.onError { ex ->
                    onError("Lỗi: ${ex.message ?: "Không thể xóa khỏi danh sách yêu thích trên server"}")
                }
            } catch (e: Exception) {
                onError("Lỗi: ${e.message ?: "Không thể xóa khỏi danh sách yêu thích"}")
            }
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
     * Đánh dấu sao contact trong danh bạ mặc định bằng contactId (tối ưu)
     */
    private suspend fun starContactById(contactId: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            val values = ContentValues().apply {
                put(ContactsContract.Contacts.STARRED, 1)
            }
            
            // Thử update trực tiếp bằng contactId
            val rows = context.contentResolver.update(
                ContactsContract.Contacts.CONTENT_URI,
                values,
                "${ContactsContract.Contacts._ID}=?",
                arrayOf(contactId.toString())
            )
            
            if (rows > 0) {
                return@withContext true
            }
            
            // Fallback: update ở cấp RawContacts nếu cần
            val rawValues = ContentValues().apply { 
                put(ContactsContract.RawContacts.STARRED, 1) 
            }
            val rawRows = context.contentResolver.update(
                ContactsContract.RawContacts.CONTENT_URI,
                rawValues,
                "${ContactsContract.RawContacts.CONTACT_ID}=?",
                arrayOf(contactId.toString())
            )
            
            return@withContext rawRows > 0
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error starring contact by ID: $contactId", e)
            false
        }
    }

    /**
     * Xóa star contact khỏi danh bạ mặc định bằng contactId (tối ưu)
     */
    private suspend fun unstarContactById(contactId: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            val values = ContentValues().apply {
                put(ContactsContract.Contacts.STARRED, 0)
            }
            
            // Thử update trực tiếp bằng contactId
            val rows = context.contentResolver.update(
                ContactsContract.Contacts.CONTENT_URI,
                values,
                "${ContactsContract.Contacts._ID}=?",
                arrayOf(contactId.toString())
            )
            
            if (rows > 0) {
                return@withContext true
            }
            
            // Fallback: update ở cấp RawContacts nếu cần
            val rawValues = ContentValues().apply { 
                put(ContactsContract.RawContacts.STARRED, 0) 
            }
            val rawRows = context.contentResolver.update(
                ContactsContract.RawContacts.CONTENT_URI,
                rawValues,
                "${ContactsContract.RawContacts.CONTACT_ID}=?",
                arrayOf(contactId.toString())
            )
            
            return@withContext rawRows > 0
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error unstarring contact by ID: $contactId", e)
            false
        }
    }

    /**
     * Lấy Contact từ contactId
     * @param contactId ID của contact cần lấy
     * @return Contact nếu tìm thấy, null nếu không tìm thấy hoặc có lỗi
     */
    suspend fun getContactByIdDirect(contactId: Long): ContactToAdd? = withContext(Dispatchers.IO) {
        try {
            val uri = ContactsContract.Contacts.CONTENT_URI
            val projection = arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME,
                ContactsContract.Contacts.PHOTO_URI
            )

            context.contentResolver.query(
                uri,
                projection,
                "${ContactsContract.Contacts._ID}=?",
                arrayOf(contactId.toString()),
                null
            )?.use { c ->
                if (c.moveToFirst()) {
                    val id = c.getLong(c.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                    val name = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)) ?: ""
                    val photoUri = c.getString(c.getColumnIndexOrThrow(ContactsContract.Contacts.PHOTO_URI)) ?: ""

                    // --- Lấy phone numbers ---
                    val phones = mutableListOf<String>()
                    context.contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID}=?",
                        arrayOf(id.toString()),
                        null
                    )?.use { phoneCursor ->
                        while (phoneCursor.moveToNext()) {
                            val number = phoneCursor.getString(
                                phoneCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                            )
                            phones.add(number)
                        }
                    }

                    return@withContext ContactToAdd(
                        contactId = id.toString(),
                        name = name,
                        phoneNumbers = phones.firstOrNull().toString(),
                        photoUri = photoUri
                    )
                }
            }
            null
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Direct query error for $contactId", e)
            null
        }
    }

}

data class ContactToAdd(
    val contactId: String,
    val name: String,
    val phoneNumbers: String,
    val photoUri: String,
)