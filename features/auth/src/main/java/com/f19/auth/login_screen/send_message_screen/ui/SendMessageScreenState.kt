package com.f19.auth.login_screen.send_message_screen.ui

data class SendMessageScreenState(
    val phoneNumber: String = "00000", // Số điện thoại mặc định
    val isLoading: Boolean = false,        // Trạng thái loading
    val error: String? = null,             // Thông báo lỗi
    val successMessage: String? = null     // Thông báo thành công
)