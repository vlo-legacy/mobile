package com.f19.model.message

data class ConversationDomainEntity(
    val threadId: Long,
    val address: String,
    val snippet: String,
    val date: Long,
    val read: Boolean,
    val contactName: String,
    val avatarUri: String?,
    val unreadCount: Int
){
    val unreadCountAsString: String by lazy {
        unreadCount.toString()
    }
}