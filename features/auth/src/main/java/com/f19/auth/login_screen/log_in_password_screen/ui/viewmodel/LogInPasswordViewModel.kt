package com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LoginPasswordViewModel : ViewModel() {

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError

    private val _rememberMe = MutableStateFlow(false)
    val rememberMe: StateFlow<Boolean> = _rememberMe

    fun onPhoneNumberChange(value: String) {
        _phoneNumber.value = value
        _isError.value = value.isBlank() || _password.value.isBlank()
    }

    fun onPasswordChange(value: String) {
        _password.value = value
        _isError.value = value.isBlank() || _phoneNumber.value.isBlank()
    }

    fun onRememberMeChange(value: Boolean) {
        _rememberMe.value = value
    }

    fun onLogin() {
        // Implement logic to attempt login
    }
}
