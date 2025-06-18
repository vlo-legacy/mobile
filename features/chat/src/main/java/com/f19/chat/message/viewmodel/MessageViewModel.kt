package com.f19.chat.message.viewmodel

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val context: Context,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _hasSmsPermission = MutableStateFlow(hasPermission())
    val hasSmsPermission: StateFlow<Boolean> = _hasSmsPermission

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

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

    fun loadMessages(threadId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            if (hasPermission()) {
                try {
                    val cursor = context.contentResolver.query(
                        Telephony.Sms.CONTENT_URI,
                        arrayOf(
                            Telephony.Sms.ADDRESS,
                            Telephony.Sms.BODY,
                            Telephony.Sms.DATE,
                            Telephony.Sms.TYPE
                        ),
                        "${Telephony.Sms.THREAD_ID} = ?",
                        arrayOf(threadId.toString()),
                        "${Telephony.Sms.DATE} ASC"
                    )
                    val messages = mutableListOf<Message>()
                    cursor?.use {
                        val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                        val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
                        val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)

                        while (it.moveToNext()) {
                            val body = it.getString(bodyIndex) ?: ""
                            val date = it.getLong(dateIndex)
                            val type = it.getInt(typeIndex)
                            val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT

                            messages.add(Message(body, date, isSent))
                        }
                    }
                    _messages.value = messages
                } catch (e: Exception) {
                    _error.value = "Failed to load messages: ${e.message}"
                }
            }
            _isLoading.value = false
        }
    }
}

data class Message(
    val text: String,
    val timestamp: Long,
    val isSent: Boolean
)