package com.f19.chat.change_password_mesage.state

data class ChangePasswordMessageState(
    val oldPassword: String = "", // Mật khẩu cũ đang nhập (4 chữ số)
    val isOldPasswordVerified: Boolean = false, // Trạng thái xác thực mật khẩu cũ thành công
    val newPassword: String = "", // Mật khẩu mới đang nhập (4 chữ số)
    val isNewPasswordSet: Boolean = false, // Trạng thái mật khẩu mới đã được đặt
    val error: String? = null, // Thông báo lỗi (nếu có)
    val isFingerprintEnabled: Boolean = false, // Trạng thái xác thực vân tay (tùy chọn)
    
    // Fields cho bước xác nhận mật khẩu mới
    val confirmPassword: String = "", // Mật khẩu xác nhận đang nhập
    val isPasswordConfirmed: Boolean = false // Trạng thái xác nhận mật khẩu thành công
) 