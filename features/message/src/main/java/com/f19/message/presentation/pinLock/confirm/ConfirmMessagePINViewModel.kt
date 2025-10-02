package com.f19.message.presentation.pinLock.confirm

import androidx.lifecycle.viewModelScope
import com.f19.message.domain.repository.PINLockRepository
import com.f19.message.presentation.pinLock.BasePinViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ConfirmMessagePINViewModel.Factory::class)
class ConfirmMessagePINViewModel @AssistedInject constructor(
    @Assisted private val setupPin: String,
    private val pinLockRepository: PINLockRepository,
) : BasePinViewModel() {
    private val _validatePinState = Channel<Boolean>()
    val validatePinState = _validatePinState.receiveAsFlow()

    val isEnableBiometric: Boolean
        get() = pinLockRepository.isBiometricAuthenticationEnabled()


    override fun onFinishInputPIN(pin: String) {
        viewModelScope.launch {
            delay(DEBOUND_AFTER_INPUT_FINISH)
            if (pin == setupPin) {
                pinLockRepository.setPIN(pin)
                _validatePinState.send(true)
            } else {
                _validatePinState.send(false)
                resetPinEntered()
            }
        }
    }

    fun enableBiometric() {
        pinLockRepository.toggleBiometricAuthentication(true)
    }

    companion object Companion {
        const val DEBOUND_AFTER_INPUT_FINISH = 300L
    }

    @AssistedFactory
    interface Factory {
        fun create(setupPin: String): ConfirmMessagePINViewModel
    }
}
