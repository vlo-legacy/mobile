package com.f19.chat.message_delete.state

data class MessageDeleteState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val otpDeleteOption: String = "Không bao giờ",
    val spamDeleteOption: String = "Không bao giờ"
)