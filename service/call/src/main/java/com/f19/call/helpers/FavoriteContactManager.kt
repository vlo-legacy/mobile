package com.f19.call.helpers

import android.content.Context
import android.util.Log
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.ImageHelper.bitmapToBase64
import com.f19.call.model.contacts.Contact
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.CreateMultipleFavoriteContactsUseCase
import com.f19.domain.usecase.contact.impl.GetFavoriteContactsUseCase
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
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase?
) {

    suspend fun isPhoneInFavorite(phone: String): Boolean{
        return favoriteContactLocalRepository.isPhoneNumberInFavorites(phone.toStandardPhoneNumber());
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
//                else {
//                    // Những lần sau: Chỉ lấy từ local DB để đọc
//                    Log.d("FavoriteContacts", "Subsequent setup - loading from local DB")
//                    loadFavoriteContactsFromLocalDB()
//                }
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
            favoriteContactLocalRepository.insertAllFavoriteContacts(contactLocals)

            // Check server có data không, nếu không có thì đồng bộ lên server
            checkServerAndSyncIfNeeded(deviceFavorites)

            // Đánh dấu đã setup xong
            context.baseConfig.isFirstTimeSetupFavoriteContactsComplete=true

            Log.d("FavoriteContacts", "First time setup completed successfully")
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error in first time setup", e)
            // Fallback: load từ local DB nếu có lỗi
//            loadFavoriteContactsFromLocalDB()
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
                    contactId = (contact.id).toString(),
                    primaryPhone = contact.phoneNumbers.toString(),
                    namePrefix = contact.surname,
                    firstName = contact.firstName,
                    phoneticFirstName = null,
                    middleName = contact.middleName,
                    phoneticMiddleName = null,
                    lastName = null,
                    phoneticLastName = null,
                    nameSuffix = null,
                    nickname = contact.nickname,
                    fileAs = contact.name,
                    company = contact.organization.company,
                    department = contact.organization.jobPosition,
                    title = null,
                    birthday = contact.birthdays.firstOrNull()?.toString(),
                    nonGregorianBirthday = null,
                    website = contact.websites.firstOrNull(),
                    notes = "Synced from device contacts",
                    photoData = if (contact.photoUri.isNotEmpty() && contact.photo != null) {
                        PhotoData(
                            filename = contact.photoUri + ".bmp",
                            data = bitmapToBase64(contact.photoUri,context).toString()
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
                    favorite = true,
                    organization = false
                )
            }

            createMultipleFavoriteContactsUseCase?.execute(requests)?.onSuccess { response ->
                Log.d("FavoriteContacts", "Successfully synced ${requests.size} contacts to server")
            }?.onError { ex ->
                Log.e("FavoriteContacts", "Failed to sync contacts to server", ex)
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
                val removed = favoriteContactLocalRepository.removeFavoriteContactByPhone(phoneNumber)
                if (removed) {
                    Log.d("FavoriteContacts", "Successfully removed favorite contact: $phoneNumber")
                    onSuccess()
                } else {
                    Log.d("FavoriteContacts", "Contact not found in favorites: $phoneNumber")
                    onError("Không tìm thấy số điện thoại trong danh sách yêu thích")
                }
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Error removing favorite contact", e)
                onError("Lỗi: ${e.message ?: "Không thể xóa khỏi danh sách yêu thích"}")
            }
        }
    }

    /**
     * Kiểm tra xem số điện thoại có trong favorite không
     */
    suspend fun isPhoneNumberInFavorites(phoneNumber: String): Boolean {
        return try {
            favoriteContactLocalRepository.isPhoneNumberInFavorites(phoneNumber)
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error checking if phone number is in favorites", e)
            false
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
}