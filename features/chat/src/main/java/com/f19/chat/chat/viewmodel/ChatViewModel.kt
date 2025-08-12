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
                        shouldScrollToBottom = false // Reset về false sau khi load xong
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
        
        // Setup ContentObservers sau khi có initial data
        setupContentObservers()
        
        // Setup EventBus để refresh messages như project cũ
        setupEventBus()
    }

    private fun sendMessage(content: String, threadId: String) {
        viewModelScope.launch {
            try {
                android.util.Log.d("ChatViewModel", "Sending message: $content to thread: $threadId")
                
                val threadIdLong = threadId.toLongOrNull() ?: run {
                    android.util.Log.e("ChatViewModel", "Invalid threadId: $threadId")
                    return@launch
                }
                
                // Tạo tin nhắn mới
                val newMessage = ChatMessage(
                    id = System.currentTimeMillis(), // Temporary ID
                    content = content,
                    timestamp = System.currentTimeMillis(),
                    isFromMe = true,
                    threadId = threadIdLong,
                    isRead = false
                )
                
                // Thêm tin nhắn mới vào state
                _state.update { currentState ->
                    currentState.copy(
                        messages = currentState.messages + newMessage,
                        shouldScrollToBottom = true // Trigger scroll to bottom
                    )
                }
                
                // Gửi SMS thực tế
                try {
                    val address = state.value.participants.firstOrNull() ?: ""
                    if (address.isNotEmpty()) {
                        smsManager.sendTextMessage(
                            address,
                            null,
                            content,
                            null,
                            null
                        )
                        android.util.Log.d("ChatViewModel", "SMS sent successfully to: $address")
                    } else {
                        android.util.Log.w("ChatViewModel", "No recipient address found")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ChatViewModel", "Error sending SMS", e)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("ChatViewModel", "Error in sendMessage", e)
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

    @Subscribe(threadMode = ThreadMode.ASYNC)
    fun refreshMessages(event: ChatEvent.RefreshMessages) {
        android.util.Log.d("ChatViewModel", "Received RefreshMessages event from EventBus")
        refreshMessages()
    }
    
    private fun refreshMessages() {
        val currentThreadId = state.value.threadId
        if (currentThreadId > 0) {
            android.util.Log.d("ChatViewModel", "Refreshing messages for threadId: $currentThreadId")
            
            // Load messages mới nhất
            loadMessages(
                threadId = currentThreadId.toString(),
                threadTitle = state.value.threadTitle,
                threadText = state.value.threadText,
                threadNumber = state.value.threadNumber,
                searchedMessageId = state.value.searchedMessageId,
                isRecycleBin = state.value.isRecycleBin,
                isLaunchedFromShortcut = state.value.isLaunchedFromShortcut
            )
            
            // Set shouldScrollToBottom = true để UI scroll xuống cuối với animation
            _state.update { it.copy(shouldScrollToBottom = true) }
        } else {
            android.util.Log.w("ChatViewModel", "Cannot refresh messages - no valid threadId")
        }
    }

    private fun loadConversationInfo(threadId: Long): ConversationInfo? {
        try {
            val uri = Uri.parse("content://mms-sms/conversations/$threadId")
            val projection = arrayOf(
                Telephony.Threads.DATE,
                Telephony.Threads.MESSAGE_COUNT,
                Telephony.Threads.RECIPIENT_IDS
            )
            
            android.util.Log.d("ChatViewModel", "Loading conversation info for threadId: $threadId, URI: $uri")
            
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                android.util.Log.d("ChatViewModel", "Conversation cursor count: ${cursor.count}")
                
                if (cursor.moveToFirst()) {
                    val dateIndex = cursor.getColumnIndex(Telephony.Threads.DATE)
                    val messageCountIndex = cursor.getColumnIndex(Telephony.Threads.MESSAGE_COUNT)
                    val recipientIdsIndex = cursor.getColumnIndex(Telephony.Threads.RECIPIENT_IDS)
                    
                    if (dateIndex >= 0 && messageCountIndex >= 0 && recipientIdsIndex >= 0) {
                        val date = cursor.getLong(dateIndex)
                        val messageCount = cursor.getInt(messageCountIndex)
                        val recipientIds = cursor.getString(recipientIdsIndex) ?: ""
                        
                        return ConversationInfo(threadId, date, messageCount, recipientIds)
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error loading conversation info", e)
        }
        return null
    }

    private fun loadParticipants(threadId: Long): List<String> {
        try {
            val uri = Uri.parse("content://mms-sms/conversations/$threadId")
            val projection = arrayOf(Telephony.Threads.RECIPIENT_IDS)
            
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val recipientIdsIndex = cursor.getColumnIndex(Telephony.Threads.RECIPIENT_IDS)
                    if (recipientIdsIndex >= 0) {
                        val recipientIds = cursor.getString(recipientIdsIndex) ?: ""
                        return recipientIds.split(" ").filter { it.isNotEmpty() }
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error loading participants", e)
        }
        return emptyList()
    }

    private fun loadMessagesFromDatabase(threadId: Long): List<ChatMessage> {
        try {
            val uri = Uri.parse("content://mms-sms/conversations/$threadId")
            val projection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE,
                Telephony.Sms.READ
            )
            val sortOrder = "${Telephony.Sms.DATE} ASC"
            
            val messages = mutableListOf<ChatMessage>()
            
            contentResolver.query(uri, projection, null, null, sortOrder)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(Telephony.Sms._ID))
                    val address = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)) ?: ""
                    val body = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)) ?: ""
                    val date = cursor.getLong(cursor.getColumnIndexOrThrow(Telephony.Sms.DATE))
                    val type = cursor.getInt(cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE))
                    val read = cursor.getInt(cursor.getColumnIndexOrThrow(Telephony.Sms.READ))
                    
                    val isFromMe = type == Telephony.Sms.MESSAGE_TYPE_SENT
                    
                    messages.add(
                        ChatMessage(
                            id = id,
                            content = body,
                            timestamp = date,
                            isFromMe = isFromMe,
                            threadId = threadId,
                            isRead = read == 1,
                            sender = if (isFromMe) null else address
                        )
                    )
                }
            }
            
            android.util.Log.d("ChatViewModel", "Loaded ${messages.size} messages from database")
            return messages
            
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error loading messages from database", e)
            return emptyList()
        }
    }

    private fun markAllMessagesAsRead(threadId: Long) {
        try {
            val uri = Uri.parse("content://mms-sms/conversations/$threadId")
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 1)
            }
            
            val selection = "${Telephony.Sms.READ} = ?"
            val selectionArgs = arrayOf("0")
            
            val updatedRows = contentResolver.update(uri, values, selection, selectionArgs)
            android.util.Log.d("ChatViewModel", "Marked $updatedRows messages as read")
            
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error marking messages as read", e)
        }
    }

    private fun scrollToMessage(messageId: Long) {
        // This will be handled by the UI to scroll to the specific message
        // For now, we just store the messageId in state
        _state.update { it.copy(searchedMessageId = messageId) }
    }
    
    // Function để reset shouldScrollToBottom sau khi scroll xong
    fun resetScrollToBottom() {
        _state.update { it.copy(shouldScrollToBottom = false) }
    }
    
    private fun setupContentObservers() {
        try {
            val currentThreadId = state.value.threadId
            if (currentThreadId > 0) {
                android.util.Log.d("ChatViewModel", "Setting up ContentObservers for threadId: $currentThreadId")
                
                // Observer cho SMS changes
                smsObserver = object : ContentObserver(null) {
                    override fun onChange(selfChange: Boolean) {
                        android.util.Log.d("ChatViewModel", "SMS database changed, refreshing messages")
                        refreshMessages()
                    }
                }
                
                // Observer cho MMS changes
                mmsObserver = object : ContentObserver(null) {
                    override fun onChange(selfChange: Boolean) {
                        android.util.Log.d("ChatViewModel", "MMS database changed, refreshing messages")
                        refreshMessages()
                    }
                }
                
                // Observer cho threads changes
                threadsObserver = object : ContentObserver(null) {
                    override fun onChange(selfChange: Boolean) {
                        android.util.Log.d("ChatViewModel", "Threads database changed, refreshing messages")
                        refreshMessages()
                    }
                }
                
                // Register observers
                contentResolver.registerContentObserver(
                    Uri.parse("content://sms"), 
                    true, 
                    smsObserver!!
                )
                contentResolver.registerContentObserver(
                    Uri.parse("content://mms"), 
                    true, 
                    mmsObserver!!
                )
                contentResolver.registerContentObserver(
                    Uri.parse("content://mms-sms/conversations"), 
                    true, 
                    threadsObserver!!
                )
                
                android.util.Log.d("ChatViewModel", "ContentObservers registered successfully")
            }
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error setting up ContentObservers", e)
        }
    }
    
    private fun setupEventBus() {
        try {
            eventBus = EventBus.getDefault()
            eventBus?.register(this)
            android.util.Log.d("ChatViewModel", "EventBus registered successfully")
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error setting up EventBus", e)
        }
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
        
        // Cleanup ContentObservers
        try {
            smsObserver?.let { contentResolver.unregisterContentObserver(it) }
            mmsObserver?.let { contentResolver.unregisterContentObserver(it) }
            threadsObserver?.let { contentResolver.unregisterContentObserver(it) }
            
            smsObserver = null
            mmsObserver = null
            threadsObserver = null
            
            android.util.Log.d("ChatViewModel", "ContentObservers cleaned up")
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error cleaning up ContentObservers", e)
        }
        
        // Cleanup EventBus
        try {
            eventBus?.unregister(this)
            eventBus = null
            android.util.Log.d("ChatViewModel", "EventBus cleaned up")
        } catch (e: Exception) {
            android.util.Log.e("ChatViewModel", "Error cleaning up EventBus", e)
        }
    }
}
