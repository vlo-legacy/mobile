package com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class OtpCheckViewModel : ViewModel() {
    private val _otp = MutableStateFlow("")
    val otp = _otp.asStateFlow()

    private val _countdown = MutableStateFlow(90)
    val countdown = _countdown.asStateFlow()

    private val _isError = MutableStateFlow(false)
    val isError = _isError.asStateFlow()

    fun updateOtp(value: String) {
        _otp.value = value
    }

    fun markError(isError: Boolean) {
        _isError.value = isError
    }

    fun resetCountdown() {
        _countdown.value = 90
    }

    fun decreaseCountdown() {
        if (_countdown.value > 0) {
            _countdown.value = _countdown.value - 1
        }
    }
}
