package com.f19.call_log_all.ui.event

import com.f19.call_log_all.ui.state.CallFilter

sealed class CallLogAllScreenEvent {
    data class LoadCallLogs(val phoneNumber: String) : CallLogAllScreenEvent()
    data class FilterChanged(val filter: CallFilter) : CallLogAllScreenEvent()
    object NavigateBack : CallLogAllScreenEvent()
    object OpenMenu : CallLogAllScreenEvent()
}