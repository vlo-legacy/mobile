package com.f19.chat.conversation.state

import com.f19.chat.conversation.data_class.ConversationData
import com.f19.chat.conversation.data_class.Seg

data class ConversationState(
    val hasSmsPermission: Boolean = false,
    val allConversations: List<ConversationData> = emptyList(),
    val conversations: List<ConversationData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedSeg: Seg = Seg.INBOX,
    val selectionMode: Boolean = false,
    val selectedItems: Set<Long> = emptySet(),
    val isMessageLockEnabled: Boolean = false, // Thêm trạng thái khóa
    val passcode: String? = null, // Thêm mã khóa
    val isAuthenticated: Boolean = false, //
    val navigateToSettingMore: Boolean = false,
    val isFingerprintEnabled: Boolean = false,
    val hasNavigatedToLockScreen: Boolean = false
)