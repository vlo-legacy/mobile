package com.f19.view_profile.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import android.util.Base64
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.isPhoneInContacts
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.domain.usecase.contact.GetFavoriteContactsUseCase
import com.f19.local.model.CallLogEntry
import com.f19.local.repository.CallLogRepository
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.view_profile.ui.state.ViewProfileScreenState
import com.f19.chat.create_message.viewmodel.NewConversationHelper
import com.f19.common.constants.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


@HiltViewModel
class ViewProfileScreenViewModel @Inject constructor(
    private val getConfigUseCase: ViewProfileUseCase,
    private val callLogRepository: CallLogRepository,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ViewProfileScreenState())
    val state = _uiState.asStateFlow()

    private var phoneNumber: String = ""

    fun setPhoneNumber(phone: String) {
        phoneNumber = phone
        val isInContacts = context.isPhoneInContacts(phoneNumber)
        _uiState.update { it.copy(isInContacts = isInContacts) }
        if (phone.isNotEmpty()) {
            getProfile(phone)
            if (hasCallLogPermission()) {
                getCallHistory(phone)
            }
        } else {
            // Nếu không có phone number, sử dụng default hoặc hiển thị lỗi
            _uiState.update { it.copy(error = "Phone number is required") }
        }
    }

    init {
        // Không gọi getProfile() trong init nữa, sẽ được gọi khi có phone number
    }

    private fun hasCallLogPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun getProfile(phone: String) {
//        val isInContacts = context.isPhoneInContacts(phone)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getConfigUseCase.execute(phone)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            dataViewProfile = response.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                .onFailure { ex ->
                    Log.e("ViewProfile", "Failed to fetch profile for phone: $phone", ex)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = ex.message ?: "Failed to load profile"
                        )
                    }
                }
        }
    }

    // Method để tạo hoặc tìm threadId cho số điện thoại
    suspend fun getOrCreateThreadId(phoneNumber: String): Long {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("ViewProfileScreenViewModel", "Getting or creating threadId for phone: $phoneNumber")
                val threadId = Telephony.Threads.getOrCreateThreadId(context, phoneNumber)
                android.util.Log.d("ViewProfileScreenViewModel", "Successfully got threadId: $threadId")
                threadId
            } catch (e: Exception) {
                android.util.Log.e("ViewProfileScreenViewModel", "Failed to get threadId for $phoneNumber", e)
                0L
            }
        }
    }

    // Method để kiểm tra quyền truy cập SMS
    fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Method để điều hướng đến màn hình tin nhắn
    fun navigateToConversation(phoneNumber: String) {
        viewModelScope.launch {
            android.util.Log.d("ViewProfileScreenViewModel", "Handling navigation for phone: $phoneNumber")

            // Kiểm tra quyền truy cập SMS
            if (!hasSmsPermission()) {
                android.util.Log.e("ViewProfileScreenViewModel", "No SMS permission")
                _uiState.update { it.copy(error = "Cần quyền truy cập SMS để gửi tin nhắn") }
                return@launch
            }

            val threadId = getOrCreateThreadId(phoneNumber)
            if (threadId != 0L) {
                android.util.Log.d("ViewProfileScreenViewModel", "Successfully got threadId: $threadId")
                // Lưu phoneNumber để MessageViewModel có thể sử dụng cho cuộc trò chuyện mới
                NewConversationHelper.setPhoneNumberForThread(threadId, phoneNumber)
                _uiState.update { it.copy(navigationThreadId = threadId) }
            } else {
                android.util.Log.e("ViewProfileScreenViewModel", "Failed to get threadId for $phoneNumber")
                _uiState.update { it.copy(error = "Không thể tạo cuộc trò chuyện cho số điện thoại này") }
            }
        }
    }

    // Method để reset navigationThreadId sau khi điều hướng
    fun resetNavigation() {
        _uiState.update { it.copy(navigationThreadId = null) }
    }



    // Method để điều hướng với callback (cách tốt hơn)
    fun navigateToConversationWithCallback(
        phoneNumber: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            android.util.Log.d("ViewProfileScreenViewModel", "Handling navigation with callback for phone: $phoneNumber")

            // Kiểm tra quyền truy cập SMS
            if (!hasSmsPermission()) {
                android.util.Log.e("ViewProfileScreenViewModel", "No SMS permission")
                onError("Cần quyền truy cập SMS để gửi tin nhắn")
                return@launch
            }

            val threadId = getOrCreateThreadId(phoneNumber)
            if (threadId != 0L) {
                android.util.Log.d("ViewProfileScreenViewModel", "Successfully got threadId: $threadId")
                // Lưu phoneNumber để MessageViewModel có thể sử dụng cho cuộc trò chuyện mới
                NewConversationHelper.setPhoneNumberForThread(threadId, phoneNumber)

                // Gọi callback thành công
                onSuccess(threadId)
            } else {
                android.util.Log.e("ViewProfileScreenViewModel", "Failed to get threadId for $phoneNumber")
                onError("Không thể tạo cuộc trò chuyện cho số điện thoại này")
            }
        }
    }

    private fun getCallHistory(phone: String) {
        viewModelScope.launch {
            try {
                val callLogs = callLogRepository.getCallLogsByPhoneNumber(phone, 3)
                _uiState.update {
                    it.copy(
                        callHistory = callLogs
                    )
                }
            } catch (ex: Exception) {
                Log.e("ViewProfile", "Failed to fetch call history for phone: $phone", ex)
                // Không update error state vì call history không quan trọng bằng profile
            }
        }
    }
}