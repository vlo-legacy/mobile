package com.f19.chat.change_password_mesage.event

sealed class ChangePasswordMessageEvent {
    // Events cho bước xác thực mật khẩu cũ
    data class OnOldPasswordKeyPressed(val value: String) : ChangePasswordMessageEvent() // Khi người dùng nhập số mật khẩu cũ
    object OnOldPasswordBackspace : ChangePasswordMessageEvent() // Khi nhấn phím xóa mật khẩu cũ
    data class VerifyOldPassword(val password: String) : ChangePasswordMessageEvent() // Xác thực mật khẩu cũ
    object ResetOldPassword : ChangePasswordMessageEvent() // Đặt lại trạng thái mật khẩu cũ
    
    // Events cho bước nhập mật khẩu mới
    data class OnNewPasswordKeyPressed(val value: String) : ChangePasswordMessageEvent() // Khi người dùng nhập số mật khẩu mới
    object OnNewPasswordBackspace : ChangePasswordMessageEvent() // Khi nhấn phím xóa mật khẩu mới
    data class SetNewPassword(val password: String) : ChangePasswordMessageEvent() // Lưu mật khẩu mới
    
    // Events cho bước xác nhận mật khẩu mới
    data class OnConfirmKeyPressed(val value: String) : ChangePasswordMessageEvent() // Khi người dùng nhập số xác nhận
    object OnConfirmBackspace : ChangePasswordMessageEvent() // Khi nhấn phím xóa trong bước xác nhận
    object ResetConfirmPassword : ChangePasswordMessageEvent() // Đặt lại trạng thái xác nhận mật khẩu
    
    // Events khác
    data class EnableFingerprint(val enable: Boolean) : ChangePasswordMessageEvent() // Bật/tắt xác thực vân tay
    data class SetError(val error: String) : ChangePasswordMessageEvent()
} 