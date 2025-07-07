package com.f19.chat.create_password_mesage.state

data class CreatePasswordMessageState(
    val isLoading: Boolean = false,
    val isLocked: Boolean = false, // Đã thiết lập khoá hay chưa
    val error: String? = null,
    val password: String = ""
)