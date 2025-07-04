package com.f19.chat.conversation.event

import com.f19.chat.conversation.data_class.Seg

sealed class ConversationEvent {
    object LoadConversations : ConversationEvent()
    data class SegmentChanged(val seg: Seg) : ConversationEvent()
    object RefreshConversations : ConversationEvent()
    object UpdatePermissionStatus : ConversationEvent()
    object ToggleSelectionMode : ConversationEvent()
    data class SelectItem(val threadId: Long) : ConversationEvent()
    object SelectAllItems : ConversationEvent()
    object DeselectAllItems : ConversationEvent()
    data class EnableMessageLock(val passcode: String) : ConversationEvent()
    object DisableMessageLock : ConversationEvent()
    data class VerifyPasscode(val passcode: String) : ConversationEvent()
    object DeleteSelectedConversations : ConversationEvent()
    object MarkSelectedConversationsAsRead : ConversationEvent()

}