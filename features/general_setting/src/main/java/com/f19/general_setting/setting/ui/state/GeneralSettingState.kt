package com.f19.general_setting.setting.ui.state

data class GeneralSettingState(
    val isLoading: Boolean = false,         // Trạng thái loading
    val error: String? = null,              // Thông báo lỗi
    val successMessage: String? = null,     // Thông báo thành công
    val isLogoutConfirmed: Boolean = false
)