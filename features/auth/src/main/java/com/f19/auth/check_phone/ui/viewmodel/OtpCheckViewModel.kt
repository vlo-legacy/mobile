package com.f19.auth.check_phone.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CheckPhoneViewModel : ViewModel() {
    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber = _phoneNumber.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private var requestJob: Job? = null

    fun updatePhoneNumber(value: String) {
        _phoneNumber.value = value
    }

    fun requestOtp(phoneNumber: String, onResult: (Boolean) -> Unit) {
        if (phoneNumber.isEmpty() || phoneNumber.length < 9) {
            onResult(false)
            return
        }

        _isLoading.value = true
        requestJob?.cancel()

        requestJob = viewModelScope.launch {
            // Simulate API call to request OTP
            delay(2000)
            val success = true // Assume success for now
            _isLoading.value = false
            onResult(success)
        }
    }

    override fun onCleared() {
        requestJob?.cancel()
        super.onCleared()
    }
}