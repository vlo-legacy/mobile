package com.f19.auth.login_screen.send_message_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.f19.auth.login_screen.send_message_screen.ui.SendMessageScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SendMessageViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(SendMessageScreenState())
    val state = _state.asStateFlow()

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun sendOtp(onSuccess: () -> Unit) {
        val phoneNumber = _state.value.phoneNumber
        if (phoneNumber.isEmpty() || !phoneNumber.matches(Regex("\\d{10}"))) {
            _state.update { it.copy(error = "Số điện thoại không hợp lệ") }
            return
        }

        // Giả lập quá trình gửi OTP
        _state.update { it.copy(isLoading = true, error = null) }
        // Giả lập thành công
        _state.update {
            it.copy(
                isLoading = false,
                error = null,
                successMessage = "Đã gửi OTP thành công!"
            )
        }
        onSuccess()
    }
}