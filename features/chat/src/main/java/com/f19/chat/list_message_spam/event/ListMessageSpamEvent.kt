package com.f19.chat.list_message_spam.event

import androidx.navigation.NavController

sealed class ListMessageSpamEvent {
    object LoadBlockedConversations : ListMessageSpamEvent()
    object UpdatePermissionStatus : ListMessageSpamEvent()
    object ToggleSelectionMode : ListMessageSpamEvent()
    data class SelectItem(val threadId: String) : ListMessageSpamEvent()
    object SelectAllItems : ListMessageSpamEvent()
    object DeselectAllItems : ListMessageSpamEvent()
    object DeleteSelectedConversations : ListMessageSpamEvent()
    object DeleteAllBlockedNumbers : ListMessageSpamEvent()
    object MarkSelectedConversationsAsRead : ListMessageSpamEvent()
    object UnblockSelectedNumbers : ListMessageSpamEvent()
    data class NavigateToMessage(val navController: NavController, val threadId: String) : ListMessageSpamEvent()
} 