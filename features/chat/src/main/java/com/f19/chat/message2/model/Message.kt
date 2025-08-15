package com.f19.chat.message2.model

import android.net.Uri
data class Message(
    val id: Long,
    val content: String,
    val timestamp: Long,
    val isFromMe: Boolean,
    val threadId: Long,
    val senderName: String = "",
    val senderPhoneNumber: String = "",
    val attachment: MessageAttachment? = null,
    val isRead: Boolean = false,
    val isScheduled: Boolean = false,
    val scheduledTime: Long = 0,
    val subscriptionId: Int = -1,
    val messageType: MessageType = MessageType.SMS,
    val simSlot: Int = 1 // SIM slot của tin nhắn (1 hoặc 2)
)

data class MessageAttachment(
    val id: Long,
    val uri: Uri,
    val mimeType: String,
    val fileName: String,
    val fileSize: Long = 0,
    val width: Int = 0,
    val height: Int = 0
)

enum class MessageType {
    SMS,
    MMS,
    SCHEDULED
}

data class Conversation(
    val threadId: Long,
    val title: String,
    val lastMessage: String,
    val lastMessageTime: Long,
    val unreadCount: Int = 0,
    val participants: List<Participant> = emptyList(),
    val isArchived: Boolean = false
)

data class Participant(
    val id: Long,
    val name: String,
    val phoneNumber: String,
    val photoUri: Uri? = null
)
