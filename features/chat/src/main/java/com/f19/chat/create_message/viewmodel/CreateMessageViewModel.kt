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
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.contacts.Contact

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
        getContacts()
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        getMatchingContacts(query)
    }

    private fun getContacts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            val privateCursor =
                context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
                val allContacts = contacts

                if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                    val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                    if (privateContacts.isNotEmpty()) {
                        allContacts.addAll(privateContacts)
                        allContacts.sort()
                    }
                }

                _state.update { 
                    it.copy(
                        allContacts = allContacts,
                        matchingContacts = allContacts, // Hiển thị tất cả contacts ban đầu
                        isLoading = false
                    ) 
                }
            }
        }
    }

    private fun getMatchingContacts(query: String) {
        val cleanedQuery = query.replace(" ", "").lowercase()
        val matches = if (cleanedQuery.isBlank()) {
            // Nếu không có query, hiển thị tất cả contacts
            _state.value.allContacts
        } else {
            _state.value.allContacts.filter { contact ->
                // Tìm kiếm theo tên
                contact.name.lowercase().contains(cleanedQuery) ||
                contact.name.lowercase().replace(" ", "").contains(cleanedQuery) ||
                // Tìm kiếm theo số điện thoại
                contact.phoneNumbers.any { phone ->
                    phone.value.replace(" ", "").replace("-", "").replace("(", "").replace(")", "").contains(cleanedQuery)
                }
            }
            }
        _state.update { it.copy(matchingContacts = matches) }
    }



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