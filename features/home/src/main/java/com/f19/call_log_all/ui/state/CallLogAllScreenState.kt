package com.f19.call_log_all.ui.state

import com.f19.local.model.CallLogEntry

data class CallLogAllScreenState(
    val contactName: String = "",
    val contactInitial: String = "",
    val contactPhotoUri: String? = null,
    val callLogs: List<CallLogGroup> = emptyList(),
    val sim1CallLogs: List<CallLogGroup> = emptyList(),
    val sim2CallLogs: List<CallLogGroup> = emptyList(),
    val selectedFilter: CallFilter = CallFilter.ALL,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class CallLogGroup(
    val date: String,
    val dateLabel: String,
    val calls: List<CallLogEntry>
)

enum class CallFilter {
    ALL, SIM1, SIM2
}