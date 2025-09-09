package com.f19.call_log_all.ui.state

import com.f19.local.model.CallLogEntry
import com.f19.local.model.CallType
import com.f19.model.SIMInfo

data class CallLogAllScreenState(
    val phoneNumber: String = "",
    val contactName: String = "",
    val contactInitial: String = "",
    val contactPhotoUri: String? = null,
    val callLogs: List<CallLogGroup> = emptyList(),
    val sim1CallLogs: List<CallLogGroup> = emptyList(),
    val sim2CallLogs: List<CallLogGroup> = emptyList(),
    val selectedFilter: CallFilter = CallFilter.ALL,
    val selectedCallTypeFilter: CallTypeFilter = CallTypeFilter.ALL,
    val simAccounts: List<SIMInfo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isMenuExpanded: Boolean = false,
    val showCallUiHandle: Boolean = false,
)

data class CallLogGroup(
    val date: String,
    val dateLabel: String,
    val calls: List<CallLogEntry>
)

enum class CallFilter {
    ALL, SIM1, SIM2
}

enum class CallTypeFilter {
    ALL, OUTGOING, INCOMING, MISSED, BLOCKED
}