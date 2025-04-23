package com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LoginOtpViewModel : ViewModel() {

    private val _phoneNumber = MutableStateFlow("0386113225")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError

    fun onPhoneNumberChange(value: String) {
        _phoneNumber.value = value
        _isError.value = value.isBlank()
    }

    fun onPhoneFocusLost() {
        _isError.value = _phoneNumber.value.isBlank()
    }
}