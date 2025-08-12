package com.f19.chat.chat.state

import com.f19.chat.chat.model.ChatMessage
import com.f19.chat.chat.model.ChatAttachment

data class ChatState(
    val messages: List<ChatMessage> = emptyList(),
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
    val attachments: List<ChatAttachment> = emptyList(),
    val isAttachmentPickerVisible: Boolean = false,
    val selectedMessageId: Long? = null,
    val isSelectionMode: Boolean = false,
    val selectedMessages: List<Long> = emptyList(),
    val hasSmsPermission: Boolean = false,
    val isDefaultSmsApp: Boolean = false,
    val allMessagesFetched: Boolean = false,
    val oldestMessageDate: Long = -1,
    val messageText: String = "",
    val shouldScrollToBottom: Boolean = false,
    // Thêm các trường cho UI đầy đủ như message/
    val phoneNumber: String? = null,
    val isNonReplyableShortCode: Boolean = false,
    val shortCodeMessage: String? = null,
    val showEmojiPicker: Boolean = false,
    val showAttachmentPicker: Boolean = false,
    val showAudioRecordingOptions: Boolean = false,
    val showBlockNumberDialog: Boolean = false,
    val showUnblockNumberDialog: Boolean = false,
    val isNumberBlocked: Boolean = false,
    val showImagePreview: Boolean = false,
    val imagePreviewUri: String? = null
)
