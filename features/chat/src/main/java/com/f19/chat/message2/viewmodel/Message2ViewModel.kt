package com.f19.chat.message2.viewmodel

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
import com.f19.chat.message2.event.Message2Event
import com.f19.chat.message2.model.Message
import com.f19.chat.message2.model.MessageAttachment
import com.f19.chat.message2.model.MessageType
import com.f19.common.Events
import com.f19.chat.message2.state.Message2State
import com.f19.common.utils.isDefaultSmsApp
import com.f19.common.utils.SmsUtils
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
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.delay
import java.io.File
import javax.inject.Inject

@HiltViewModel
class Message2ViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val messageRepository: com.f19.local.repository.MessageRepository
) : ViewModel() {

    private val _state = MutableStateFlow(Message2State())
    val state: StateFlow<Message2State> = _state.asStateFlow()

    private val contentResolver: ContentResolver = context.contentResolver
    private val smsManager: SmsManager = SmsManager.getDefault()
    
    // ContentObserver để lắng nghe SMS/MMS database changes
    private var smsObserver: ContentObserver? = null
    private var mmsObserver: ContentObserver? = null
    private var threadsObserver: ContentObserver? = null
    
    // EventBus để refresh messages như project cũ
    private var eventBus: EventBus? = null
    
    // Cache và lazy loading state
    private var allMessages = mutableListOf<Message>()
    private var oldestMessageTimestamp: Long? = null
    private var isLoadingOlderMessages = false
    private var allMessagesFetched = false
    
    // Helper function để convert Int messageType sang MessageType enum
    private fun convertMessageType(intType: Int): com.f19.chat.message2.model.MessageType {
        return when (intType) {
            0 -> com.f19.chat.message2.model.MessageType.SMS
            1 -> com.f19.chat.message2.model.MessageType.MMS
            2 -> com.f19.chat.message2.model.MessageType.SCHEDULED
            else -> com.f19.chat.message2.model.MessageType.SMS
        }
    }
    
    // Helper function để convert MessageType enum sang Int
    private fun convertMessageTypeToInt(messageType: com.f19.chat.message2.model.MessageType): Int {
        return when (messageType) {
            com.f19.chat.message2.model.MessageType.SMS -> 0
            com.f19.chat.message2.model.MessageType.MMS -> 1
            com.f19.chat.message2.model.MessageType.SCHEDULED -> 2
        }
    }
    
    // Kiểm tra xem có còn tin nhắn cũ để load không
    private suspend fun hasMoreOlderMessages(): Boolean {
        if (allMessages.isEmpty()) return false
        
        val oldestMessage = allMessages.first()
        val olderMessages = messageRepository.getOlderMessages(
            threadId = state.value.threadId,
            timestamp = oldestMessage.timestamp
        )
        
        val hasMore = olderMessages.isNotEmpty()
        return hasMore
    }
    
    // Lazy loading - load tin nhắn cũ hơn
    fun loadOlderMessages() {
        if (state.value.isLoadingOlderMessages || allMessages.isEmpty()) {
            return
        }
        
        // Kiểm tra xem có còn tin nhắn cũ để load không
        if (allMessagesFetched) {
            val hasMore = runBlocking { hasMoreOlderMessages() }
            
            if (!hasMore) {
                return
            } else {
                allMessagesFetched = false
            }
        }
        
        viewModelScope.launch {
            try {
                // Update state first
                _state.update { it.copy(isLoadingOlderMessages = true) }
                
                val oldestMessage = allMessages.first()
                val olderMessages = messageRepository.getOlderMessages(
                    threadId = state.value.threadId,
                    timestamp = oldestMessage.timestamp
                )
                
                // Nếu cache không có tin nhắn cũ, thử load từ SMS database
                if (olderMessages.isEmpty()) {
                    // Giống Messages app: load tin nhắn cũ từ database với dateFrom
                    val olderSmsMessages = loadMessagesFromDatabase(state.value.threadId, oldestMessage.timestamp)
                    
                    if (olderSmsMessages.isNotEmpty()) {
                        // Giống Messages app: chỉ lấy 30 tin nhắn cũ nhất để tránh quá tải
                        val limitedOlderMessages = olderSmsMessages
                            .sortedBy { it.timestamp } // Sắp xếp theo thời gian tăng dần
                            .takeLast(com.f19.local.repository.MessageRepository.MESSAGES_LIMIT)
                        
                        // Convert to Message model và kiểm tra duplicate
                                                 val newMessages = limitedOlderMessages
                             .filter { entity -> !allMessages.any { it.id == entity.id } } // Tránh duplicate
                             .map { message ->
                                 Message(
                                     id = message.id,
                                     content = message.content,
                                     timestamp = message.timestamp,
                                     isFromMe = message.isFromMe,
                                     threadId = message.threadId,
                                     senderName = message.senderName,
                                     senderPhoneNumber = message.senderPhoneNumber,
                                     messageType = message.messageType,
                                     simSlot = message.simSlot
                                 )
                             }
                        
                        if (newMessages.isNotEmpty()) {
                            // Giống Messages app: add to beginning of list và không sort lại
                            allMessages.addAll(0, newMessages)
                            oldestMessageTimestamp = oldestMessage.timestamp
                            
                            // Giống Messages app: không giới hạn số lượng tin nhắn khi load thêm
                            // Chỉ giới hạn 30 tin nhắn ban đầu
                            
                            // Update state
                            _state.update { 
                                it.copy(
                                    messages = allMessages,
                                    isLoadingOlderMessages = false
                                )
                            }
                        } else {
                            _state.update { it.copy(isLoadingOlderMessages = false) }
                        }
                        return@launch
                    }
                }
                
                if (olderMessages.isNotEmpty()) {
                    // Convert MessageEntity to Message model và kiểm tra duplicate
                                     val newMessages = olderMessages
                     .filter { entity -> !allMessages.any { it.id == entity.id } } // Tránh duplicate
                     .map { entity ->
                         Message(
                             id = entity.id,
                             content = entity.content,
                             timestamp = entity.timestamp,
                             isFromMe = entity.isFromMe,
                             threadId = entity.threadId,
                             senderName = entity.senderName ?: "",
                             senderPhoneNumber = entity.senderPhone ?: "",
                             messageType = convertMessageType(entity.messageType),
                             simSlot = entity.simSlot
                         )
                     }
                    
                    if (newMessages.isNotEmpty()) {
                        // Giống Messages app: add to beginning of list và không sort lại
                        allMessages.addAll(0, newMessages)
                        oldestMessageTimestamp = oldestMessage.timestamp
                        
                        // Giống Messages app: không giới hạn số lượng tin nhắn khi load thêm
                        // Chỉ giới hạn 30 tin nhắn ban đầu
                        
                        // Update state
                        _state.update { 
                            it.copy(
                                messages = allMessages,
                                isLoadingOlderMessages = false
                            )
                        }
                    } else {
                        _state.update { it.copy(isLoadingOlderMessages = false) }
                    }
                } else {
                    _state.update { it.copy(isLoadingOlderMessages = false) }
                }
                
            } catch (e: Exception) {
                android.util.Log.e("Message2ViewModel", "Error loading older messages", e)
                _state.update { 
                    it.copy(
                        isLoadingOlderMessages = false,
                        error = "Lỗi khi tải tin nhắn cũ: ${e.message}"
                    )
                }
            }
        }
    }
    
    // Cache tin nhắn mới vào database
    private suspend fun cacheMessages(messages: List<Message>) {
        try {
            val messageEntities = messages.map { message ->
                com.f19.local.model.MessageEntity(
                    id = message.id,
                    threadId = message.threadId,
                    content = message.content,
                    timestamp = message.timestamp,
                    isFromMe = message.isFromMe,
                    messageType = convertMessageTypeToInt(message.messageType),
                    simSlot = message.simSlot,
                    isRead = message.isRead, // Map trạng thái đọc/chưa đọc
                    status = if (message.isRead) 1 else 0,
                    attachmentUri = message.attachment?.uri?.toString(),
                    senderName = message.senderName,
                    senderPhone = message.senderPhoneNumber
                )
            }
            
            messageRepository.cacheMessages(messageEntities)
            android.util.Log.d("Message2ViewModel", "Cached ${messageEntities.size} messages with read status")
            
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error caching messages", e)
        }
    }
    
    // Load tin nhắn từ cache trước, sau đó từ SMS database
    private suspend fun loadMessagesFromCache(threadId: Long): List<Message> {
        return try {
            val cachedMessages = messageRepository.getRecentMessages(threadId)
            
            // Convert MessageEntity to Message model
            cachedMessages.map { entity ->
                Message(
                    id = entity.id,
                    content = entity.content,
                    timestamp = entity.timestamp,
                    isFromMe = entity.isFromMe,
                    threadId = entity.threadId,
                    senderName = entity.senderName ?: "",
                    senderPhoneNumber = entity.senderPhone ?: "",
                    messageType = convertMessageType(entity.messageType),
                    simSlot = entity.simSlot,
                    isRead = entity.isRead // Map trạng thái đọc/chưa đọc từ cache
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error loading from cache", e)
            emptyList()
        }
    }

    fun onEvent(event: Message2Event) {
        when (event) {
            is Message2Event.LoadMessages -> {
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
            is Message2Event.SetInitialData -> {
                setInitialData(event)
            }
            is Message2Event.SendMessage -> {
                sendMessage(event.content, event.threadId)
            }
            is Message2Event.AddAttachment -> {
                addAttachment(event.uri)
            }
            is Message2Event.AddContactAttachment -> {
                addContactAttachment(event.contactUri)
            }
            is Message2Event.RemoveAttachment -> {
                removeAttachment(event.attachmentId)
            }
            is Message2Event.ScheduleMessage -> {
                scheduleMessage(event.content, event.scheduledTime)
            }
            is Message2Event.DeleteMessage -> {
                deleteMessage(event.messageId)
            }
            is Message2Event.MarkMessageRead -> {
                markMessageRead(event.messageId)
            }
            is Message2Event.BlockNumber -> {
                blockNumber(event.phoneNumber)
            }
            is Message2Event.UnblockNumber -> {
                unblockNumber(event.phoneNumber)
            }
            is Message2Event.DeleteConversation -> {
                deleteConversation(event.threadId)
            }
            is Message2Event.RenameConversation -> {
                renameConversation(event.newTitle)
            }
            is Message2Event.ArchiveConversation -> {
                archiveConversation(event.threadId)
            }
            is Message2Event.LoadOlderMessages -> {
                loadOlderMessages()
            }
            is Message2Event.SearchMessages -> {
                searchMessages(event.query)
            }
            is Message2Event.SelectMessage -> {
                selectMessage(event.messageId)
            }
            is Message2Event.DeselectMessage -> {
                deselectMessage(event.messageId)
            }
            is Message2Event.SelectAllMessages -> {
                selectAllMessages()
            }
            is Message2Event.DeselectAllMessages -> {
                deselectAllMessages()
            }
            is Message2Event.ToggleSelectionMode -> {
                toggleSelectionMode()
            }
            is Message2Event.UpdatePermissionStatus -> {
                updatePermissionStatus()
            }
            is Message2Event.CheckDefaultSmsApp -> {
                checkDefaultSmsApp()
            }
            is Message2Event.RefreshMessages -> {
                refreshMessages()
            }
            is Message2Event.UpdateMessageText -> {
                _state.update { it.copy(messageText = event.text) }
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
                
                // Load conversation info
                val conversation = loadConversationInfo(threadIdLong)
                
                val participants = loadParticipants(threadIdLong)
                
                // Load cached messages trước (giống Messages app)
                val cachedMessages = loadMessagesFromCache(threadIdLong)
                val cachedHashCode = cachedMessages.hashCode()
                
                android.util.Log.d("Message2ViewModel", "Cached messages count: ${cachedMessages.size}, hashCode: $cachedHashCode")
                
                // Load fresh messages từ SMS database (giống Messages app)
                val freshMessages = loadMessagesFromDatabase(threadIdLong, -1) // -1 = load ban đầu với LIMIT
                val freshHashCode = freshMessages.hashCode()
                
                android.util.Log.d("Message2ViewModel", "Fresh messages count: ${freshMessages.size}, hashCode: $freshHashCode")
                
                // So sánh hashCode như Messages app gốc
                val messages = if (cachedMessages.isNotEmpty() && 
                    participants.isNotEmpty() && 
                    cachedHashCode == freshHashCode) {
                    // Messages không thay đổi, dùng cache
                    android.util.Log.d("Message2ViewModel", "Using cached messages (no changes detected)")
                    cachedMessages.sortedBy { it.timestamp }
                } else {
                    // Messages có thay đổi, dùng fresh data và update cache
                    android.util.Log.d("Message2ViewModel", "Using fresh messages (changes detected)")
                    
                    val finalMessages = if (freshMessages.size > com.f19.local.repository.MessageRepository.MESSAGES_LIMIT) {
                        freshMessages.takeLast(com.f19.local.repository.MessageRepository.MESSAGES_LIMIT)
                    } else {
                        freshMessages
                    }
                    
                    // Update cache với messages mới
                    if (finalMessages.isNotEmpty()) {
                        cacheMessages(finalMessages)
                    }
                    
                    finalMessages.sortedBy { it.timestamp }
                }
                
                // Cập nhật state
                allMessages.clear()
                allMessages.addAll(messages)
                allMessagesFetched = false
                isLoadingOlderMessages = false
                
                // Giống Messages app: chỉ giới hạn 30 tin nhắn ban đầu, không giới hạn khi load thêm
                // Không cần kiểm tra số lượng tin nhắn ở đây nữa
                
                if (messages.isNotEmpty()) {
                    oldestMessageTimestamp = messages.first().timestamp
                }
                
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
                        isLoadingOlderMessages = false
                    )
                }
                
                // Cập nhật tin nhắn chưa đọc giống Messages app
                markUnreadMessagesAsRead(threadIdLong, messages)
                
                // Scroll to searched message if exists
                searchedMessageId?.let { messageId ->
                    scrollToMessage(messageId)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("Message2ViewModel", "Error loading messages", e)
                _state.update { 
                    it.copy(
                        isLoading = false, 
                        error = "Lỗi khi tải tin nhắn: ${e.message}"
                    )
                }
            }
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
            
            android.util.Log.d("Message2ViewModel", "Loading conversation info for threadId: $threadId, URI: $uri")
            
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                android.util.Log.d("Message2ViewModel", "Conversation cursor count: ${cursor.count}")
                
                if (cursor.moveToFirst()) {
                    // Use safe column index checking
                    val dateIndex = cursor.getColumnIndex(Telephony.Threads.DATE)
                    val messageCountIndex = cursor.getColumnIndex(Telephony.Threads.MESSAGE_COUNT)
                    val recipientIdsIndex = cursor.getColumnIndex(Telephony.Threads.RECIPIENT_IDS)
                    
                    android.util.Log.d("Message2ViewModel", "Column indices - Date: $dateIndex, MessageCount: $messageCountIndex, RecipientIds: $recipientIdsIndex")
                    
                    if (dateIndex >= 0 && messageCountIndex >= 0 && recipientIdsIndex >= 0) {
                        val date = cursor.getLong(dateIndex)
                        val messageCount = cursor.getInt(messageCountIndex)
                        val recipientIds = cursor.getString(recipientIdsIndex) ?: ""
                        
                        android.util.Log.d("Message2ViewModel", "Conversation data - Date: $date, MessageCount: $messageCount, RecipientIds: $recipientIds")
                        
                        return ConversationInfo(
                            threadId = threadId,
                            date = date,
                            messageCount = messageCount,
                            recipientIds = recipientIds
                        )
                    } else {
                        android.util.Log.w("Message2ViewModel", "Some columns not found in conversation cursor")
                    }
                } else {
                    android.util.Log.w("Message2ViewModel", "Conversation cursor is empty")
                }
            } ?: run {
                android.util.Log.w("Message2ViewModel", "Conversation cursor is null")
            }
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error loading conversation info for threadId: $threadId", e)
        }
        
        return null
    }

    private fun loadParticipants(threadId: Long): List<String> {
        val participants = mutableListOf<String>()
        
        try {
            android.util.Log.d("Message2ViewModel", "Loading participants for threadId: $threadId")
            
            // Method 1: Try to load from SMS messages first
            val smsUri = Uri.parse("content://sms")
            val smsSelection = "${Telephony.Sms.THREAD_ID} = ?"
            val smsSelectionArgs = arrayOf(threadId.toString())
            val smsProjection = arrayOf(Telephony.Sms.ADDRESS)
            
            android.util.Log.d("Message2ViewModel", "Trying to load participants from SMS messages...")
            
            contentResolver.query(smsUri, smsProjection, smsSelection, smsSelectionArgs, null)?.use { cursor ->
                android.util.Log.d("Message2ViewModel", "SMS participants cursor count: ${cursor.count}")
                
                if (cursor.moveToFirst()) {
                    val addressIndex = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                    
                    if (addressIndex >= 0) {
                        do {
                            val address = cursor.getString(addressIndex)
                            if (!address.isNullOrEmpty() && !participants.contains(address)) {
                                participants.add(address)
                                android.util.Log.d("Message2ViewModel", "Added SMS participant: $address")
                            }
                        } while (cursor.moveToNext())
                    }
                }
            }
            
            // Method 2: If no SMS participants, try MMS messages
            if (participants.isEmpty()) {
                android.util.Log.d("Message2ViewModel", "No SMS participants found, trying MMS messages...")
                
                val mmsUri = Uri.parse("content://mms")
                val mmsSelection = "${Telephony.Mms.THREAD_ID} = ?"
                val mmsSelectionArgs = arrayOf(threadId.toString())
                
                contentResolver.query(mmsUri, null, mmsSelection, mmsSelectionArgs, null)?.use { cursor ->
                    android.util.Log.d("Message2ViewModel", "MMS participants cursor count: ${cursor.count}")
                    
                    if (cursor.moveToFirst()) {
                        val idIndex = cursor.getColumnIndex(Telephony.Mms._ID)
                        
                        if (idIndex >= 0) {
                            do {
                                val mmsId = cursor.getLong(idIndex)
                                val mmsParticipants = getMmsParticipants(mmsId)
                                participants.addAll(mmsParticipants)
                            } while (cursor.moveToNext())
                        }
                    }
                }
            }
            
            // Method 3: If still no participants, try to get from thread info
            if (participants.isEmpty()) {
                android.util.Log.d("Message2ViewModel", "No message participants found, trying thread info...")
                
                val threadUri = Uri.parse("content://mms-sms/conversations/$threadId")
                val threadProjection = arrayOf(Telephony.Threads.RECIPIENT_IDS)
                
                contentResolver.query(threadUri, threadProjection, null, null, null)?.use { cursor ->
                    android.util.Log.d("Message2ViewModel", "Thread participants cursor count: ${cursor.count}")
                    
                    if (cursor.moveToFirst()) {
                        val recipientIdsIndex = cursor.getColumnIndex(Telephony.Threads.RECIPIENT_IDS)
                        
                        if (recipientIdsIndex >= 0) {
                            val recipientIds = cursor.getString(recipientIdsIndex)
                            android.util.Log.d("Message2ViewModel", "Recipient IDs from thread: $recipientIds")
                            
                            if (!recipientIds.isNullOrEmpty()) {
                                val ids = recipientIds.split(",")
                                for (id in ids) {
                                    val phoneNumber = getPhoneNumberFromRecipientId(id.trim().toLongOrNull() ?: 0L)
                                    if (phoneNumber.isNotEmpty() && !participants.contains(phoneNumber)) {
                                        participants.add(phoneNumber)
                                        android.util.Log.d("Message2ViewModel", "Added thread participant: $phoneNumber")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error loading participants for threadId: $threadId", e)
        }
        
        android.util.Log.d("Message2ViewModel", "Total participants loaded: ${participants.size}")
        android.util.Log.d("Message2ViewModel", "Final participants list: $participants")
        return participants
    }
    
    private fun saveSentMessageToDatabase(content: String, recipientPhone: String) {
        try {
            android.util.Log.d("Message2ViewModel", "Saving sent message: '$content' to recipient: $recipientPhone")
            
            // Create ContentValues for the sent SMS
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, recipientPhone)
                put(Telephony.Sms.BODY, content)
                put(Telephony.Sms.DATE, System.currentTimeMillis())
                put(Telephony.Sms.DATE_SENT, System.currentTimeMillis())
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.SEEN, 1)
                put(Telephony.Sms.SUBJECT, null as String?)
                put(Telephony.Sms.SUBSCRIPTION_ID, -1)
                put(Telephony.Sms.THREAD_ID, state.value.threadId)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
            }
            
            android.util.Log.d("Message2ViewModel", "ContentValues created: $values")
            
            // Insert the sent message into SMS database
            val uri = contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
            
            if (uri != null) {
                android.util.Log.d("Message2ViewModel", "Sent message saved to database successfully. URI: $uri")
                
                // Update thread date
                updateThreadDate(state.value.threadId)
                
            } else {
                android.util.Log.e("Message2ViewModel", "Failed to save sent message to database")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error saving sent message to database", e)
        }
    }
    
    private fun updateThreadDate(threadId: Long) {
        try {
            val values = ContentValues().apply {
                put(Telephony.Threads.DATE, System.currentTimeMillis())
            }
            
            val threadUri = Uri.parse("content://mms-sms/conversations/$threadId")
            val updatedRows = contentResolver.update(threadUri, values, null, null)
            
            android.util.Log.d("Message2ViewModel", "Thread date updated. Rows affected: $updatedRows")
            
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error updating thread date", e)
        }
    }
    
    private fun getMmsParticipants(mmsId: Long): List<String> {
        val participants = mutableListOf<String>()
        
        try {
            val partUri = Uri.parse("content://mms/$mmsId/part")
            val partProjection = arrayOf("text")
            val partSelection = "ct = 'application/vnd.wap.multipart.related'"
            
            contentResolver.query(partUri, partProjection, partSelection, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val textIndex = cursor.getColumnIndex("text")
                    if (textIndex >= 0) {
                        val text = cursor.getString(textIndex)
                        if (!text.isNullOrEmpty()) {
                            // Parse MMS text for phone numbers
                            val phonePattern = Regex("\\+?[0-9]{10,}")
                            val matches = phonePattern.findAll(text)
                            matches.forEach { matchResult ->
                                val phoneNumber = matchResult.value
                                if (!participants.contains(phoneNumber)) {
                                    participants.add(phoneNumber)
                                    android.util.Log.d("Message2ViewModel", "Added MMS participant: $phoneNumber")
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error getting MMS participants for mmsId: $mmsId", e)
        }
        
        return participants
    }

    private fun getPhoneNumberFromRecipientId(recipientId: Long): String {
        try {
            val uri = Uri.parse("content://mms-sms/canonical-addresses/$recipientId")
            val projection = arrayOf("address")
            
            android.util.Log.d("Message2ViewModel", "Getting phone number for recipientId: $recipientId, URI: $uri")
            
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                android.util.Log.d("Message2ViewModel", "Phone number cursor count: ${cursor.count}")
                
                if (cursor.moveToFirst()) {
                    val addressIndex = cursor.getColumnIndex("address")
                    
                    if (addressIndex >= 0) {
                        val phoneNumber = cursor.getString(addressIndex) ?: ""
                        android.util.Log.d("Message2ViewModel", "Phone number for recipientId $recipientId: $phoneNumber")
                        return phoneNumber
                    } else {
                        android.util.Log.w("Message2ViewModel", "Address column not found for recipientId: $recipientId")
                    }
                } else {
                    android.util.Log.w("Message2ViewModel", "Phone number cursor is empty for recipientId: $recipientId")
                }
            } ?: run {
                android.util.Log.w("Message2ViewModel", "Phone number cursor is null for recipientId: $recipientId")
            }
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error getting phone number for recipientId: $recipientId", e)
        }
        
        return ""
    }

    private fun loadMessagesFromDatabase(threadId: Long, dateFrom: Long = -1): List<Message> {
        val messages = mutableListOf<Message>()
        
        android.util.Log.d("Message2ViewModel", "Loading SMS messages for threadId: $threadId, dateFrom: $dateFrom")
        
        // Load SMS messages - giống Messages app: ORDER BY DATE DESC
        val smsUri = Uri.parse("content://sms")
        val smsSelection = if (dateFrom == -1L) {
            "${Telephony.Sms.THREAD_ID} = ?"
        } else {
            "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.DATE} < ?"
        }
        val smsSelectionArgs = if (dateFrom == -1L) {
            arrayOf(threadId.toString())
        } else {
            arrayOf(threadId.toString(), (dateFrom * 1000).toString())
        }
        val smsOrderBy = if (dateFrom == -1L) {
            "${Telephony.Sms.DATE} DESC LIMIT ${com.f19.local.repository.MessageRepository.MESSAGES_LIMIT}"
        } else {
            "${Telephony.Sms.DATE} DESC"
        }
        
        android.util.Log.d("Message2ViewModel", "SMS Query: $smsUri, Selection: $smsSelection, Args: ${smsSelectionArgs.joinToString()}")
        
        contentResolver.query(
            smsUri, 
            null, 
            smsSelection, 
            smsSelectionArgs, 
            smsOrderBy
        )?.use { cursor ->
            android.util.Log.d("Message2ViewModel", "SMS cursor count: ${cursor.count}")
            while (cursor.moveToNext()) {
                val message = createMessageFromCursor(cursor, threadId)
                messages.add(message)
            }
        } ?: run {
            android.util.Log.w("Message2ViewModel", "SMS cursor is null")
        }
        
        android.util.Log.d("Message2ViewModel", "Loading MMS messages for threadId: $threadId")
        
        // Load MMS messages - giống Messages app: ORDER BY DATE DESC
        val mmsUri = Uri.parse("content://mms")
        val mmsSelection = if (dateFrom == -1L) {
            "${Telephony.Mms.THREAD_ID} = ?"
        } else {
            "${Telephony.Mms.THREAD_ID} = ? AND ${Telephony.Mms.DATE} < ?"
        }
        val mmsSelectionArgs = if (dateFrom == -1L) {
            arrayOf(threadId.toString())
        } else {
            arrayOf(threadId.toString(), dateFrom.toString())
        }
        val mmsOrderBy = if (dateFrom == -1L) {
            "${Telephony.Mms.DATE} DESC LIMIT ${com.f19.local.repository.MessageRepository.MESSAGES_LIMIT}"
        } else {
            "${Telephony.Mms.DATE} DESC"
        }
        
        android.util.Log.d("Message2ViewModel", "MMS Query: $mmsUri, Selection: $mmsSelection, Args: ${mmsSelectionArgs.joinToString()}")
        
        contentResolver.query(
            mmsUri, 
            null, 
            mmsSelection, 
            mmsSelectionArgs, 
            mmsOrderBy
        )?.use { cursor ->
            android.util.Log.d("Message2ViewModel", "MMS cursor count: ${cursor.count}")
            while (cursor.moveToNext()) {
                val message = createMmsMessageFromCursor(cursor, threadId)
                messages.add(message)
            }
        } ?: run {
            android.util.Log.w("Message2ViewModel", "MMS cursor is null")
        }
        
        android.util.Log.d("Message2ViewModel", "Total raw messages loaded: ${messages.size}")
        
        // Filter và sort giống Messages app gốc
        val filteredMessages = messages
            .filter { it.senderPhoneNumber.isNotEmpty() } // Filter empty addresses
            .sortedWith(compareBy<Message> { it.timestamp }.thenBy { it.id }) // Sort by date + id để consistent
        
        // Chỉ lấy 30 tin nhắn cuối cùng cho initial load (giống Messages app)
        val finalMessages = if (dateFrom == -1L && filteredMessages.size > 30) {
            filteredMessages.takeLast(30)
        } else {
            filteredMessages
        }
        
        android.util.Log.d("Message2ViewModel", "Final messages after filter+sort: ${finalMessages.size}")
        return finalMessages
    }

    private fun createMessageFromCursor(cursor: Cursor, threadId: Long): Message {
        val id = cursor.getLong(cursor.getColumnIndexOrThrow(Telephony.Sms._ID))
        val body = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)) ?: ""
        val date = cursor.getLong(cursor.getColumnIndexOrThrow(Telephony.Sms.DATE))
        val type = cursor.getInt(cursor.getColumnIndexOrThrow(Telephony.Sms.TYPE))
        val address = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)) ?: ""
        val read = cursor.getInt(cursor.getColumnIndexOrThrow(Telephony.Sms.READ)) == 1
        
        // Lấy subscriptionId để xác định SIM slot
        val subscriptionId = cursor.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID).let { index ->
            if (index >= 0) cursor.getInt(index) else -1
        }
        
        val isFromMe = type == Telephony.Sms.MESSAGE_TYPE_SENT || 
                       type == Telephony.Sms.MESSAGE_TYPE_OUTBOX
        
        return Message(
            id = id,
            content = body,
            timestamp = date / 1000, // Convert to seconds
            isFromMe = isFromMe,
            threadId = threadId,
            senderPhoneNumber = address,
            isRead = read,
            subscriptionId = subscriptionId,
            messageType = convertMessageType(type),
            simSlot = getSimSlotFromSubscriptionId(subscriptionId)
        )
    }

    private fun createMmsMessageFromCursor(cursor: Cursor, threadId: Long): Message {
        val id = cursor.getLong(cursor.getColumnIndexOrThrow(Telephony.Mms._ID))
        val date = cursor.getLong(cursor.getColumnIndexOrThrow(Telephony.Mms.DATE))
        val messageBox = cursor.getInt(cursor.getColumnIndexOrThrow(Telephony.Mms.MESSAGE_BOX))
        val read = cursor.getInt(cursor.getColumnIndexOrThrow(Telephony.Mms.READ)) == 1
        
        // Lấy subscriptionId để xác định SIM slot cho MMS
        val subscriptionId = cursor.getColumnIndex(Telephony.Mms.SUBSCRIPTION_ID).let { index ->
            if (index >= 0) cursor.getInt(index) else -1
        }
        
        val isFromMe = messageBox == Telephony.Mms.MESSAGE_BOX_SENT || 
                       messageBox == Telephony.Mms.MESSAGE_BOX_OUTBOX
        
        // Load MMS content
        val content = loadMmsContent(id)
        
        return Message(
            id = id,
            content = content,
            timestamp = date / 1000,
            isFromMe = isFromMe,
            threadId = threadId,
            isRead = read,
            subscriptionId = subscriptionId,
            messageType = convertMessageType(messageBox),
            simSlot = getSimSlotFromSubscriptionId(subscriptionId)
        )
    }

    // Helper function để lấy SIM slot từ subscriptionId sử dụng SubscriptionManager
    private fun getSimSlotFromSubscriptionId(subscriptionId: Int): Int {
        return try {
            val subscriptionManager = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.getSystemService(android.telephony.SubscriptionManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                android.telephony.SubscriptionManager.from(context)
            }
            
            val simInfo = subscriptionManager.activeSubscriptionInfoList?.find { 
                it.subscriptionId == subscriptionId 
            }
            
            if (simInfo != null) {
                simInfo.simSlotIndex + 1 // simSlotIndex bắt đầu từ 0, +1 để thành 1, 2
            } else {
                // Fallback logic nếu không tìm thấy SIM info
                when {
                    subscriptionId > 0 -> 1
                    subscriptionId < 0 -> 2
                    else -> 1 // Default to SIM 1
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error getting SIM slot from subscriptionId: $subscriptionId", e)
            // Fallback logic
            when {
                subscriptionId > 0 -> 1
                subscriptionId < 0 -> 2
                else -> 1
            }
        }
    }

    private fun loadMmsContent(mmsId: Long): String {
        val partUri = Uri.parse("content://mms/$mmsId/part")
        val projection = arrayOf("text", "ct")
        
        contentResolver.query(partUri, projection, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                val text = cursor.getString(cursor.getColumnIndexOrThrow("text"))
                if (!text.isNullOrEmpty()) {
                    return text
                }
            }
        }
        return "[MMS]"
    }

    private fun sendMessage(content: String, threadId: String) {
        android.util.Log.d("Message2ViewModel", "=== SEND MESSAGE START ===")
        android.util.Log.d("Message2ViewModel", "Content: $content")
        android.util.Log.d("Message2ViewModel", "ThreadId: $threadId")
        android.util.Log.d("Message2ViewModel", "Current state: ${state.value}")
        
        viewModelScope.launch {
            try {
                android.util.Log.d("Message2ViewModel", "Sending message: $content to threadId: $threadId")
                
                if (content.isEmpty()) {
                    android.util.Log.w("Message2ViewModel", "Cannot send empty message")
                    return@launch
                }
                
                android.util.Log.d("Message2ViewModel", "Checking if app is default SMS app...")
                val isDefault = isDefaultSmsApp(context)
                android.util.Log.d("Message2ViewModel", "Is default SMS app: $isDefault")
                
                if (!isDefault) {
                    android.util.Log.w("Message2ViewModel", "App is NOT default SMS app - cannot send SMS")
                    _state.update { it.copy(error = "Ứng dụng này không phải là ứng dụng SMS mặc định") }
                    return@launch
                }
                
                android.util.Log.d("Message2ViewModel", "Checking participants...")
                val participants = state.value.participants
                android.util.Log.d("Message2ViewModel", "Participants count: ${participants.size}")
                android.util.Log.d("Message2ViewModel", "Participants: $participants")
                
                if (participants.isEmpty()) {
                    android.util.Log.w("Message2ViewModel", "No participants found - cannot send SMS")
                    _state.update { it.copy(error = "Không có người nhận") }
                    return@launch
                }
                
                android.util.Log.d("Message2ViewModel", "Sending to participants: $participants")
                
                android.util.Log.d("Message2ViewModel", "Preparing to send SMS...")
                // Send SMS using SmsManager
                val smsManager = SmsManager.getDefault()
                val parts = smsManager.divideMessage(content)
                
                android.util.Log.d("Message2ViewModel", "SMS Manager: $smsManager")
                android.util.Log.d("Message2ViewModel", "Message parts: ${parts.size}")
                android.util.Log.d("Message2ViewModel", "Sending ${parts.size} SMS parts to ${participants.size} participants")
                
                for (participant in participants) {
                    try {
                        if (parts.size > 1) {
                            // Multi-part SMS
                            val sentIntents = ArrayList<android.app.PendingIntent>()
                            val deliveredIntents = ArrayList<android.app.PendingIntent>()
                            
                            for (part in parts) {
                                val sentIntent = android.content.Intent("SMS_SENT")
                                val deliveredIntent = android.content.Intent("SMS_DELIVERED")
                                
                                sentIntents.add(android.app.PendingIntent.getBroadcast(
                                    context,
                                    0,
                                    sentIntent,
                                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                                ))
                                deliveredIntents.add(android.app.PendingIntent.getBroadcast(
                                    context,
                                    0,
                                    deliveredIntent,
                                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                                ))
                            }
                            
                            smsManager.sendMultipartTextMessage(
                                participant,
                                null,
                                parts,
                                sentIntents,
                                deliveredIntents
                            )
                        } else {
                            // Single SMS
                            smsManager.sendTextMessage(
                                participant,
                                null,
                                content,
                                null,
                                null
                            )
                        }
                        
                        android.util.Log.d("Message2ViewModel", "SMS sent successfully to: $participant")
                        
                    } catch (e: Exception) {
                        android.util.Log.e("Message2ViewModel", "Error sending SMS to $participant", e)
                        android.util.Log.e("Message2ViewModel", "Error details: ${e.message}")
                        android.util.Log.e("Message2ViewModel", "Error stack trace: ${e.stackTraceToString()}")
                        _state.update { 
                            it.copy(error = "Lỗi khi gửi tin nhắn đến $participant: ${e.message}")
                        }
                    }
                }
                
                android.util.Log.d("Message2ViewModel", "All SMS sent successfully, clearing message text...")
                // Clear message content after sending
                _state.update { it.copy(messageText = "") }
                
                // Thêm tin nhắn mới vào UI ngay lập tức (giống Messages app gốc)
                android.util.Log.d("Message2ViewModel", "Adding sent message to UI immediately...")
                                 val newMessage = Message(
                     id = System.currentTimeMillis(), // Temporary ID
                     content = content,
                     timestamp = System.currentTimeMillis() / 1000,
                     isFromMe = true,
                     threadId = state.value.threadId,
                     senderName = "", // Sẽ được set sau
                     senderPhoneNumber = participants.first(),
                     attachment = null,
                     isRead = true,
                     isScheduled = false,
                     scheduledTime = 0,
                     subscriptionId = -1,
                     messageType = MessageType.SMS,
                     simSlot = 1 // Default to SIM 1 for sent messages
                 )
                
                // Thêm vào messages và trigger scroll to bottom
                _state.update { currentState ->
                    currentState.copy(
                        messages = currentState.messages + newMessage,
                        shouldScrollToBottom = true // Trigger scroll to bottom
                    )
                }
                
                android.util.Log.d("Message2ViewModel", "New message added to UI: ${newMessage.content}")
                android.util.Log.d("Message2ViewModel", "Total messages in UI: ${state.value.messages.size}")
                
                // Save sent message to database
                android.util.Log.d("Message2ViewModel", "Saving sent message to database...")
                saveSentMessageToDatabase(content, participants.first())
                
                // Backup: Cũng gọi refreshMessages() để đảm bảo sync với database
                android.util.Log.d("Message2ViewModel", "Backup refresh messages...")
                refreshMessages()
                
                android.util.Log.d("Message2ViewModel", "=== SEND MESSAGE SUCCESS ===")
                android.util.Log.d("Message2ViewModel", "Message sent and refreshed successfully")
                
            } catch (e: Exception) {
                android.util.Log.e("Message2ViewModel", "=== SEND MESSAGE ERROR ===")
                android.util.Log.e("Message2ViewModel", "Error sending message", e)
                android.util.Log.e("Message2ViewModel", "Error details: ${e.message}")
                android.util.Log.e("Message2ViewModel", "Error stack trace: ${e.stackTraceToString()}")
                _state.update { 
                    it.copy(error = "Lỗi khi gửi tin nhắn: ${e.message}")
                }
            }
        }
    }

    private fun addAttachment(uri: Uri) {
        viewModelScope.launch {
            try {
                val mimeType = contentResolver.getType(uri) ?: "*/*"
                val fileName = getFileNameFromUri(uri)
                
                val attachment = MessageAttachment(
                    id = System.currentTimeMillis(),
                    uri = uri,
                    mimeType = mimeType,
                    fileName = fileName
                )
                
                _state.update { 
                    it.copy(
                        attachments = it.attachments + attachment
                    )
                }
                
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = "Lỗi khi thêm đính kèm: ${e.message}")
                }
            }
        }
    }

    private fun addContactAttachment(contactUri: Uri) {
        viewModelScope.launch {
            try {
                // Load contact info
                val contactInfo = loadContactInfo(contactUri)
                if (contactInfo != null) {
                    // Create VCF file
                    val vcfContent = createVcfContent(contactInfo)
                    // TODO: Save VCF file and create attachment
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = "Lỗi khi thêm liên hệ: ${e.message}")
                }
            }
        }
    }

    private fun removeAttachment(attachmentId: Long) {
        _state.update { 
            it.copy(
                attachments = it.attachments.filter { it.id != attachmentId }
            )
        }
    }

    private fun scheduleMessage(content: String, scheduledTime: Long) {
        viewModelScope.launch {
            try {
                val messageId = System.currentTimeMillis()
                                 val message = Message(
                     id = messageId,
                     content = content,
                     timestamp = scheduledTime / 1000,
                     isFromMe = true,
                     threadId = state.value.threadId,
                     isScheduled = true,
                     scheduledTime = scheduledTime,
                     messageType = MessageType.SCHEDULED,
                     simSlot = 1 // Default to SIM 1 for scheduled messages
                 )
                
                _state.update { 
                    it.copy(
                        messages = it.messages + message
                    )
                }
                
                // TODO: Schedule actual message sending
                
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = "Lỗi khi lên lịch tin nhắn: ${e.message}")
                }
            }
        }
    }

    private fun deleteMessage(messageId: Long) {
        _state.update { 
            it.copy(
                messages = it.messages.filter { it.id != messageId }
            )
        }
        // TODO: Delete from database
    }

    private fun markMessageRead(messageId: Long) {
        _state.update { 
            it.copy(
                messages = it.messages.map { message ->
                    if (message.id == messageId) {
                        message.copy(isRead = true)
                    } else {
                        message
                    }
                }
            )
        }
        // TODO: Update database
    }

    /**
     * Đánh dấu tất cả tin nhắn chưa đọc là đã đọc - giống Messages app
     * Cập nhật cả SMS Database và Local Database
     */
    private fun markUnreadMessagesAsRead(threadId: Long, messages: List<Message>) {
        viewModelScope.launch {
            try {
                var hadUnreadItems = false
                
                // Quét tất cả tin nhắn trong thread (giống Messages app)
                messages.forEach { message ->
                    if (!message.isRead) {
                        hadUnreadItems = true
                        
                        // Cập nhật SMS Database (giống Messages app)
                        markMessageReadInSmsDatabase(message.id, message.messageType == MessageType.MMS)
                        
                        // Cập nhật Local Database (giống Messages app)
                        messageRepository.markMessageAsRead(message.id)
                    }
                }
                
                                 // Cập nhật conversation status trong local database
                 if (hadUnreadItems) {
                     android.util.Log.d("Message2ViewModel", "Marked ${messages.count { !it.isRead }} unread messages as read")
                     
                     // Sử dụng SmsUtils giống MessageViewModel để đảm bảo quyền
                     val smsUpdateSuccess = com.f19.common.utils.SmsUtils.markMessagesAsRead(context, threadId)
                     android.util.Log.d("Message2ViewModel", "SMS Database update success: $smsUpdateSuccess")
                     
                     // Cập nhật conversation status trong SMS database (giống Messages app)
                     updateConversationReadStatus(threadId)
                     
                     // Delay nhỏ để đảm bảo SMS database được cập nhật trước khi gửi event
                     kotlinx.coroutines.delay(100)
                     
                     // Gửi event để refresh conversations (giống Messages app)
                     EventBus.getDefault().post(Events.RefreshConversations())
                 }
                
            } catch (e: Exception) {
                android.util.Log.e("Message2ViewModel", "Error marking unread messages as read", e)
            }
        }
    }
    
         /**
      * Cập nhật conversation status trong SMS Database - giống Messages app
      */
     private fun updateConversationReadStatus(threadId: Long) {
         try {
             val uri = Telephony.Threads.CONTENT_URI
             val contentValues = ContentValues().apply {
                 put(Telephony.Threads.READ, 1)
             }
             val selection = "${Telephony.Threads._ID} = ?"
             val selectionArgs = arrayOf(threadId.toString())
             
             val rowsUpdated = contentResolver.update(uri, contentValues, selection, selectionArgs)
             android.util.Log.d("Message2ViewModel", "Updated conversation status in SMS Database: $rowsUpdated rows for threadId: $threadId")
             
         } catch (e: Exception) {
             android.util.Log.e("Message2ViewModel", "Error updating conversation status in SMS Database for threadId: $threadId", e)
         }
     }
     
     /**
      * Cập nhật tin nhắn đã đọc trong SMS Database - giống Messages app
      */
     private fun markMessageReadInSmsDatabase(messageId: Long, isMMS: Boolean) {
        try {
            val uri = if (isMMS) Telephony.Mms.CONTENT_URI else Telephony.Sms.CONTENT_URI
            val contentValues = ContentValues().apply {
                if (isMMS) {
                    put(Telephony.Mms.READ, 1)
                    put(Telephony.Mms.SEEN, 1)
                } else {
                    put(Telephony.Sms.READ, 1)
                    put(Telephony.Sms.SEEN, 1)
                }
            }
            val selection = if (isMMS) "${Telephony.Mms._ID} = ?" else "${Telephony.Sms._ID} = ?"
            val selectionArgs = arrayOf(messageId.toString())
            
            val rowsUpdated = contentResolver.update(uri, contentValues, selection, selectionArgs)
            android.util.Log.d("Message2ViewModel", "Updated ${if (isMMS) "MMS" else "SMS"} Database: $rowsUpdated rows for messageId: $messageId")
            
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error updating ${if (isMMS) "MMS" else "SMS"} Database for messageId: $messageId", e)
        }
    }


    private fun blockNumber(phoneNumber: String?) {
        val targetNumber = phoneNumber ?: state.value.participants.firstOrNull()
        if (targetNumber != null) {
            // TODO: Implement blocking logic
            _state.update { 
                it.copy(error = "Tính năng chặn số đang được phát triển")
            }
        }
    }

    private fun unblockNumber(phoneNumber: String) {
        // TODO: Implement unblocking logic
        _state.update { 
            it.copy(error = "Tính năng bỏ chặn số đang được phát triển")
        }
    }

    private fun deleteConversation(threadId: Long?) {
        val targetThreadId = threadId ?: state.value.threadId
        // TODO: Implement conversation deletion
        _state.update { 
            it.copy(error = "Tính năng xóa cuộc trò chuyện đang được phát triển")
        }
    }

    private fun renameConversation(newTitle: String) {
        _state.update { 
            it.copy(conversationTitle = newTitle)
        }
        // TODO: Update database
    }

    private fun archiveConversation(threadId: Long?) {
        // TODO: Implement archiving logic
        _state.update { 
            it.copy(error = "Tính năng lưu trữ đang được phát triển")
        }
    }

    private fun searchMessages(query: String) {
        // TODO: Implement message search
    }

    private fun selectMessage(messageId: Long) {
        _state.update { 
            it.copy(
                selectedMessages = it.selectedMessages + messageId
            )
        }
    }

    private fun deselectMessage(messageId: Long) {
        _state.update { 
            it.copy(
                selectedMessages = it.selectedMessages.filter { it != messageId }
            )
        }
    }

    private fun selectAllMessages() {
        _state.update { 
            it.copy(
                selectedMessages = it.messages.map { it.id }
            )
        }
    }

    private fun deselectAllMessages() {
        _state.update { 
            it.copy(selectedMessages = emptyList())
        }
    }

    private fun toggleSelectionMode() {
        _state.update { 
            it.copy(
                isSelectionMode = !it.isSelectionMode,
                selectedMessages = emptyList()
            )
        }
    }

    private fun updatePermissionStatus() {
        viewModelScope.launch {
            try {
                val hasSmsPermission = context.checkSelfPermission(android.Manifest.permission.READ_SMS) == android.content.pm.PackageManager.PERMISSION_GRANTED
                val isDefaultSmsApp = isDefaultSmsApp(context)
                
                android.util.Log.d("Message2ViewModel", "SMS Permission: $hasSmsPermission, Default SMS App: $isDefaultSmsApp")
                
                _state.update { 
                    it.copy(
                        hasSmsPermission = hasSmsPermission,
                        isDefaultSmsApp = isDefaultSmsApp
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("Message2ViewModel", "Error checking permissions", e)
            }
        }
    }

    private fun checkDefaultSmsApp() {
        viewModelScope.launch {
            try {
                val isDefault = isDefaultSmsApp(context)
                android.util.Log.d("Message2ViewModel", "Is Default SMS App: $isDefault")
                
                _state.update { 
                    it.copy(isDefaultSmsApp = isDefault)
                }
                
                // Also check if there are any messages in the database
                checkDatabaseForMessages()
            } catch (e: Exception) {
                android.util.Log.e("Message2ViewModel", "Error checking default SMS app", e)
            }
        }
    }
    
    private fun checkDatabaseForMessages() {
        try {
            // Check SMS table
            val smsUri = Uri.parse("content://sms")
            val smsCursor = contentResolver.query(smsUri, null, null, null, null)
            val smsCount = smsCursor?.count ?: 0
            smsCursor?.close()
            
            // Check MMS table
            val mmsUri = Uri.parse("content://mms")
            val mmsCursor = contentResolver.query(mmsUri, null, null, null, null)
            val mmsCount = mmsCursor?.count ?: 0
            mmsCursor?.close()
            
            // Check Threads table
            val threadsUri = Uri.parse("content://mms-sms/conversations")
            val threadsCursor = contentResolver.query(threadsUri, null, null, null, null)
            val threadsCount = threadsCursor?.count ?: 0
            threadsCursor?.close()
            
            android.util.Log.d("Message2ViewModel", "Database check - SMS: $smsCount, MMS: $mmsCount, Threads: $threadsCount")
            
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error checking database", e)
        }
    }

    private fun refreshMessages() {
        val currentThreadId = state.value.threadId
        if (currentThreadId > 0) {
            // Reset flags để có thể load thêm tin nhắn cũ
            allMessagesFetched = false
            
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
        }
    }
    
    private fun setInitialData(event: Message2Event.SetInitialData) {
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
    
    private fun setupContentObservers() {
        try {
            val currentThreadId = state.value.threadId
            if (currentThreadId > 0) {
                android.util.Log.d("Message2ViewModel", "Setting up ContentObservers for threadId: $currentThreadId")
                
                // Observer cho SMS changes
                smsObserver = object : ContentObserver(null) {
                    override fun onChange(selfChange: Boolean) {
                        android.util.Log.d("Message2ViewModel", "SMS database changed, refreshing messages")
                        refreshMessages()
                    }
                }
                
                // Observer cho MMS changes
                mmsObserver = object : ContentObserver(null) {
                    override fun onChange(selfChange: Boolean) {
                        android.util.Log.d("Message2ViewModel", "MMS database changed, refreshing messages")
                        refreshMessages()
                    }
                }
                
                // Observer cho threads changes
                threadsObserver = object : ContentObserver(null) {
                    override fun onChange(selfChange: Boolean) {
                        android.util.Log.d("Message2ViewModel", "Threads database changed, refreshing messages")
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
                
                android.util.Log.d("Message2ViewModel", "ContentObservers registered successfully")
            }
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error setting up ContentObservers", e)
        }
    }
    
    private fun setupEventBus() {
        try {
            eventBus = EventBus.getDefault()
            eventBus?.register(this)
            android.util.Log.d("Message2ViewModel", "EventBus registered successfully")
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error setting up EventBus", e)
        }
    }
    
    @Subscribe(threadMode = ThreadMode.ASYNC)
    fun refreshMessages(event: Events.RefreshMessages) {
        android.util.Log.d("Message2ViewModel", "Received RefreshMessages event, refreshing messages")
        refreshMessages()
    }
    
    // Function để test EventBus - có thể gọi từ UI
    fun postRefreshEvent() {
        try {
            eventBus?.post(Events.RefreshMessages())
            android.util.Log.d("Message2ViewModel", "Posted RefreshMessages event")
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error posting RefreshMessages event", e)
        }
    }
    
    private fun scrollToMessage(messageId: Long) {
        // This will be handled by the UI to scroll to the specific message
        // For now, we just store the messageId in state
        _state.update { it.copy(searchedMessageId = messageId) }
    }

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
            
            android.util.Log.d("Message2ViewModel", "ContentObservers cleaned up")
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error cleaning up ContentObservers", e)
        }
        
        // Cleanup EventBus
        try {
            eventBus?.unregister(this)
            eventBus = null
            android.util.Log.d("Message2ViewModel", "EventBus cleaned up")
        } catch (e: Exception) {
            android.util.Log.e("Message2ViewModel", "Error cleaning up EventBus", e)
        }
    }
    
    // Helper functions
    private fun getFileNameFromUri(uri: Uri): String {
        return try {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                cursor.moveToFirst()
                cursor.getString(nameIndex) ?: "file"
            } ?: "file"
        } catch (e: Exception) {
            "file"
        }
    }

    private fun loadContactInfo(contactUri: Uri): ContactInfo? {
        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME,
            ContactsContract.Contacts.HAS_PHONE_NUMBER
        )
        
        contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME))
                val hasPhone = cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.HAS_PHONE_NUMBER)) == 1
                
                if (hasPhone) {
                    val phoneNumber = getContactPhoneNumber(id)
                    return ContactInfo(id, name ?: "", phoneNumber)
                }
            }
        }
        return null
    }

    private fun getContactPhoneNumber(contactId: Long): String {
        val phoneUri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val selection = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"
        val selectionArgs = arrayOf(contactId.toString())
        
        contentResolver.query(phoneUri, null, selection, selectionArgs, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)) ?: ""
            }
        }
        return ""
    }

    private fun createVcfContent(contactInfo: ContactInfo): String {
        return """
            BEGIN:VCARD
            VERSION:3.0
            FN:${contactInfo.name}
            TEL:${contactInfo.phoneNumber}
            END:VCARD
        """.trimIndent()
    }

    // Data classes for internal use
    private data class ConversationInfo(
        val threadId: Long,
        val date: Long,
        val messageCount: Int,
        val recipientIds: String
    )
    
    private data class ContactInfo(
        val id: Long,
        val name: String,
        val phoneNumber: String
    )
}
