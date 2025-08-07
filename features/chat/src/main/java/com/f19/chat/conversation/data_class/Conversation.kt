package com.f19.chat.conversation.data_class

data class ConversationData(
    val threadId: Long,
    val phoneNumber: String,
    val contactName: String? = null,
    var lastMessage: String = "",
    var timestamp: Long,
    var unreadCount: Int = 0,
    var isBlocked: Boolean = false,
    val messageId: Long = 0L,
    val isMms: Boolean = false,
    var isPinned: Boolean = false
)