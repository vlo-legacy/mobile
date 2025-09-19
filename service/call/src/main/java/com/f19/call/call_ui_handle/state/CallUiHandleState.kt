package com.f19.call_ui_handle.state

import com.f19.model.SIMInfo

enum class CallUiMode {
    NONE,           // Không hiển thị dialog nào
    CALL_WITH_SIM,  // Gọi điện với chọn SIM
    SET_DEFAULT_SIM // Chỉ cài đặt SIM mặc định
}

data class CallUiHandleState(
    val mode: CallUiMode = CallUiMode.NONE,
    val simAccounts: List<SIMInfo> = emptyList(),
    val showSelectSim: Boolean? = false,
    val showSetDefaultSim: Boolean? = false,
    var phoneNumber: String = "",
)