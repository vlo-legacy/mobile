package com.f19.chat.chat.model

import android.net.Uri

data class ChatMessage(
    val id: Long,
    val content: String,
    val timestamp: Long,
    val isFromMe: Boolean,
    val threadId: Long = 0L,
    val senderName: String = "",
    val senderPhoneNumber: String = "",
    val sender: String? = null, // Thêm trường sender để tương thích với loadMessagesFromDatabase
    val attachment: ChatAttachment? = null,
    val isRead: Boolean = false,
    val isScheduled: Boolean = false,
    val scheduledTime: Long = 0,
    val subscriptionId: Int = -1,
    val messageType: ChatMessageType = ChatMessageType.SMS
)

data class ChatAttachment(
    val id: Long,
    val uri: Uri,
    val mimeType: String,
    val fileName: String,
    val fileSize: Long = 0,
    val width: Int = 0,
    val height: Int = 0
)

enum class ChatMessageType {
    SMS,
    MMS,
    SCHEDULED
}

data class ChatConversation(
    val threadId: Long,
    val title: String,
    val lastMessage: String,
    val lastMessageTime: Long,
    val unreadCount: Int = 0,
    val participants: List<ChatParticipant> = emptyList(),
    val isArchived: Boolean = false
)

data class ChatParticipant(
    val id: Long,
    val name: String,
    val phoneNumber: String,
    val photoUri: Uri? = null
)
