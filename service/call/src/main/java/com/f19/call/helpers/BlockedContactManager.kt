package com.f19.call.helpers

import android.content.Context
import android.util.Log
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.BlockedContactToDB
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BlockedContactManager(
    private val context: Context,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase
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
                val isFirstTime = !context.baseConfig.isFirstTimeSetupFavoriteContactsComplete
                // Kiểm tra xem có dữ liệu trong local DB không
                val localContacts = getBlockedContactsUseCase.getBlockedContacts().getOrNull() ?: emptyList()

                if (localContacts.isEmpty()) {
                    // Lần đầu: Gọi API và lưu vào DB
                    Log.d("BlockedContactManager", "First time - calling API and saving to DB")
                    loadBlockedContactsFromAPIAndSaveToDB()
                } else {
                    // Những lần sau: Dữ liệu sẽ được cập nhật tự động qua Flow observer
                    Log.d("BlockedContactManager", "Subsequent time - data will be updated via Flow observer")
                    onSuccess()
                }
            } catch (e: Exception) {
                Log.e("BlockedContactManager", "Error in fetchBlockedContacts", e)
                onError(e)
            }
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
}