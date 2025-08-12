package com.f19.chat.chat.viewmodel

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.chat.event.ChatEvent
import com.f19.chat.chat.model.ChatMessage
import com.f19.chat.chat.model.ChatAttachment
import com.f19.chat.chat.model.ChatMessageType
import com.f19.chat.chat.state.ChatState
import com.f19.common.utils.isDefaultSmsApp
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    private val contentResolver: ContentResolver = context.contentResolver
    private val smsManager: SmsManager = SmsManager.getDefault()
    
    // ContentObserver để lắng nghe SMS/MMS database changes
    private var smsObserver: ContentObserver? = null
    private var mmsObserver: ContentObserver? = null
    private var threadsObserver: ContentObserver? = null
    
    // EventBus để refresh messages như project cũ
    private var eventBus: EventBus? = null

    fun onEvent(event: ChatEvent) {
        when (event) {
            is ChatEvent.LoadMessages -> {
                loadMessages(
                    threadId = event.threadId,
                    threadTitle = event.threadTitle,
                    threadText = event.threadText,
                    threadNumber = event.threadNumber,
                    searchedMessageId = event.searchedMessageId,
                    isRecycleBin = event.isRecycleBin,
                    isLaunchedFromShortcut = event.isLaunchedFromShortcut
                )
            }
            is ChatEvent.SetInitialData -> {
                setInitialData(event)
            }
            is ChatEvent.SendMessage -> {
                sendMessage(event.content, event.threadId)
            }
            is ChatEvent.AddAttachment -> {
                addAttachment(event.uri)
            }
            is ChatEvent.AddContactAttachment -> {
                addContactAttachment(event.contactUri)
            }
            is ChatEvent.RemoveAttachment -> {
                removeAttachment(event.attachmentId)
            }
            is ChatEvent.ScheduleMessage -> {
                scheduleMessage(event.content, event.scheduledTime)
            }
            is ChatEvent.DeleteMessage -> {
                deleteMessage(event.messageId)
            }
            is ChatEvent.MarkMessageRead -> {
                markMessageRead(event.messageId)
            }
            is ChatEvent.BlockNumber -> {
                blockNumber(event.phoneNumber)
            }
            is ChatEvent.UnblockNumber -> {
                unblockNumber(event.phoneNumber)
            }
            is ChatEvent.DeleteConversation -> {
                deleteConversation(event.threadId)
            }
            is ChatEvent.RenameConversation -> {
                renameConversation(event.newTitle)
            }
            is ChatEvent.ArchiveConversation -> {
                archiveConversation(event.threadId)
            }
            is ChatEvent.LoadOlderMessages -> {
                loadOlderMessages(event.threadId)
            }
            is ChatEvent.SearchMessages -> {
                searchMessages(event.query)
            }
            is ChatEvent.SelectMessage -> {
                selectMessage(event.messageId)
            }
            is ChatEvent.DeselectMessage -> {
                deselectMessage(event.messageId)
            }
            is ChatEvent.SelectAllMessages -> {
                selectAllMessages()
            }
            is ChatEvent.DeselectAllMessages -> {
                deselectAllMessages()
            }
            is ChatEvent.ToggleSelectionMode -> {
                toggleSelectionMode()
            }
            is ChatEvent.UpdatePermissionStatus -> {
                updatePermissionStatus()
            }
            is ChatEvent.CheckDefaultSmsApp -> {
                checkDefaultSmsApp()
            }
            is ChatEvent.RefreshMessages -> {
                refreshMessages()
            }
            is ChatEvent.UpdateMessageText -> {
                _state.update { it.copy(messageText = event.text) }
            }
            // Thêm các event cho UI đầy đủ
            is ChatEvent.ToggleEmojiPicker -> {
                _state.update { it.copy(showEmojiPicker = !it.showEmojiPicker) }
            }
            is ChatEvent.ToggleAttachmentPicker -> {
                _state.update { it.copy(showAttachmentPicker = !it.showAttachmentPicker) }
            }
            is ChatEvent.ToggleAudioRecordingOptions -> {
                _state.update { it.copy(showAudioRecordingOptions = !it.showAudioRecordingOptions) }
            }
            is ChatEvent.ShowBlockNumberDialog -> {
                _state.update { it.copy(showBlockNumberDialog = true) }
            }
            is ChatEvent.HideBlockNumberDialog -> {
                _state.update { it.copy(showBlockNumberDialog = false) }
            }
            is ChatEvent.ShowUnblockNumberDialog -> {
                _state.update { it.copy(showUnblockNumberDialog = true) }
            }
            is ChatEvent.HideUnblockNumberDialog -> {
                _state.update { it.copy(showUnblockNumberDialog = false) }
            }
            is ChatEvent.ShowImagePreview -> {
                _state.update { it.copy(showImagePreview = true, imagePreviewUri = event.uri) }
            }
            is ChatEvent.HideImagePreview -> {
                _state.update { it.copy(showImagePreview = false, imagePreviewUri = null) }
            }
            is ChatEvent.UpdatePhoneNumber -> {
                _state.update { it.copy(phoneNumber = event.phoneNumber) }
            }
            is ChatEvent.UpdateShortCodeMessage -> {
                _state.update { it.copy(shortCodeMessage = event.message) }
            }
        }
    }

    private fun loadMessages(
        threadId: String,
        threadTitle: String? = null,
        threadText: String? = null,
        threadNumber: String? = null,
        searchedMessageId: Long? = null,
        isRecycleBin: Boolean = false,
        isLaunchedFromShortcut: Boolean = false
    ) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true, error = null) }
                
                val threadIdLong = threadId.toLongOrNull() ?: run {
                    _state.update { 
                        it.copy(
                            isLoading = false, 
                            error = "ThreadId không hợp lệ: $threadId"
                        )
                    }
                    return@launch
                }
                
                // Debug logging
                android.util.Log.d("ChatViewModel", "Loading messages for threadId: $threadIdLong")
                
                // Load conversation info
                val conversation = loadConversationInfo(threadIdLong)
                android.util.Log.d("ChatViewModel", "Conversation info: $conversation")
                
                val participants = loadParticipants(threadIdLong)
                android.util.Log.d("ChatViewModel", "Participants: $participants")
                
                // Load messages
                val messages = loadMessagesFromDatabase(threadIdLong)
                android.util.Log.d("ChatViewModel", "Loaded ${messages.size} messages")
                
                _state.update { 
                    it.copy(
                        isLoading = false,
                        messages = messages,
                        conversationTitle = threadTitle,
                        participants = participants,
                        threadId = threadIdLong,
                        threadTitle = threadTitle,
                        threadText = threadText,
                        threadNumber = threadNumber,
                        searchedMessageId = searchedMessageId,
                        isRecycleBin = isRecycleBin,
                        isLaunchedFromShortcut = isLaunchedFromShortcut,
                        phoneNumber = threadNumber,
                        shouldScrollToBottom = true // Đánh dấu cần scroll xuống cuối
                    )
                }
                
                // Mark messages as read
                markAllMessagesAsRead(threadIdLong)
                
                // Scroll to searched message if exists
                searchedMessageId?.let { messageId ->
                    scrollToMessage(messageId)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("ChatViewModel", "Error loading messages", e)
                _state.update { 
                    it.copy(
                        isLoading = false, 
                        error = "Lỗi khi tải tin nhắn: ${e.message}"
                    )
                }
            }
        }
    }

    private fun setInitialData(event: ChatEvent.SetInitialData) {
        _state.update { 
            it.copy(
                threadTitle = event.threadTitle,
                threadText = event.threadText,
                threadNumber = event.threadNumber,
                searchedMessageId = event.searchedMessageId,
                isRecycleBin = event.isRecycleBin,
                isLaunchedFromShortcut = event.isLaunchedFromShortcut
            )
        }
    }

    private fun sendMessage(content: String, threadId: String) {
        viewModelScope.launch {
            try {
                // TODO: Implement send message logic
                android.util.Log.d("ChatViewModel", "Sending message: $content to thread: $threadId")
                
                // Sau khi gửi thành công, cần scroll xuống cuối
                _state.update { it.copy(shouldScrollToBottom = true) }
                
            } catch (e: Exception) {
                android.util.Log.e("ChatViewModel", "Error sending message", e)
            }
        }
    }

    private fun addAttachment(uri: Uri) {
        // TODO: Implement add attachment logic
    }

    private fun addContactAttachment(contactUri: Uri) {
        // TODO: Implement add contact attachment logic
    }

    private fun removeAttachment(attachmentId: Long) {
        // TODO: Implement remove attachment logic
    }

    private fun scheduleMessage(content: String, scheduledTime: Long) {
        // TODO: Implement schedule message logic
    }

    private fun deleteMessage(messageId: Long) {
        // TODO: Implement delete message logic
    }

    private fun markMessageRead(messageId: Long) {
        // TODO: Implement mark message read logic
    }

    private fun blockNumber(phoneNumber: String?) {
        // TODO: Implement block number logic
    }

    private fun unblockNumber(phoneNumber: String) {
        // TODO: Implement unblock number logic
    }

    private fun deleteConversation(threadId: Long?) {
        // TODO: Implement delete conversation logic
    }

    private fun renameConversation(newTitle: String) {
        // TODO: Implement rename conversation logic
    }

    private fun archiveConversation(threadId: Long?) {
        // TODO: Implement archive conversation logic
    }

    private fun loadOlderMessages(threadId: String) {
        // TODO: Implement load older messages logic
    }

    private fun searchMessages(query: String) {
        // TODO: Implement search messages logic
    }

    private fun selectMessage(messageId: Long) {
        _state.update { 
            it.copy(
                selectedMessages = it.selectedMessages + messageId,
                selectedMessageId = messageId
            )
        }
    }

    private fun deselectMessage(messageId: Long) {
        _state.update { 
            it.copy(
                selectedMessages = it.selectedMessages - messageId,
                selectedMessageId = if (it.selectedMessageId == messageId) null else it.selectedMessageId
            )
        }
    }

    private fun selectAllMessages() {
        _state.update { 
            it.copy(
                selectedMessages = it.messages.map { message -> message.id }
            )
        }
    }

    private fun deselectAllMessages() {
        _state.update { 
            it.copy(
                selectedMessages = emptyList(),
                selectedMessageId = null
            )
        }
    }

    private fun toggleSelectionMode() {
        _state.update { 
            it.copy(
                isSelectionMode = !it.isSelectionMode,
                selectedMessages = if (!it.isSelectionMode) emptyList() else it.selectedMessages
            )
        }
    }

    private fun updatePermissionStatus() {
        // TODO: Implement update permission status logic
    }

    private fun checkDefaultSmsApp() {
        // TODO: Implement check default SMS app logic
    }

    private fun refreshMessages() {
        // TODO: Implement refresh messages logic
    }

    private fun loadConversationInfo(threadId: Long): ConversationInfo? {
        // TODO: Implement load conversation info logic
        return null
    }

    private fun loadParticipants(threadId: Long): List<String> {
        // TODO: Implement load participants logic
        return emptyList()
    }

    private fun loadMessagesFromDatabase(threadId: Long): List<ChatMessage> {
        // TODO: Implement load messages from database logic
        return emptyList()
    }

    private fun markAllMessagesAsRead(threadId: Long) {
        // TODO: Implement mark all messages as read logic
    }

    private fun scrollToMessage(messageId: Long) {
        // TODO: Implement scroll to message logic
    }

    // Data class cho conversation info
    private data class ConversationInfo(
        val threadId: Long,
        val date: Long,
        val messageCount: Int,
        val recipientIds: String
    )

    override fun onCleared() {
        super.onCleared()
        // Cleanup observers
        smsObserver?.let { contentResolver.unregisterContentObserver(it) }
        mmsObserver?.let { contentResolver.unregisterContentObserver(it) }
        threadsObserver?.let { contentResolver.unregisterContentObserver(it) }
    }
}
