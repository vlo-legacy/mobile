package com.f19.chat.create_password_mesage.event

sealed class CreatePasswordMessageEvent {
    data class OnKeyPressed(val value: String) : CreatePasswordMessageEvent() // Khi người dùng nhập số
    object OnBackspace : CreatePasswordMessageEvent() // Khi nhấn phím xóa
    data class SetPassword(val password: String) : CreatePasswordMessageEvent() // Lưu mật khẩu
    data class EnableFingerprint(val enable: Boolean) : CreatePasswordMessageEvent() // Bật/tắt xác thực vân tay
    object ResetPassword : CreatePasswordMessageEvent() // Đặt lại trạng thái mật khẩu
    data class SetError(val error: String) : CreatePasswordMessageEvent()
    
    // Events cho bước xác nhận mật khẩu
    data class OnConfirmKeyPressed(val value: String) : CreatePasswordMessageEvent() // Khi người dùng nhập số xác nhận
    object OnConfirmBackspace : CreatePasswordMessageEvent() // Khi nhấn phím xóa trong bước xác nhận
    object ResetConfirmPassword : CreatePasswordMessageEvent() // Đặt lại trạng thái xác nhận mật khẩu
}