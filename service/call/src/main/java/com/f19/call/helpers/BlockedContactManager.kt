package com.f19.call.helpers

import android.content.Context
import android.util.Log
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.BlockedContactToDB
import com.f19.model.response.BlockedSerialPhoneNumberItemDomainEntity
import com.f19.model.response.BlockedCountryItemDomainEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.model.BlockByCountryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.text.removePrefix

class BlockedContactManager(
    private val context: Context,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val getBlockedCountriesUseCase: GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase,
) {
    suspend fun isPhoneInBlock(phone: String): Boolean{
        // Chuẩn hóa số điện thoại trước khi kiểm tra để khớp với format trong database
        val standardizedPhone = phone.toStandardPhoneNumber()
        return getBlockedContactsUseCase.isPhoneBlocked(standardizedPhone)
    }
    /**
     * Fetch blocked contacts từ server và lưu vào local DB
     */
    fun fetchBlockedContacts(
        coroutineScope: CoroutineScope,
        onLoading: () -> Unit,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        coroutineScope.launch {
            try {
                onLoading()
                // Kiểm tra xem có dữ liệu trong local DB không
                val localContacts = getBlockedContactsUseCase.getBlockedContacts().getOrNull() ?: emptyList()

                val localBlockCountry = context.blockByCountryDB.getCount()

                val localBlockBySerial=context.blockBySerialDB.getCount()

                if (localContacts.isEmpty()) {
                    loadBlockedContactsFromAPIAndSaveToDB()
                }
                if (localBlockCountry==0) {
                    localBlockCountryFromAPIAndSaveToDB()
                }

                if (localBlockBySerial==0) {
                    localBlockBySerialFromAPIAndSaveToDB()
                }


                onSuccess()
            } catch (e: Exception) {
                Log.e("BlockedContactManager", "Error in fetchBlockedContacts", e)
                onError(e)
            }
        }
    }

    private suspend fun localBlockCountryFromAPIAndSaveToDB(){
        try {
            getBlockedCountriesUseCase.invoke(0,1000).onSuccess { response ->
                Log.d("BlockedContactManager", "API call successful: ${response.data.content.size} blocked countries")
                
                // Chuyển đổi dữ liệu từ response sang entity để lưu vào database
                val blockByCountryEntities = response.data.content.map { item ->
                    item.toBlockByCountryEntity()
                }
                
                // Lưu vào database
                context.blockByCountryDB.insertAll(blockByCountryEntities)
                Log.d("BlockedContactManager", "Successfully saved ${blockByCountryEntities.size} blocked countries to database")
                
            }.onError { ex ->
                Log.e("BlockedContactManager", "Failed to fetch blocked countries from API", ex)
            }
        } catch (e: Exception) {
            Log.e("BlockedContactManager", "Exception in localBlockCountryFromAPIAndSaveToDB", e)
        }
    }

    private suspend fun localBlockBySerialFromAPIAndSaveToDB(){
        try {
            getBlockedSerialPhoneNumbersUseCase.invoke(0,1000).onSuccess { response ->
                Log.d("BlockedContactManager", "API call successful: ${response.data.content.size} serial phone numbers")
                
                // Chuyển đổi dữ liệu từ response sang entity để lưu vào database
                val blockBySerialEntities = response.data.content.map { item ->
                    item.toBlockBySerialEntity()
                }
                
                // Lưu vào database
                context.blockBySerialDB.insertAll(blockBySerialEntities)
                Log.d("BlockedContactManager", "Successfully saved ${blockBySerialEntities.size} serial phone numbers to database")
                
            }.onError { ex ->
                Log.e("BlockedContactManager", "Failed to fetch blocked serial phone numbers from API", ex)
            }
        } catch (e: Exception) {
            Log.e("BlockedContactManager", "Exception in localBlockBySerialFromAPIAndSaveToDB", e)
        }
    }

    /**
     * Lần đầu: Gọi API và lưu vào DB
     */
    private suspend fun loadBlockedContactsFromAPIAndSaveToDB(
    ) {
        try {
            getBlockedContactsUseCase.execute().onSuccess { response ->
                Log.d("BlockedContactManager", "API call successful: ${response.data.content.size} contacts")
            }.onError { ex ->
                Log.e("BlockedContactManager", "Failed to fetch blocked contacts from API", ex)
            }
        } catch (e: Exception) {
            Log.e("BlockedContactManager", "Exception in loadBlockedContactsFromAPIAndSaveToDB", e)
        }
    }

    /**
     * Tạo blocked contact mới
     */
    fun createBlockedContact(
        coroutineScope: CoroutineScope,
        name: String? = null,
        phone: String? = null,
        address: String? = null,
        company: String? = null,
        birthday: String? = null,
        email: String? = null,
        note: String? = null,
        onLoading: () -> Unit,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        coroutineScope.launch {
            try {
                onLoading()

                val request = CreateBlockContactRequest(
                    primaryPhone = phone?.toStandardPhoneNumber(),
                    fileAs = name,
                )

                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->
                    // UI sẽ tự động cập nhật qua Flow observer
                    onSuccess()
                }.onError { ex ->
                    Log.e("BlockedContactManager", "Failed to create blocked contact", ex)
                    onError("Lỗi: ${ex.message ?: "Không thể chặn số điện thoại"}")
                }
            } catch (e: Exception) {
                Log.e("BlockedContactManager", "Exception creating blocked contact", e)
                onError("Lỗi: ${e.message ?: "Không thể chặn số điện thoại"}")
            }
        }
    }

    /**
     * Tạo blocked contact từ số điện thoại
     */
    fun createBlockedContactFromPhone(
        coroutineScope: CoroutineScope,
        phone: String,
        name: String = "",
        onLoading: () -> Unit,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        createBlockedContact(
            coroutineScope = coroutineScope,
            name = name.ifEmpty { phone },
            phone = phone,
            onLoading = onLoading,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    /**
     * Bỏ chặn contact
     */
    fun removeBlockedContact(
        coroutineScope: CoroutineScope,
        phone: String,
        onLoading: () -> Unit,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        coroutineScope.launch {
            try {
                onLoading()

                // Chuẩn hóa số điện thoại trước khi xóa để khớp với format trong database
                val standardizedPhone = phone.toStandardPhoneNumber()
                Log.d("BlockedContactManager", "Removing blocked contact with standardized phone: $standardizedPhone (original: $phone)")

                getBlockedContactsUseCase.removeBlockedContact(standardizedPhone).onSuccess { response ->
                    Log.d("BlockedContactManager", "Successfully removed blocked contact: $standardizedPhone")
                    // UI sẽ tự động cập nhật qua Flow observer
                    onSuccess()
                }.onError { ex ->
                    Log.e("BlockedContactManager", "Failed to remove blocked contact: $standardizedPhone", ex)
                    onError("Lỗi: ${ex.message ?: "Không thể bỏ chặn số điện thoại"}")
                }
            } catch (e: Exception) {
                Log.e("BlockedContactManager", "Exception removing blocked contact: $phone", e)
                onError("Lỗi: ${e.message ?: "Không thể bỏ chặn số điện thoại"}")
            }
        }
    }

//    /**
//     * Lấy Flow để lắng nghe thay đổi từ database
//     */
//    fun getBlockedContactsFlow(): Flow<List<com.f19.model.response.BlockedContact>> {
//        return getBlockedContactsUseCase.getBlockedContactsFlow()
//    }

    /**
     * Thiết lập observer để lắng nghe thay đổi từ database
     * UI sẽ tự động cập nhật khi database thay đổi
     */
    fun setupBlockedContactsObserver(
        coroutineScope: CoroutineScope,
        onContactsChanged: (List<BlockedContactToDB>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        coroutineScope.launch {
            try {
                // Lấy Flow từ database để lắng nghe thay đổi
                getBlockedContactsUseCase.getBlockedContactsFlow().collectLatest { contacts ->
                    Log.d(
                        "BlockedContactManager",
                        "Database changed: ${contacts?.size ?: 0} contacts"
                    )
                    onContactsChanged(contacts ?: emptyList())
                }
            } catch (e: Exception) {
                Log.e("BlockedContactManager", "Error observing blocked contacts", e)
                onError(e)
            }
        }
    }

    /**
     * Thiết lập observer để lắng nghe thay đổi blocked serial phone numbers từ database
     * UI sẽ tự động cập nhật khi database thay đổi
     */
    fun setupBlockedSerialPhoneNumbersObserver(
        coroutineScope: CoroutineScope,
        onSerialPhoneNumbersChanged: (List<BlockBySerialEntity>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        coroutineScope.launch {
            try {
                // Lấy Flow từ database để lắng nghe thay đổi
                getBlockedSerialPhoneNumbersUseCase.getBlockedSerialPhoneNumbersFlow().collectLatest { serialPhoneNumbers ->
//                    Log.d(
//                        "BlockedContactManager",
//                        "Serial phone numbers database changed: ${serialPhoneNumbers?.size ?: 0} items"
//                    )
//                    // Chuyển đổi từ DomainEntity sang Entity sử dụng extension function có sẵn
//                    val entities = serialPhoneNumbers?.map { it.toBlockBySerialEntity() } ?: emptyList()
                    onSerialPhoneNumbersChanged(serialPhoneNumbers?:emptyList())
                }
            } catch (e: Exception) {
                Log.e("BlockedContactManager", "Error observing blocked serial phone numbers", e)
                onError(e)
            }
        }
    }

    /**
     * Thiết lập observer để lắng nghe thay đổi blocked countries từ database
     * UI sẽ tự động cập nhật khi database thay đổi
     */
    fun setupBlockedCountriesObserver(
        coroutineScope: CoroutineScope,
        onCountriesChanged: (List<BlockByCountryEntity>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        coroutineScope.launch {
            try {
                // Lấy Flow từ database để lắng nghe thay đổi
                getBlockedCountriesUseCase.getBlockedCountriesFlow().collectLatest { countries ->
                    Log.d(
                        "BlockedContactManager",
                        "Countries database changed: ${countries?.size ?: 0} items"
                    )
                    // Chuyển đổi từ DomainEntity sang Entity sử dụng extension function có sẵn
                    val entities = countries?.map { it.toBlockByCountryEntity() } ?: emptyList()
                    onCountriesChanged(entities)
                }
            } catch (e: Exception) {
                Log.e("BlockedContactManager", "Error observing blocked countries", e)
                onError(e)
            }
        }
    }
}

/**
 * Extension function để chuyển đổi BlockedSerialPhoneNumberItemDomainEntity sang BlockBySerialEntity
 */
private fun BlockedSerialPhoneNumberItemDomainEntity.toBlockBySerialEntity(): BlockBySerialEntity {
    return BlockBySerialEntity(
        blockValue = this.phoneNumberValid,
        serialType = this.serialType,
        createdAt = try {
            this.createdAt.toLongOrNull() ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        },
        idToDelete = this.id.ifEmpty { "serial_${System.currentTimeMillis()}_${this.phoneNumberValid}" },
    )
}

/**
 * Extension function để chuyển đổi BlockedCountryItemDomainEntity sang BlockByCountryEntity
 */
private fun BlockedCountryItemDomainEntity.toBlockByCountryEntity(): BlockByCountryEntity {
    return BlockByCountryEntity(
        phoneCode = this.phoneCode.removePrefix("+"),
        countryName = this.countryName,
        countryCode = this.countryCode,
        createdAt = try {
            this.createdAt.toLongOrNull() ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    )
}