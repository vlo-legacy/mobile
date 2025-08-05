package com.f19.chat.message_delete.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.message_delete.data.MessageDeletePreferences
import com.f19.chat.message_delete.state.MessageDeleteState
import com.f19.chat.message_delete.util.MessageDeleteUtil
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageDeleteViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository,
    private val context: Context,
    private val messageDeletePreferences: MessageDeletePreferences
) : ViewModel() {

    private val _state = MutableStateFlow(MessageDeleteState())
    val state = _state.asStateFlow()

    init {
        loadDeleteOptions()
    }

    fun setOtpDeleteOption(value: String) {
        _state.update { it.copy(otpDeleteOption = value) }
        saveOtpDeleteOption(value)
        
        // Cập nhật lịch xóa cho tất cả tin nhắn OTP hiện tại
        updateOtpMessagesSchedule(value)
    }

    fun setSpamDeleteOption(value: String) {
        _state.update { it.copy(spamDeleteOption = value) }
        saveSpamDeleteOption(value)
        
        // Cập nhật lịch xóa cho tất cả tin nhắn Spam hiện tại
        updateSpamMessagesSchedule(value)
    }
    
    /**
     * Cập nhật lịch xóa cho tất cả tin nhắn OTP
     */
    private fun updateOtpMessagesSchedule(newOption: String) {
        viewModelScope.launch {
            // TODO: Lấy danh sách tin nhắn OTP từ database
            // val otpMessages = messageRepository.getOtpMessages()
            // otpMessages.forEach { message ->
            //     MessageDeleteUtil.updateMessageDeleteSchedule(
            //         context, message.id, "OTP", newOption
            //     )
            // }
        }
    }
    
    /**
     * Cập nhật lịch xóa cho tất cả tin nhắn Spam
     */
    private fun updateSpamMessagesSchedule(newOption: String) {
        viewModelScope.launch {
            // TODO: Lấy danh sách tin nhắn Spam từ database
            // val spamMessages = messageRepository.getSpamMessages()
            // spamMessages.forEach { message ->
            //     MessageDeleteUtil.updateMessageDeleteSchedule(
            //         context, message.id, "SPAM", newOption
            //     )
            // }
        }
    }

    private fun saveOtpDeleteOption(value: String) {
        viewModelScope.launch {
            messageDeletePreferences.saveOtpDeleteOption(value)
        }
    }

    private fun saveSpamDeleteOption(value: String) {
        viewModelScope.launch {
            messageDeletePreferences.saveSpamDeleteOption(value)
        }
    }

    fun loadDeleteOptions() {
        viewModelScope.launch {
            // Load từ SharedPreferences
            messageDeletePreferences.getOtpDeleteOption().collect { otpOption ->
                _state.update { it.copy(otpDeleteOption = otpOption) }
            }
        }
        
        viewModelScope.launch {
            messageDeletePreferences.getSpamDeleteOption().collect { spamOption ->
                _state.update { it.copy(spamDeleteOption = spamOption) }
            }
        }
    }
}