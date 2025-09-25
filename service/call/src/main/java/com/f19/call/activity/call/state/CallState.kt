package com.f19.call.activity.call.state

import com.f19.call.model.CallContact
import com.f19.call.model.SpamResult
import com.f19.model.SIMInfo

enum class CallState { RINGING, CONNECTING, ACTIVE, HOLDING, DISCONNECTED }

data class CallUiState(
    val callState: CallState = CallState.CONNECTING,
    var isSpamPhone: Boolean = false,
    val callDuration: Int = 0,
    var isMicrophoneOff: Boolean = false,
    var isSpeakerOn: Boolean = false,
    val showDialpad: Boolean = false,
    val dialpadText: String = "",
    val showAudioRouteBottomSheet: Boolean = false,
    val showMoreOptionsBottomSheet: Boolean = false,
    val contact: CallContact? = null,
    val isInContacts: Boolean = false,
    val isInPictureInPictureMode: Boolean = false,
    val countryName: String?=null,
    val isOnHold:Boolean = false,
    val controlsSingleCall:Boolean = false,
    val controlsTwoCalls:Boolean = false,
    val spamResult:SpamResult?=null,
    val isLogin:Boolean = false,
    val simAccounts: List<SIMInfo> = emptyList(),
    val showCallUiHandle: Boolean? = false,
    val isBlock: Boolean = false,
)