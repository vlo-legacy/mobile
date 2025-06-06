package com.f19.message.ui.view

data class Conversation(
    val phoneNumber: String,
    val contactName: String? = null,
    val lastMessage: String,
    val timestamp: Long,
    val unreadCount: Int = 0
)

data class Message(
    val id: String,
    val phoneNumber: String,
    val body: String,
    val timestamp: Long,
    val isSent: Boolean,
    val isRead: Boolean = true // Thêm thuộc tính isRead, mặc định là true (đã đọc)
)