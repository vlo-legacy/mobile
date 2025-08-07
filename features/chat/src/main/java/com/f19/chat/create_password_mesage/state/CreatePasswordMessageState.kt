package com.f19.chat.create_password_mesage.state

data class CreatePasswordMessageState(
    val password: String = "", // Mật khẩu hiện tại đang nhập (4 chữ số)
    val isPasswordSet: Boolean = false, // Trạng thái xác nhận mật khẩu đã được đặt
    val error: String? = null, // Thông báo lỗi (nếu có)
    val isFingerprintEnabled: Boolean = false, // Trạng thái xác thực vân tay (tùy chọn)
    
    // Fields cho bước xác nhận mật khẩu
    val confirmPassword: String = "", // Mật khẩu xác nhận đang nhập
    val isPasswordConfirmed: Boolean = false // Trạng thái xác nhận mật khẩu thành công
)