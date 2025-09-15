package com.f19.message.data.local.entity

internal data class RawConversation(
    val threadId: Long,
    val recipientIds: String,
    val snippet: String,
    val date: Long,
    val read: Boolean,
)

data class ContactInfo(
    val displayName: String?,
    val photoUri: String?,
    val contactId: Long,
)

internal data class ConversationContact(
    val address: String,
    val contactName: String?,
    val avatarUri: String?,
)