package com.f19.auth.sign_up_screen.sign_up_otp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpOtpViewModel @Inject constructor(

) : ViewModel() {
    private val _otp = MutableStateFlow("")
    val otp = _otp.asStateFlow()
    private var countdownJob: Job? = null
    private val _countdown = MutableStateFlow(15)
    val countdown = _countdown.asStateFlow()
    private val _time = 10

    fun updateOtp(value: String) {
        _otp.value = value
    }
    fun resetCountdown() {
        _countdown.value = _time
        startCountdown()
    }

    fun resendOtp(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            // Giả lập API gửi lại OTP (thực hiện bất đồng bộ)
            delay(2000)
            val success = true
            if(success){
            }
            onResult(success)
        }
    }

    fun startCountdown() {
        countdownJob?.cancel()

        countdownJob = viewModelScope.launch {
            while (_countdown.value > 0) {
                delay(1000)
                _countdown.value -= 1
            }
        }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        super.onCleared()
    }

}
