package com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LoginOtpViewModel : ViewModel() {

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Xử lý thay đổi số điện thoại
    fun onPhoneNumberChange(value: String) {
        _phoneNumber.value = value
        // Khi có sự thay đổi, xóa lỗi
        if (_isError.value) {
            _isError.value = false
        }
        // Kiểm tra lỗi mới
        _errorMessage.value = when {
            value.isBlank() -> "Không để trống trường thông tin"
            value.length != 10 -> "Số điện thoại phải gồm 10 chữ số"
            value.any { char -> !char.isDigit() } -> "Số điện thoại chỉ chứa chữ số"
            else -> null
        }
    }

    // Xử lý mất focus
    fun onPhoneFocusLost() {
        _isError.value = _phoneNumber.value.isBlank() || _errorMessage.value != null
    }
}