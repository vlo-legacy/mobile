package com.f19.chat.message_lock.state

data class MessageLockState(
    val isLoading: Boolean = false,
    val isLocked: Boolean = false, // Đã thiết lập khoá hay chưa
    val error: String? = null
)