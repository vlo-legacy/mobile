package com.f19.message.presentation.pinLock

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

abstract class BasePinViewModel : ViewModel() {
    private val _pinEntered = MutableStateFlow("")
    val pinEntered = _pinEntered.asStateFlow()

    fun resetPinEntered() {
        _pinEntered.value = ""
    }

    protected abstract fun onFinishInputPIN(pin: String)

    fun onDigitPressed(digit: String) {
        if (pinEntered.value.length < PINConstants.PIN_LENGTH) {
            val newValue = pinEntered.value + digit
            _pinEntered.update { newValue }
            if (newValue.length == PINConstants.PIN_LENGTH) {
                onFinishInputPIN(newValue)
            }
        }
    }

    fun onDelete() {
        if (pinEntered.value.isEmpty()) return

        _pinEntered.update { it.dropLast(1) }
    }
}