package com.f19.service.message.model

data class MessageModel(
    val type: String,
    val sender: String,
    val content: String,
    var isRead: Boolean = false // Thêm trạng thái đã đọc
)