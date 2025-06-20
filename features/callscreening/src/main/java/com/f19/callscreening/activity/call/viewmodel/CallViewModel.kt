package com.f19.callscreening.activity.call.viewmodel

import android.telecom.Call
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.callscreening.activity.call.state.CallState
import com.f19.callscreening.activity.call.state.CallUiState
import com.f19.callscreening.extensions.getStateCompat
import com.f19.callscreening.helpers.CallManager
import com.f19.callscreening.helpers.CallManagerListener
import com.f19.callscreening.helpers.SingleCall
import com.f19.callscreening.helpers.TwoCalls
import com.f19.callscreening.helpers.getCallContact
import com.f19.callscreening.model.AudioRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CallViewModel @Inject constructor() : ViewModel(){
    private val _state = MutableStateFlow(CallUiState())
    val state = _state.asStateFlow()

    private var timerJob = viewModelScope.launch {}

    init {
        updateState()

        CallManager.addListener(object : CallManagerListener {
            override fun onStateChanged() {
                updateState()
            }

            override fun onAudioStateChanged(audioState: AudioRoute) {
//                _state.update { it.copy(audioRoute = audioState) }
            }

            override fun onPrimaryCallChanged(call: Call) {
                updateState()
            }
        })
    }

    fun updateState() {
        when (val phoneState = CallManager.getPhoneState()) {
            is SingleCall -> {
                val call = phoneState.call
                updateCallState(call)
                updateHoldState(null)
                updateSingleCallActions(call)
            }
            is TwoCalls -> {
                updateCallState(phoneState.active)
                updateHoldState(phoneState.onHold)
            }
            else -> { /* NoCall — bạn có thể finish Activity hoặc reset UI */ }
        }
        _state.update { it.copy(
            showHelpButton = shouldShowHelp(),
            audioRoute = CallManager.getCallAudioRoute()
        )}
    }

    private fun updateCallState(call: Call) {
        val state = call.getStateCompat()
        val callState = when (state) {
            Call.STATE_RINGING -> CallState.RINGING
            Call.STATE_ACTIVE -> {
//                maybeShowMergeToast(call)
                CallState.ACTIVE.also { startDurationTimer() }
            }
            Call.STATE_DISCONNECTED -> CallState.DISCONNECTED
            Call.STATE_CONNECTING, Call.STATE_DIALING -> CallState.CONNECTING
//            Call.STATE_SELECT_PHONE_ACCOUNT -> CallState.SELECT_ACCOUNT
            else -> CallState.CONNECTING
        }
        _state.value.copy(callState = callState)
    }

    private fun updateHoldState(onHoldCall: Call?) {
        if (onHoldCall != null) {
            getCallContact(appContext, onHoldCall) { contact ->
                _state.update {
                    it.copy(
                        onHoldContactName = getContactNameOrNumber(contact),
                        hasOnHold = true
                    )
                }
            }
        } else {
            _state.update { it.copy(hasOnHold = false) }
        }
    }

    private fun updateSingleCallActions(call: Call) {
        val state = call.getStateCompat()
        val enabled = state in listOf(
            Call.STATE_ACTIVE,
            Call.STATE_DISCONNECTED,
            Call.STATE_DISCONNECTING,
            Call.STATE_HOLDING
        ) && !_state.value.callState.isEnded()
        _state.update {
            it.copy(canHold = enabled, canAddCall = enabled)
        }
    }

    private fun maybeShowMergeToast(call: Call) {
        // giống logic trong Activity cũ về isHelpCallInitiated, hasShownHelpMergeToast, lastCallIdForHelp
    }

    fun startDurationTimer() {
        timerJob.cancel()
        timerJob = viewModelScope.launch {
            while (_state.value.callState == CallState.ACTIVE) {
                delay(1000)
                _state.value = _state.value.copy(callDuration = _state.value.callDuration + 1)
            }
        }
    }

    fun acceptCall() = CallManager.accept()
    fun declineCall() = CallManager.reject()
    fun endCall() = CallManager.reject()
    fun toggleMicrophone() {
//        val muted = !CallManager.isMicMuted()
//        CallManager.setMicMuted(muted)
//        _state.value = _state.value.copy(isMicMuted = muted)
    }
    fun toggleSpeaker() {
//        val speaker = !CallManager.isSpeakerOn()
//        CallManager.setSpeaker(speaker)
//        _state.value = _state.value.copy(isSpeakerOn = speaker)
    }
    fun toggleHold() = Unit // tương tự
    fun mergeCall() = Unit
    fun swapCall() = Unit
    fun addCall() = Unit
    fun pressDialKey(c: Char){
//        CallManager.keypad(c)
    }
    fun toggleDialpad() {
        _state.value = _state.value.copy(showDialpad = !_state.value.showDialpad)
    }
}
