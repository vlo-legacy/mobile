package com.f19.message.presentation.pinLock.setup

import androidx.lifecycle.viewModelScope
import com.f19.message.presentation.pinLock.BasePinViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class SetupMessagePINViewModel : BasePinViewModel() {
    private val _isFinishInputPin = Channel<String>()
    val isFinishInputPin = _isFinishInputPin.receiveAsFlow()

    override fun onFinishInputPIN(pin: String) {
        viewModelScope.launch {
            delay(DEBOUND_AFTER_INPUT_FINISH)
            _isFinishInputPin.send(pin)
        }
    }

    companion object {
        const val DEBOUND_AFTER_INPUT_FINISH = 200L
    }
}
