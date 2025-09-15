package com.f19.message.presentation.createConversation

data class SmsContactItem(
    val threadId: Long = 0,
    val address: String = "",
    val name: String = "",
    val avatarUri: String = ""
)