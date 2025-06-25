package com.f19.chat.message.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class Message(
    val text: String,
    val timestamp: Long,
    val isSent: Boolean
)

data class SimInfo(
    val subscriptionId: Int,
    val displayName: String
)

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val context: Context,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _hasSmsPermission = MutableStateFlow(hasPermission())
    val hasSmsPermission: StateFlow<Boolean> = _hasSmsPermission

    private val _hasSendSmsPermission = MutableStateFlow(hasSendPermission())
    val hasSendSmsPermission: StateFlow<Boolean> = _hasSendSmsPermission

    private val _hasPhoneStatePermission = MutableStateFlow(hasPhoneStatePermission())
    val hasPhoneStatePermission: StateFlow<Boolean> = _hasPhoneStatePermission

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _simInfoList = MutableStateFlow<List<SimInfo>>(emptyList())
    val simInfoList: StateFlow<List<SimInfo>> = _simInfoList

    private val _selectedSim = MutableStateFlow<SimInfo?>(null)
    val selectedSim: StateFlow<SimInfo?> = _selectedSim

    fun updatePermissionStatus() {
        _hasSmsPermission.value = hasPermission()
    }

    fun updateSendPermissionStatus() {
        _hasSendSmsPermission.value = hasSendPermission()
    }

    fun updatePhoneStatePermissionStatus() {
        _hasPhoneStatePermission.value = hasPhoneStatePermission()
    }

    private fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasSendPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasPhoneStatePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_PHONE_STATE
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
                    _error.value = "Lỗi khi tải tin nhắn: ${e.message}"
                }
            }
            _isLoading.value = false
        }
    }

    fun loadSimInfo() {
        viewModelScope.launch {
            if (hasPhoneStatePermission()) {
                try {
                    val subscriptionManager = SubscriptionManager.from(context)
                    val sims = subscriptionManager.activeSubscriptionInfoList?.map {
                        SimInfo(
                            subscriptionId = it.subscriptionId,
                            displayName = it.displayName?.toString() ?: "SIM ${it.simSlotIndex + 1}"
                        )
                    } ?: emptyList()
                    _simInfoList.value = sims
                    if (sims.isNotEmpty() && _selectedSim.value == null) {
                        _selectedSim.value = sims.first()
                    }
                } catch (e: Exception) {
                    _error.value = "Lỗi khi tải thông tin SIM: ${e.message}"
                }
            }
        }
    }

    fun selectSim(sim: SimInfo) {
        _selectedSim.value = sim
    }


    fun sendMessage(threadId: Long, text: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val phoneNumber = getPhoneNumberFromThreadId(threadId)
                val smsManager = _selectedSim.value?.let {
                    SmsManager.getSmsManagerForSubscriptionId(it.subscriptionId)
                } ?: SmsManager.getDefault()
                smsManager.sendTextMessage(phoneNumber, null, text, null, null)

                // Ghi tin nhắn đã gửi vào Content Provider
                val values = ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, phoneNumber)
                    put(Telephony.Sms.BODY, text)
                    put(Telephony.Sms.DATE, System.currentTimeMillis())
                    put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                    put(Telephony.Sms.THREAD_ID, threadId)
                }
                context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)

                _messages.value = _messages.value + Message(text, System.currentTimeMillis(), true)
            } catch (e: Exception) {
                _error.value = "Lỗi khi gửi tin nhắn: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    @SuppressLint("Range")
    private fun getPhoneNumberFromThreadId(threadId: Long): String {
        var phoneNumber: String? = null
        try {
            val cursor = context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS),
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString()),
                null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    phoneNumber = it.getString(it.getColumnIndex(Telephony.Sms.ADDRESS))
                }
            }
        } catch (e: Exception) {
            _error.value = "Lỗi khi lấy số điện thoại: ${e.message}"
        }
        return phoneNumber ?: throw IllegalStateException("Không tìm thấy số điện thoại cho threadId: $threadId")
    }
}