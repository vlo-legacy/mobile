package com.f19.call.activity.call.viewmodel

import android.content.Context
import android.telecom.Call
import android.telecom.CallAudioState
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.activity.call.state.CallState
import com.f19.call.activity.call.state.CallUiState
import com.f19.call.extensions.audioManager
import com.f19.call.extensions.getCallDuration
import com.f19.call.extensions.getStateCompat
import com.f19.call.extensions.isConference
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.CallManagerListener
import com.f19.call.helpers.SingleCall
import com.f19.call.helpers.SpamHelper
import com.f19.call.helpers.TwoCalls
import com.f19.call.helpers.getCallContact
import com.f19.call.model.AudioRoute
import com.f19.common.utils.PhoneUtil
import com.f19.domain.usecase.search.SearchPhoneUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.f19.resource.R
@HiltViewModel
class CallViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val searchPhoneUseCase: SearchPhoneUseCase
) : ViewModel(){
    private val _state = MutableStateFlow(CallUiState())
    val state = _state.asStateFlow()

    private var durationJob: Job? = null

    private val _eventFinishCall = MutableSharedFlow<Unit>()
    val eventFinishCall = _eventFinishCall.asSharedFlow()
    
    private val _eventEnterPiP = MutableSharedFlow<Unit>()
    val eventEnterPiP = _eventEnterPiP.asSharedFlow()
    
    // Flag để theo dõi việc user đã yêu cầu PiP mode
    private var _userRequestedPiP = MutableStateFlow(false)
    val userRequestedPiP = _userRequestedPiP.asStateFlow()

    // Flag để theo dõi việc user đang xem profile
    private var _isViewingProfile = MutableStateFlow(false)
    val isViewingProfile = _isViewingProfile.asStateFlow()


    var onEnableProximity: (() -> Unit)? = null
    var onDisableProximity: (() -> Unit)? = null

    val callCallback = object : CallManagerListener {
        override fun onStateChanged() {
            updateState()
        }

        override fun onAudioStateChanged(audioState: AudioRoute) {
            updateCallAudioState(audioState)
        }

        override fun onPrimaryCallChanged(call: Call) {
            updateState()
            updateCallContactInfo(call)
        }
    }

    fun updateState() {
        when (val phoneState = CallManager.getPhoneState()) {
            is SingleCall -> {

                updateCallState(phoneState.call)
//                updateHoldState(null)
//                updateSingleCallActions(call)
            }
            is TwoCalls -> {
                updateCallState(phoneState.active)
                updateHoldState(phoneState.onHold)
            }
            else -> { /* NoCall — bạn có thể finish Activity hoặc reset UI */ }
        }
//        _state.value.copy(
//            showHelpButton = shouldShowHelp(),
//            audioRoute = CallManager.getCallAudioRoute()
//        )
    }

    fun getCallBackgroundRes(): Int {
        return if (state.value.isSpamPhone) {
            when (state.value.callState) {
                CallState.RINGING -> R.drawable.outgoing_call_spam_background
                CallState.ACTIVE  -> R.drawable.outgoing_call_spam_background
                else              -> R.drawable.vlo_call_lock_spam_back_ground
            }
        } else {
            when (state.value.callState) {
                CallState.RINGING -> R.drawable.outgoing_call_background
                CallState.ACTIVE  -> R.drawable.outgoing_call_background
                else              -> R.drawable.vlo_call_lock_back_ground
            }
        }
    }

    private fun updateCallState(call: Call) {
        val state = call.getStateCompat()
        val callState = when (state) {
            Call.STATE_RINGING -> CallState.RINGING
            Call.STATE_ACTIVE -> CallState.ACTIVE
            Call.STATE_DISCONNECTED -> CallState.DISCONNECTED
            Call.STATE_CONNECTING, Call.STATE_DIALING -> CallState.CONNECTING
            else ->{
                CallState.CONNECTING
            }
        }

        _state.value = _state.value.copy(callState = callState,)

        if (callState == CallState.DISCONNECTED) {
            viewModelScope.launch {
                _eventFinishCall.emit(Unit)
            }
        }

//        updateCallAudioState(CallManager.getCallAudioRoute())
    }

    fun updateCallAudioState(route: AudioRoute?) {
        if (route != null) {
            _state.update { it.copy(isMicrophoneOff = context.audioManager.isMicrophoneMute,isSpeakerOn=route == AudioRoute.SPEAKER) }

            if (route == AudioRoute.SPEAKER) {
                onDisableProximity
            } else {
                onEnableProximity
            }
        }
    }

    fun updateCallContactInfo(call: Call?) {
        getCallContact(context, call) { contact ->
            if (call != CallManager.getPrimaryCall()) {
                return@getCallContact
            }
            val callContact = contact
            val standardizedNumber = contact.number.toStandardPhoneNumber()

            val spamResult = SpamHelper(context, searchPhoneUseCase).checkSpamSync(standardizedNumber,contact.number)
//            val avatar = if (!call.isConference()) contact.photoUri else null
            val countryName = PhoneUtil.getCountryNameFromPhone(contact.number)
            _state.update { it.copy(contact = callContact, isSpamPhone = spamResult.isSpam,countryName=countryName) }
//            _state.update { it.copy(contact = callContact, isSpamPhone = spamResult.isSpam,) }
            Log.d("isSpamPhone", spamResult.isBlocked.toString())
//            runOnUiThread {
//                updateOtherPersonsInfo(avatar)
//                checkCalledSIMCard()
//            }
        }
    }

    private fun updateHoldState(onHoldCall: Call?) {
//        if (onHoldCall != null) {
//            getCallContact(appContext, onHoldCall) { contact ->
//                _state.update {
//                    it.copy(
//                        onHoldContactName = getContactNameOrNumber(contact),
//                        hasOnHold = true
//                    )
//                }
//            }
//        } else {
//            _state.update { it.copy(hasOnHold = false) }
//        }
    }

//    private fun updateSingleCallActions(call: Call) {
//        val state = call.getStateCompat()
//        val enabled = state in listOf(
//            Call.STATE_ACTIVE,
//            Call.STATE_DISCONNECTED,
//            Call.STATE_DISCONNECTING,
//            Call.STATE_HOLDING
//        ) && !_state.value.callState.isEnded()
//        _state.update {
//            it.copy(canHold = enabled, canAddCall = enabled)
//        }
//    }

    private fun maybeShowMergeToast(call: Call) {
        // giống logic trong Activity cũ về isHelpCallInitiated, hasShownHelpMergeToast, lastCallIdForHelp
    }

    fun startDurationTimer() {
        // Hủy job cũ nếu có
        durationJob?.cancel()
        durationJob = viewModelScope.launch {
            while (isActive && _state.value.callState == CallState.ACTIVE) {
                delay(1000)
                val duration = CallManager.getPrimaryCall().getCallDuration() // cập nhật từ call
                _state.update { it.copy(callDuration = duration) }
            }
        }
    }

    fun stopDurationTimer() {
        durationJob?.cancel()
    }

    fun acceptCall() = CallManager.accept()
    fun declineCall() = CallManager.reject()
    fun endCall() {
        CallManager.reject()
        onDisableProximity
    }
    fun toggleMicrophone() {
        _state.update { it.copy(isMicrophoneOff = !it.isMicrophoneOff) }
        context.audioManager.isMicrophoneMute = _state.value.isMicrophoneOff
        CallManager.inCallService?.setMuted(_state.value.isMicrophoneOff)
    }
    
    fun toggleMute() {
        toggleMicrophone() // Sử dụng lại logic từ toggleMicrophone
    }
    fun toggleSpeaker() {
        val supportAudioRoutes = CallManager.getSupportedAudioRoutes()
        if (supportAudioRoutes.contains(AudioRoute.BLUETOOTH)) {
//            createOrUpdateAudioRouteChooser(supportAudioRoutes)
        } else {
            val isSpeakerOn = !_state.value.isSpeakerOn
            val newRoute = if (isSpeakerOn) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_WIRED_OR_EARPIECE
            CallManager.setAudioRoute(newRoute)
        }
    }
    fun toggleHold() {
        val isOnHold = CallManager.toggleHold()
        _state.value = _state.value.copy(isOnHold = isOnHold,)
    }
    fun mergeCall() = Unit
    fun swapCall() = Unit
    fun addCall() = Unit
    fun pressDialKey(key: String) {
        // Gửi phím DTMF
        CallManager.keypad(key.last())
        // Cập nhật text trong dialpad
        _state.update { it.copy(dialpadText = it.dialpadText + key) }
    }
    
    fun deleteDialpadText() {
        val currentText = _state.value.dialpadText
        if (currentText.isNotEmpty()) {
            _state.update { it.copy(dialpadText = currentText.dropLast(1)) }
        }
    }
    
    fun clearDialpadText() {
        _state.update { it.copy(dialpadText = "") }
    }
    
    fun updateDialpadText(text: String) {
        _state.update { it.copy(dialpadText = text) }
    }
    
    fun showDialpad() {
        _state.update { it.copy(showDialpad = true) }
    }
    
    fun hideDialpad() {
        _state.update { it.copy(showDialpad = false) }
    }
    
    fun showAudioRouteBottomSheet() {
        _state.update { it.copy(showAudioRouteBottomSheet = true) }
    }
    
    fun hideAudioRouteBottomSheet() {
        _state.update { it.copy(showAudioRouteBottomSheet = false) }
    }
    
    fun showMoreOptionsBottomSheet() {
        _state.update { it.copy(showMoreOptionsBottomSheet = true) }
    }
    
    fun hideMoreOptionsBottomSheet() {
        _state.update { it.copy(showMoreOptionsBottomSheet = false) }
    }
    
    fun setInPictureInPictureMode(isInPiP: Boolean) {
        _state.update { it.copy(isInPictureInPictureMode = isInPiP) }
    }
    
    fun getContactName(): String {
        return _state.value.contact?.name ?: "Unknown"
    }
    
//    /**
//     * Yêu cầu CallActivity vào PiP mode
//     */
//    fun enterPiPMode() {
//        Log.d("CallViewModel", "Request to enter PiP mode - current call state: ${_state.value.callState}")
//        // Chỉ gửi event nếu cuộc gọi vẫn đang hoạt động
//        if (_state.value.callState != CallState.DISCONNECTED) {
//            _userRequestedPiP.value = true
//            Log.d("CallViewModel", "Setting userRequestedPiP flag to true")
//            _eventEnterPiP.tryEmit(Unit)
//            Log.d("CallViewModel", "Emitted PiP event")
//        } else {
//            Log.w("CallViewModel", "Cannot enter PiP mode - call already ended")
//        }
//    }
    
//    /**
//     * Yêu cầu CallActivity vào PiP mode khi navigate đến ViewProfile
//     */
//    fun enterPiPModeForNavigation() {
//        Log.d("CallViewModel", "Request to enter PiP mode for navigation to ViewProfile")
//        Log.d("CallViewModel", "Current call state: ${_state.value.callState}")
//        _isViewingProfile.value = true // Đánh dấu user đang xem profile
//        enterPiPMode()
//    }
//
//    /**
//     * Reset flag khi PiP mode đã được kích hoạt
//     */
//    fun resetUserRequestedPiP() {
//        Log.d("CallViewModel", "Resetting userRequestedPiP flag to false")
//        _userRequestedPiP.value = false
//    }
//
//    /**
//     * Reset flag khi user thoát khỏi profile
//     */
//    fun resetViewingProfile() {
//        Log.d("CallViewModel", "Resetting isViewingProfile flag to false")
//        _isViewingProfile.value = false
//    }
//

}
