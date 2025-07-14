package com.f19.chat.message_star.event

sealed class MessageStarEvent {
    object OpenArchivedConversations : MessageStarEvent()
    object OpenStarredMessages : MessageStarEvent()
    object OpenMessageLock : MessageStarEvent()
    object OpenDeleteMessages : MessageStarEvent()
    object RequestDefaultSmsApp : MessageStarEvent()
}
