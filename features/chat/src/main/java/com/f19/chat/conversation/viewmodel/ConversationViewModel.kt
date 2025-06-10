package com.f19.chat.conversation.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val context: Context
) : ViewModel() {

    private val _hasSmsPermission = MutableStateFlow(hasPermission())
    val hasSmsPermission: StateFlow<Boolean> = _hasSmsPermission

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations // Sửa đổi tại đây

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun updatePermissionStatus() {
        _hasSmsPermission.value = hasPermission()
    }

    private fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun loadConversations() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            if (hasPermission()) {
                try {
                    val cursor = context.contentResolver.query(
                        Telephony.Sms.CONTENT_URI,
                        arrayOf(
                            Telephony.Sms.THREAD_ID,
                            Telephony.Sms.ADDRESS,
                            Telephony.Sms.BODY,
                            Telephony.Sms.DATE,
                            Telephony.Sms.READ
                        ),
                        null,
                        null,
                        "${Telephony.Sms.DATE} DESC"
                    )
                    val conversationMap = mutableMapOf<Long, Conversation>()
                    cursor?.use {
                        val threadIdIndex = it.getColumnIndex(Telephony.Sms.THREAD_ID)
                        val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
                        val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                        val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
                        val readIndex = it.getColumnIndex(Telephony.Sms.READ)

                        while (it.moveToNext()) {
                            val threadId = it.getLong(threadIdIndex)
                            val address = it.getString(addressIndex) ?: "Unknown"
                            val body = it.getString(bodyIndex) ?: ""
                            val date = it.getLong(dateIndex)
                            val isRead = it.getInt(readIndex) == 1

                            val conversation = conversationMap[threadId] ?: Conversation(
                                threadId = threadId,
                                phoneNumber = address,
                                contactName = null,
                                lastMessage = body,
                                timestamp = date,
                                unreadCount = if (!isRead) 1 else 0
                            )
                            conversation.lastMessage = body
                            if (!isRead) conversation.unreadCount++
                            conversationMap[threadId] = conversation
                        }
                    }
                    _conversations.value = conversationMap.values.toList().distinctBy { it.threadId }
                } catch (e: Exception) {
                    _error.value = "Failed to load conversations: ${e.message}"
                    e.printStackTrace()
                }
            }
            _isLoading.value = false
        }
    }

    fun onConversationClick(conversation: Conversation) {
        // Điều hướng đến Message Screen (sẽ được xử lý trong NavGraph)
    }
}

data class Conversation(
    val threadId: Long,
    val phoneNumber: String,
    val contactName: String? = null,
    var lastMessage: String = "",
    val timestamp: Long,
    var unreadCount: Int = 0
)