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

    fun onPhoneNumberChange(value: String) {
        _phoneNumber.value = value
        clearError()
        _errorMessage.value = validatePhone(value)
    }

    fun validate(): Boolean {
        val error = validatePhone(_phoneNumber.value)
        _errorMessage.value = error
        _isError.value = error != null
        return error == null
    }

    private fun validatePhone(value: String): String? =
        when {
            value.isBlank() -> "Không để trống trường thông tin"
            value.length != 10 -> "Số điện thoại phải gồm 10 chữ số"
            value.any { !it.isDigit() } -> "Số điện thoại chỉ chứa chữ số"
            else -> null
        }

    private fun clearError() {
        if (_isError.value) _isError.value = false
    }
}
