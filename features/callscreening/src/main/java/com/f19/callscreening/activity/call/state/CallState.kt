package com.f19.callscreening.activity.call.state

import com.f19.callscreening.model.CallContact

enum class CallState { RINGING, CONNECTING, ACTIVE, DISCONNECTED }

data class CallUiState(
    val callState: CallState = CallState.CONNECTING,
    val callDuration: Int = 0,
    val isMicMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val showDialpad: Boolean = false,
    val contact: CallContact? = null,
)