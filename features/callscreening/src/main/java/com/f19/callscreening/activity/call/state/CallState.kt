package com.f19.callscreening.activity.call.state

enum class CallState { RINGING, CONNECTING, ACTIVE, DISCONNECTED }

data class CallUiState(
    val contactName: String = "",
    val contactNumber: String = "",
    val callState: CallState = CallState.CONNECTING,
    val callDuration: Int = 0,
    val isMicMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val showDialpad: Boolean = false
)