package com.f19.chat.list_message_spam.state

import com.f19.chat.conversation.data_class.ConversationData

data class ListMessageSpamState(
    val isLoading: Boolean = false,
    val blockedConversations: List<ConversationData> = emptyList(),
    val error: String? = null,
    val selectionMode: Boolean = false,
    val selectedItems: Set<String> = emptySet(),
    val hasSmsPermission: Boolean = false
) 