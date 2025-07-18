package com.f19.chat.create_message.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.create_message.state.ContactModel
import com.f19.chat.create_message.state.CreateMessageState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.content.Context
import android.provider.Telephony
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

// Helper object để share data giữa CreateMessageViewModel và MessageViewModel
object NewConversationHelper {
    private val threadPhoneMap = mutableMapOf<Long, String>()
    
    fun setPhoneNumberForThread(threadId: Long, phoneNumber: String) {
        android.util.Log.d("NewConversationHelper", "Setting phoneNumber $phoneNumber for threadId $threadId")
        threadPhoneMap[threadId] = phoneNumber
    }
    
    fun getPhoneNumberForThread(threadId: Long): String? {
        return threadPhoneMap[threadId]
    }
    
    fun clearThread(threadId: Long) {
        threadPhoneMap.remove(threadId)
    }
}

@HiltViewModel
class CreateMessageViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(CreateMessageState())
    val state: StateFlow<CreateMessageState> = _state.asStateFlow()

    // StateFlow để handle navigation result
    private val _navigationThreadId = MutableStateFlow<Long?>(null)
    val navigationThreadId: StateFlow<Long?> = _navigationThreadId.asStateFlow()

    // StateFlow để truyền phoneNumber cho cuộc trò chuyện mới
    private val _newConversationPhone = MutableStateFlow<String?>(null)
    val newConversationPhone: StateFlow<String?> = _newConversationPhone.asStateFlow()

    init {
        loadContacts()
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        filterContacts(query)
    }

    private fun filterContacts(query: String) {
        // TODO: Implement contact filtering logic
    }

    private fun loadContacts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            delay(500) // Giả lập loading
            val contacts = sampleContacts()
            _state.update { it.copy(contacts = contacts, isLoading = false) }
        }
    }

    private fun sampleContacts(): List<ContactModel> = listOf(
        ContactModel("An Nguyen", "0337 663 227", isTrueCallerContact = true),
        ContactModel("Bao Le", "0987 654 321", isSpam = true),
        ContactModel("Chi Tran", "0901 234 567"),
        ContactModel("Dung Pham", "0912 345 678", isTrueCallerContact = true),
        ContactModel("Em Vo", "0923 456 789"),
        ContactModel("Giang Hoang", "0934 567 890", isSpam = true),
        ContactModel("Hai Do", "0945 678 901"),
        ContactModel("Huong Nguyen", "0938 553 692", isTrueCallerContact = true)
    )

    // Method để tạo hoặc tìm threadId cho số điện thoại
    suspend fun getOrCreateThreadId(phoneNumber: String): Long {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("CreateMessageViewModel", "Getting or creating threadId for phone: $phoneNumber")
                val threadId = Telephony.Threads.getOrCreateThreadId(context, phoneNumber)
                android.util.Log.d("CreateMessageViewModel", "ThreadId for $phoneNumber: $threadId")
                threadId
            } catch (e: Exception) {
                android.util.Log.e("CreateMessageViewModel", "Error getting threadId: ${e.message}")
                0L
            }
        }
    }

    // Method để handle navigation đến conversation
    fun navigateToConversation(phoneNumber: String) {
        viewModelScope.launch {
            android.util.Log.d("CreateMessageViewModel", "Handling navigation for phone: $phoneNumber")
            
            val threadId = getOrCreateThreadId(phoneNumber)
            if (threadId != 0L) {
                android.util.Log.d("CreateMessageViewModel", "Successfully got threadId: $threadId")
                // Lưu phoneNumber để MessageViewModel có thể sử dụng cho cuộc trò chuyện mới
                NewConversationHelper.setPhoneNumberForThread(threadId, phoneNumber)
                _newConversationPhone.value = phoneNumber
                _navigationThreadId.value = threadId
            } else {
                android.util.Log.e("CreateMessageViewModel", "Failed to get threadId for $phoneNumber")
            }
        }
    }

    // Method để reset phone number state
    fun resetNewConversationPhone() {
        _newConversationPhone.value = null
    }

    // Method để reset navigation state
    fun resetNavigationState() {
        _navigationThreadId.value = null
    }
}