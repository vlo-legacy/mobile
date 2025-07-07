package com.f19.chat.message_delete.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.message_delete.state.MessageDeleteState
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageDeleteViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MessageDeleteState())
    val state = _state.asStateFlow()

    init {
        loadDeleteOptions()
    }

    fun setOtpDeleteOption(value: String) {
        _state.update { it.copy(otpDeleteOption = value) }
        saveOtpDeleteOption(value)
    }

    fun setSpamDeleteOption(value: String) {
        _state.update { it.copy(spamDeleteOption = value) }
        saveSpamDeleteOption(value)
    }

    private fun saveOtpDeleteOption(value: String) {
        viewModelScope.launch {
            // userSettingRepository.saveOtpDeleteOption(value)
        }
    }

    private fun saveSpamDeleteOption(value: String) {
        viewModelScope.launch {
            // userSettingRepository.saveSpamDeleteOption(value)
        }
    }

    fun loadDeleteOptions() {
        viewModelScope.launch {
            // Giả sử repository trả về giá trị, nếu không thì dùng mặc định
//            val otp = userSettingRepository.getOtpDeleteOption() ?: "1 ngày"
//            val spam = userSettingRepository.getSpamDeleteOption() ?: "1 ngày"
//            _state.update { it.copy(otpDeleteOption = otp, spamDeleteOption = spam) }
        }
    }
}