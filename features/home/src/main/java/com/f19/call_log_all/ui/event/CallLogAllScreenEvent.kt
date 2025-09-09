package com.f19.call_log_all.ui.event

import com.f19.call_log_all.ui.state.CallFilter

sealed class CallLogAllScreenEvent {
    data class LoadCallLogs(val phoneNumber: String) : CallLogAllScreenEvent()
    data class FilterChanged(val filter: CallFilter) : CallLogAllScreenEvent()
    object NavigateBack : CallLogAllScreenEvent()
    object OpenMenu : CallLogAllScreenEvent()
    object CloseMenu : CallLogAllScreenEvent()
    
    // Dropdown menu events
    object SetUpPageOutgoing : CallLogAllScreenEvent()
    object SetUpPageIncoming : CallLogAllScreenEvent()
    object SetUpPageMissed : CallLogAllScreenEvent()
    object SetUpPageBlocked : CallLogAllScreenEvent()
    object ResetCallTypeFilter : CallLogAllScreenEvent()
    object StartCall : CallLogAllScreenEvent()
}