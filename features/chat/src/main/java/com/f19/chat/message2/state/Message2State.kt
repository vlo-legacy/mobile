package com.f19.chat.message2.state

import com.f19.chat.message2.model.Message
import com.f19.chat.message2.model.MessageAttachment

data class Message2State(
    val messages: List<Message> = emptyList(),
    val conversationTitle: String? = null,
    val participants: List<String> = emptyList(),
    val threadId: Long = 0L,
    val threadTitle: String? = null,
    val threadText: String? = null,
    val threadNumber: String? = null,
    val searchedMessageId: Long? = null,
    val isRecycleBin: Boolean = false,
    val isLaunchedFromShortcut: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingOlderMessages: Boolean = false,
    val error: String? = null,
    val attachments: List<MessageAttachment> = emptyList(),
    val isAttachmentPickerVisible: Boolean = false,
    val selectedMessageId: Long? = null,
    val isSelectionMode: Boolean = false,
    val selectedMessages: List<Long> = emptyList(),
    val hasSmsPermission: Boolean = false,
    val isDefaultSmsApp: Boolean = false,
    val allMessagesFetched: Boolean = false,
    val oldestMessageDate: Long = -1,
    val messageText: String = "",
    val shouldScrollToBottom: Boolean = false
)
