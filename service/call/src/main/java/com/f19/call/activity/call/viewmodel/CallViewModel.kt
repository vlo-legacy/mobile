package com.f19.call.activity.call.viewmodel

import android.app.KeyguardManager
import android.content.Context
import android.content.Context.KEYGUARD_SERVICE
import android.content.Intent
import android.net.Uri
import android.telecom.Call
import android.telecom.CallAudioState
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.activity.call.state.CallState
import com.f19.call.activity.call.state.CallUiState
import com.f19.call.extensions.audioManager
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getCallDuration
import com.f19.call.extensions.getStateCompat
import com.f19.call.extensions.hasReadSmsPermission
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.extensions.isScreenLocked
import com.f19.call.extensions.showToast
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.helpers.CallManager
import com.f19.call.helpers.CallManagerListener
import com.f19.call.helpers.CallUtils
import com.f19.call.helpers.SingleCall
import com.f19.call.helpers.SpamHelper
import com.f19.call.helpers.TwoCalls
import com.f19.call.helpers.getCallContact
import com.f19.call.model.AudioRoute
import com.f19.common.constants.Destination
import com.f19.common.utils.PhoneUtil
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.domain.usecase.search.impl.SearchPhoneUseCase
//import com.f19.l10n.R
import com.f19.local.repository.UserSettingLocalRepository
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

