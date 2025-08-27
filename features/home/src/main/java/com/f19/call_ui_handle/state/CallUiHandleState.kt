package com.f19.call_ui_handle.state

import com.f19.model.SIMInfo


data class CallUiHandleState(
    val simAccounts: List<SIMInfo> = emptyList(),
    val showSelectSim: Boolean? = false,
    var phoneNumber: String = "",
    val isDefaultSimOnly: Boolean = false
)