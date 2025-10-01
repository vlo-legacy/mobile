package com.f19.message.presentation.pinLock.unlock

import androidx.lifecycle.viewModelScope
import com.f19.message.domain.repository.PINLockRepository
import com.f19.message.presentation.pinLock.BasePinViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UnlockMessagePinViewModel @Inject constructor(
    private val pinLockRepository: PINLockRepository,
) : BasePinViewModel() {
    private val _validatePinState = Channel<Boolean>()
    val validatePinState = _validatePinState.receiveAsFlow()

    val isEnableBiometric: Boolean
        get() = pinLockRepository.isBiometricAuthenticationEnabled()

    override fun onFinishInputPIN(pin: String) {
        viewModelScope.launch {
            val isValid = pinLockRepository.verifyPIN(pin)
            _validatePinState.send(isValid)
            delay(DEBOUND_VALIDATE)
            if (isValid.not()) resetPinEntered()
        }
    }

    companion object {
        const val DEBOUND_VALIDATE = 300L
    }
}