@HiltViewModel
class CallViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val searchPhoneUseCase: SearchPhoneUseCase,
    private val userSettingRepository: UserSettingLocalRepository,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val getBlockedCountriesUseCase:GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase:GetBlockedSerialPhoneNumbersUseCase,
) : ViewModel() {

    init {
        checkLoginStatus()
    }

    private val blockedContactManager = BlockedContactManager(context, getBlockedContactsUseCase,getBlockedCountriesUseCase,getBlockedSerialPhoneNumbersUseCase)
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

    var onEnableProximity: (() -> Unit)? = null
    var onDisableProximity: (() -> Unit)? = null
    fun checkLoginStatus(){
        viewModelScope.launch {
            val userSetting = userSettingRepository.getUserSetting().firstOrNull()
            val sessionToken = userSetting?.sessionToken

            _state.update { it.copy(isLogin = sessionToken.isNullOrEmpty()==false) }
        }
    }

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
                updateCallOnHoldState(null)
            }

            is TwoCalls -> {
                updateCallState(phoneState.active)
                updateCallOnHoldState(phoneState.onHold)
            }

            else -> {

            }
        }
    }

    fun getCallBackgroundRes(): Int {
        return if (state.value.isSpamPhone) {
            when (state.value.callState) {
                CallState.RINGING -> R.drawable.outgoing_call_spam_background
                CallState.ACTIVE -> R.drawable.outgoing_call_spam_background
                CallState.HOLDING -> R.drawable.outgoing_call_spam_background
                else -> R.drawable.vlo_call_lock_spam_back_ground
            }
        } else {
            when (state.value.callState) {
                CallState.RINGING -> R.drawable.outgoing_call_background
                CallState.ACTIVE -> R.drawable.outgoing_call_background
                CallState.HOLDING -> R.drawable.outgoing_call_background
                else -> R.drawable.vlo_call_lock_back_ground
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
            Call.STATE_HOLDING -> CallState.HOLDING
            else -> {
                CallState.CONNECTING
            }
        }

//        _state.value = _state.value.copy(callState = callState)
        _state.update { it.copy(callState = callState) }

        if (callState == CallState.DISCONNECTED&&context.isScreenLocked()) {
            viewModelScope.launch {
                _eventFinishCall.emit(Unit)
            }
        }

    }

    fun closeCallScreen(){
        viewModelScope.launch {
            _eventFinishCall.emit(Unit)
        }
    }

    fun updateCallAudioState(route: AudioRoute?) {
        if (route != null) {
            _state.update {
                it.copy(
                    isMicrophoneOff = context.audioManager.isMicrophoneMute,
                    isSpeakerOn = route == AudioRoute.SPEAKER
                )
            }

            if (route == AudioRoute.SPEAKER) {
                onDisableProximity?.invoke()
            } else {
                onEnableProximity?.invoke()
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

            val spamResult = SpamHelper(context, searchPhoneUseCase).checkSpamSync(
                standardizedNumber,
                contact.number
            )
//            val avatar = if (!call.isConference()) contact.photoUri else null
            val countryName = PhoneUtil.getCountryNameFromPhone(contact.number)
            val isInContacts =
                context.isPhoneInContacts(contact.number)
            _state.update {
                it.copy(
                    contact = callContact,
                    isSpamPhone = spamResult.isSpam,
                    spamResult=spamResult,
                    countryName = countryName,
                    isInContacts=isInContacts,
                )
            }
        }

        checkBlock(_state.value.contact?.number ?: "")
    }

    private fun checkBlock(number:String){
        viewModelScope.launch {
            val isInBlock = blockedContactManager.isPhoneInBlock(number)

            _state.update {
                it.copy(
                    isBlock = isInBlock
                )
            }
        }
    }

    private fun updateCallOnHoldState(call: Call?) {
        val hasCallOnHold = call != null
        _state.update {
            it.copy(
                controlsSingleCall = !hasCallOnHold,
                controlsTwoCalls = hasCallOnHold
            )
        }
        Log.d("controlsSingleCall", "${!hasCallOnHold}")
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
        onDisableProximity?.invoke()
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
            val newRoute =
                if (isSpeakerOn) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_WIRED_OR_EARPIECE
            CallManager.setAudioRoute(newRoute)
        }
    }

    fun toggleHold() {
        val isOnHold = CallManager.toggleHold()
//        _state.value = _state.value.copy(isOnHold = isOnHold)
        _state.update { it.copy(isOnHold = isOnHold) }
    }

    fun mergeCall() {
        CallManager.merge()
    }


    fun swapCall() {
        CallManager.swap()
    }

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

    fun onRecall(){
        _state.update {
            it.copy(
                showCallUiHandle = true,
            )
        }
    }

    fun onCallUiHandleDismiss() {
        _state.update { it.copy(showCallUiHandle = false) }
    }

    fun removeBlockedContact(phone: String) {
        if((_state.value.isLogin)){
            blockedContactManager.removeBlockedContact(
                phone = phone,
                coroutineScope = viewModelScope,
                onLoading = {
                },
                onSuccess = {
                    _state.update { it.copy( isBlock = !it.isBlock) }
                },
                onError = { e ->
                }
            )
        }else{
            context.showToast(
                message = "Vui lòng đăng nhập để sử dụng tính năng"
            )
        }
    }

    fun createBlockedVloContact(
        name: String? = null,
        phone: String? = null,
        address: String? = null,
        company: String? = null,
        birthday: String? = null,
        email: String? = null,
        note: String? = null,
    ) {
        context.showToast(
            message = "Vui lòng đăng nhập để sử dụng tính năng"
        )
        if(_state.value.isLogin){
            blockedContactManager.createBlockedContactFromPhone(
                phone = phone.toString(),
                name = name.toString(),
                coroutineScope = viewModelScope,
                onLoading = {
                },
                onSuccess = {
                    _state.update {
                        it.copy(
                            isBlock = !it.isBlock,
                        )
                    }
                },
                onError = { e ->
                }
            )
        }else{
            context.showToast(
                message = "Vui lòng đăng nhập để sử dụng tính năng"
            )
        }
    }

    fun onMessage(){
        val phoneNumber = _state.value.contact?.number
        if (phoneNumber?.isNotBlank() != true) {
            Log.w("CallViewModel", "onMessage: Phone number is empty or null")
            return
        }

        try {
            val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = "sms:$phoneNumber".toUri()
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            
            if (_state.value.isLogin) {
                if(context.hasReadSmsPermission()){
                    val deepLinkUri = "vlo_app://${Destination.HomeContainer.path}/${phoneNumber}"
                    val messageIntent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri()).apply {
                        setPackage(context.packageName)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(messageIntent)
                }
                else{
                    context.startActivity(smsIntent)
                }
            } else {
                context.showToast(
                    message = "Vui lòng đăng nhập để sử dụng tính năng"
                )
            }
            
        } catch (e: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = "sms:$phoneNumber".toUri()
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(fallbackIntent)
            } catch (fallbackException: Exception) {
            }
        }
    }

    fun onAddContrast(){
        val phoneNumber = _state.value.contact?.number
        if (phoneNumber?.isNotBlank() != true) {
            Log.w("CallViewModel", "onAddContrast: Phone number is empty or null")
            return
        }

        if (_state.value.isLogin) {
            try {
                val deepLinkUri = "vlo_app://${Destination.AddContact.path}/${phoneNumber}/${true}"
                val intent = Intent(Intent.ACTION_VIEW, deepLinkUri.toUri()).apply {
                    setPackage(context.packageName)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                Log.d("CallViewModel", "onAddContrast: Opening add contact screen for logged in user")
            } catch (e: Exception) {
                Log.e("CallViewModel", "onAddContrast: Failed to open add contact screen", e)
            }
        } else {
            context.showToast(
                message = "Vui lòng đăng nhập để sử dụng tính năng"
            )
        }
    }
}