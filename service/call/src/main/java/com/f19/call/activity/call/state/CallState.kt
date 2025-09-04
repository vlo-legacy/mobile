package com.f19.call.activity.call.state

import com.f19.call.model.CallContact

enum class CallState { RINGING, CONNECTING, ACTIVE, DISCONNECTED }

data class CallUiState(
    val callState: CallState = CallState.CONNECTING,
    var isSpamPhone: Boolean = false,
    val callDuration: Int = 0,
    val isMicMuted: Boolean = false,
    var isMicrophoneOff: Boolean = false,
    var isSpeakerOn: Boolean = false,
    val showDialpad: Boolean = false,
    val contact: CallContact? = null,
    val isInPictureInPictureMode: Boolean = false,
    val countryName: String?=null
)