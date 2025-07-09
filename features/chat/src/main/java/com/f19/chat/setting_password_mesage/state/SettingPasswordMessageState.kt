package com.f19.chat.setting_password_mesage.state

data class SettingPasswordMessageState(
    val password: String = "", // Mật khẩu hiện tại đang nhập (4 chữ số)
    val isPasswordSet: Boolean = false, // Trạng thái xác nhận mật khẩu đã được đặt
    val error: String? = null, // Thông báo lỗi (nếu có)
    val isFingerprintEnabled: Boolean = false ,// Trạng thái xác thực vân tay (tùy chọn)
    val isLoading: Boolean = true
)