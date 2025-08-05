package com.f19.chat.message.data


data class Message(
    val id: String, // Unique identifier for each message
    val text: String,
    val timestamp: Long,
    val isSent: Boolean,
    var isRead: Boolean = false,
    val simSlot: Int = 1, // SIM slot của tin nhắn (1 hoặc 2)
    val isFailed: Boolean = false, // Trạng thái thất bại
    val type: Int = 0, // Loại tin nhắn: OUTBOX=4, SENT=2, FAILED=5, INBOX=1
    val isMMS: Boolean = false, // Có phải MMS không
    val attachment: MessageAttachment? = null // Attachment cho MMS
)