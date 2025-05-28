package com.f19.auth.login_screen.sent_otp_screen.ui

data class SentOtpScreenState(
    val phoneNumber: String = "0386113227", // Số điện thoại mặc định
    val isLoading: Boolean = false,        // Trạng thái loading
    val error: String? = null,             // Thông báo lỗi
    val successMessage: String? = null     // Thông báo thành công
)