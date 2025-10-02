package com.f19.message.presentation.pinLock.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.message.domain.repository.PINLockRepository
import com.f19.message.presentation.pinLock.BasePinViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingMessagePINViewModel @Inject constructor(
    private val repository: PINLockRepository,
) : ViewModel() {
    private val _isEnabledPIN = MutableStateFlow(repository.isPINLockEnabled())
    val isEnabledPIN = _isEnabledPIN.asStateFlow()

    private val _isEnabledBiometric = MutableStateFlow(repository.isBiometricAuthenticationEnabled())
    val isEnabledBiometric = _isEnabledBiometric.asStateFlow()

    fun togglePINLock(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                _isEnabledPIN.value = true
            } else {
                repository.disablePINLock()
                _isEnabledPIN.value = false
            }
        }
    }

    fun toggleBiometricAuthentication(enabled: Boolean) {
        viewModelScope.launch {
            _isEnabledBiometric.value = enabled
            repository.toggleBiometricAuthentication(enabled)
        }
    }
}
