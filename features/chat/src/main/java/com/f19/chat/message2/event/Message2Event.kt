package com.f19.chat.message2.event

import android.net.Uri

sealed class Message2Event {
    data class LoadMessages(
        val threadId: String,
        val threadTitle: String? = null,
        val threadText: String? = null,
        val threadNumber: String? = null,
        val searchedMessageId: Long? = null,
        val isRecycleBin: Boolean = false,
        val isLaunchedFromShortcut: Boolean = false
    ) : Message2Event()
    data class SendMessage(val content: String, val threadId: String) : Message2Event()
    data class AddAttachment(val uri: Uri) : Message2Event()
    data class AddContactAttachment(val contactUri: Uri) : Message2Event()
    data class RemoveAttachment(val attachmentId: Long) : Message2Event()
    data class ScheduleMessage(val content: String, val scheduledTime: Long) : Message2Event()
    data class DeleteMessage(val messageId: Long) : Message2Event()
    data class MarkMessageRead(val messageId: Long) : Message2Event()
    data class BlockNumber(val phoneNumber: String? = null) : Message2Event()
    data class UnblockNumber(val phoneNumber: String) : Message2Event()
    data class DeleteConversation(val threadId: Long? = null) : Message2Event()
    data class RenameConversation(val newTitle: String) : Message2Event()
    data class ArchiveConversation(val threadId: Long? = null) : Message2Event()
    data class LoadOlderMessages(val threadId: String) : Message2Event()
    data class SearchMessages(val query: String) : Message2Event()
    data class SelectMessage(val messageId: Long) : Message2Event()
    data class DeselectMessage(val messageId: Long) : Message2Event()
    object SelectAllMessages : Message2Event()
    object DeselectAllMessages : Message2Event()
    object ToggleSelectionMode : Message2Event()
    object UpdatePermissionStatus : Message2Event()
    object CheckDefaultSmsApp : Message2Event()
    object RefreshMessages : Message2Event()
    data class UpdateMessageText(val text: String) : Message2Event()
    data class SetInitialData(
        val threadTitle: String? = null,
        val threadText: String? = null,
        val threadNumber: String? = null,
        val searchedMessageId: Long? = null,
        val isRecycleBin: Boolean = false,
        val isLaunchedFromShortcut: Boolean = false
    ) : Message2Event()
}
