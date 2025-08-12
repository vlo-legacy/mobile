package com.f19.chat.chat.event

import android.net.Uri

sealed class ChatEvent {
    data class LoadMessages(
        val threadId: String,
        val threadTitle: String? = null,
        val threadText: String? = null,
        val threadNumber: String? = null,
        val searchedMessageId: Long? = null,
        val isRecycleBin: Boolean = false,
        val isLaunchedFromShortcut: Boolean = false
    ) : ChatEvent()
    
    data class SendMessage(val content: String, val threadId: String) : ChatEvent()
    data class AddAttachment(val uri: Uri) : ChatEvent()
    data class AddContactAttachment(val contactUri: Uri) : ChatEvent()
    data class RemoveAttachment(val attachmentId: Long) : ChatEvent()
    data class ScheduleMessage(val content: String, val scheduledTime: Long) : ChatEvent()
    data class DeleteMessage(val messageId: Long) : ChatEvent()
    data class MarkMessageRead(val messageId: Long) : ChatEvent()
    data class BlockNumber(val phoneNumber: String? = null) : ChatEvent()
    data class UnblockNumber(val phoneNumber: String) : ChatEvent()
    data class DeleteConversation(val threadId: Long? = null) : ChatEvent()
    data class RenameConversation(val newTitle: String) : ChatEvent()
    data class ArchiveConversation(val threadId: Long? = null) : ChatEvent()
    data class LoadOlderMessages(val threadId: String) : ChatEvent()
    data class SearchMessages(val query: String) : ChatEvent()
    data class SelectMessage(val messageId: Long) : ChatEvent()
    data class DeselectMessage(val messageId: Long) : ChatEvent()
    object SelectAllMessages : ChatEvent()
    object DeselectAllMessages : ChatEvent()
    object ToggleSelectionMode : ChatEvent()
    object UpdatePermissionStatus : ChatEvent()
    object CheckDefaultSmsApp : ChatEvent()
    object RefreshMessages : ChatEvent()
    data class UpdateMessageText(val text: String) : ChatEvent()
    
    data class SetInitialData(
        val threadTitle: String? = null,
        val threadText: String? = null,
        val threadNumber: String? = null,
        val searchedMessageId: Long? = null,
        val isRecycleBin: Boolean = false,
        val isLaunchedFromShortcut: Boolean = false
    ) : ChatEvent()
    
    // Thêm các event cho UI đầy đủ như message/
    object ToggleEmojiPicker : ChatEvent()
    object ToggleAttachmentPicker : ChatEvent()
    object ToggleAudioRecordingOptions : ChatEvent()
    object ShowBlockNumberDialog : ChatEvent()
    object HideBlockNumberDialog : ChatEvent()
    object ShowUnblockNumberDialog : ChatEvent()
    object HideUnblockNumberDialog : ChatEvent()
    data class ShowImagePreview(val uri: String) : ChatEvent()
    object HideImagePreview : ChatEvent()
    data class UpdatePhoneNumber(val phoneNumber: String) : ChatEvent()
    data class UpdateShortCodeMessage(val message: String?) : ChatEvent()
}
