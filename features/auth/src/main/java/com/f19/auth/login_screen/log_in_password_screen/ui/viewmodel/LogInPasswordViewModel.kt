package com.f19.auth.login_screen.log_in_password_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LoginPasswordViewModel : ViewModel() {

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _rememberMe = MutableStateFlow(false)
    val rememberMe: StateFlow<Boolean> = _rememberMe

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun onPhoneNumberChange(value: String) {
        _phoneNumber.value = value
        clearError()
        _errorMessage.value = validatePhone(value)
    }

    fun onPasswordChange(value: String) {
        _password.value = value
        clearError()
        _errorMessage.value = validatePassword(value)
    }

    fun onRememberMeChange(value: Boolean) {
        _rememberMe.value = value
    }

    fun validate(): Boolean {
        val phoneErr = validatePhone(_phoneNumber.value)
        val passErr = validatePassword(_password.value)
        _errorMessage.value = phoneErr ?: passErr
        _isError.value = phoneErr != null || passErr != null
        return _errorMessage.value == null
    }

    fun onLogin() {
        // Nếu cần làm gì thêm trước khi login (call API chẳng hạn)
    }

    private fun validatePhone(value: String): String? =
        when {
            value.isBlank() -> "Không để trống trường thông tin"
            value.length != 10 -> "Số điện thoại phải gồm 10 chữ số"
            value.any { !it.isDigit() } -> "Số điện thoại chỉ chứa chữ số"
            else -> null
        }

    private fun validatePassword(value: String): String? =
        when {
            value.isBlank() -> "Không để trống trường thông tin"
            value.length < 6 -> "Mật khẩu phải ít nhất 6 ký tự"
            else -> null
        }

    private fun clearError() {
        if (_isError.value) _isError.value = false
    }
}

