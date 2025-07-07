package com.f19.chat.message_archive.event

sealed class MessageArchiveEvent {
    object OpenArchivedConversations : MessageArchiveEvent()
    object OpenStarredMessages : MessageArchiveEvent()
    object OpenMessageLock : MessageArchiveEvent()
    object OpenDeleteMessages : MessageArchiveEvent()
    object RequestDefaultSmsApp : MessageArchiveEvent()
}
