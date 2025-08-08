package com.f19.chat.message.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.net.Uri
import android.provider.Telephony
import android.telephony.SubscriptionManager
import android.telephony.SmsManager
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.common.Events
import com.f19.chat.create_message.viewmodel.NewConversationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import javax.inject.Inject
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.contacts.Contact
import com.f19.chat.message.data.Message
import com.f19.chat.message.data.MessageAttachment
import com.f19.model.Attachment
import com.f19.chat.message.data.SimInfo
import com.f19.chat.message.data.ThreadItem
import com.f19.common.BlockedNumbersManager
import com.f19.common.utils.SmsUtils
import com.f19.local.repository.CachedMessageLocalRepository
import com.f19.chat.message.data.MessageStatusItem
import kotlinx.coroutines.flow.asStateFlow


// BroadcastReceiver để xử lý SMS sent status
class SmsStatusSentReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        android.util.Log.d("SmsStatusSentReceiver", "Received broadcast: ${intent?.action}")
        android.util.Log.d("SmsStatusSentReceiver", "Result code: $resultCode")
        
        if (context == null || intent == null) return
        
        val resultCode = resultCode
        val messageUri = intent.data
        
        android.util.Log.d("SmsStatusSentReceiver", "Message URI: $messageUri")
        
        if (messageUri != null) {
            val messageId = messageUri.lastPathSegment
            android.util.Log.d("SmsStatusSentReceiver", "Message ID: $messageId")
            
            if (messageId != null) {
                val type = if (resultCode == android.app.Activity.RESULT_OK) {
                    android.provider.Telephony.Sms.MESSAGE_TYPE_SENT
                } else {
                    android.provider.Telephony.Sms.MESSAGE_TYPE_FAILED
                }
                
                try {
                    val values = android.content.ContentValues().apply {
                        put(android.provider.Telephony.Sms.TYPE, type)
                    }
                    context.contentResolver.update(messageUri, values, null, null)
                    
                    if (resultCode == android.app.Activity.RESULT_OK) {
                        // Gửi thành công - thêm ThreadSent
                        android.util.Log.d("SmsStatusSentReceiver", "Posting SmsSentEvent for: $messageId")
                        EventBus.getDefault().post(SmsSentEvent(messageId))
                    } else {
                        // Gửi thất bại - thêm ThreadError
                        android.util.Log.d("SmsStatusSentReceiver", "Posting SmsFailedEvent for: $messageId")
                        EventBus.getDefault().post(SmsFailedEvent(messageId))
                    }
                    
                    EventBus.getDefault().post(RefreshMessagesEvent)
                } catch (e: Exception) {
                    android.util.Log.e("MessageViewModel", "SMS error updating database: ${e.message}")
                }
            }
        }
    }
}

// BroadcastReceiver để xử lý SMS delivered status
class SmsStatusDeliveredReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        
        val resultCode = resultCode
        val tempMessageId = intent.getStringExtra("temp_message_id")
        
        if (tempMessageId != null) {
            if (resultCode == android.app.Activity.RESULT_OK) {
                android.util.Log.d("MessageViewModel", "SMS delivered successfully: $tempMessageId")
            } else {
                android.util.Log.e("MessageViewModel", "SMS delivery failed: $tempMessageId")
            }
        }
    }
}

// Event để refresh messages (giống Messages app)
object RefreshMessagesEvent

// Event để xử lý SMS thất bại
data class SmsFailedEvent(val messageId: String)

// Event để xử lý SMS gửi thành công
data class SmsSentEvent(val messageId: String)

// Constants cho SMS delivery
object SendStatusReceiver {
    const val SMS_SENT_ACTION = "com.f19.truecaller.SMS_SENT"
    const val SMS_DELIVERED_ACTION = "com.f19.truecaller.SMS_DELIVERED"
    const val EXTRA_SUB_ID = "subId"
}

// Constants cho giới hạn tin nhắn
object MessageConstants {
    const val MESSAGES_LIMIT = 30 // Giới hạn tin nhắn như project Messages gốc
}

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val context: Context,
    private val savedStateHandle: SavedStateHandle,
    private val messageCacheRepository: CachedMessageLocalRepository
) : ViewModel() {

    private val _hasSmsPermission = MutableStateFlow(hasPermission())
    val hasSmsPermission: StateFlow<Boolean> = _hasSmsPermission

    private val _hasSendSmsPermission = MutableStateFlow(hasSendPermission())
    val hasSendSmsPermission: StateFlow<Boolean> = _hasSendSmsPermission

    private val _hasPhoneStatePermission = MutableStateFlow(hasPhoneStatePermission())
    val hasPhoneStatePermission: StateFlow<Boolean> = _hasPhoneStatePermission

    private val _hasMmsPermission = MutableStateFlow(hasMmsPermission())
    val hasMmsPermission: StateFlow<Boolean> = _hasMmsPermission

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages
    
    private val _threadItems = MutableStateFlow<List<ThreadItem>>(emptyList())
    val threadItems: StateFlow<List<ThreadItem>> = _threadItems

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _simInfoList = MutableStateFlow<List<SimInfo>>(emptyList())
    val simInfoList: StateFlow<List<SimInfo>> = _simInfoList

    private val _selectedSim = MutableStateFlow<SimInfo?>(null)
    val selectedSim: StateFlow<SimInfo?> = _selectedSim

    // Thêm StateFlow cho số điện thoại
    private val _phoneNumber = MutableStateFlow<String?>(null)
    val phoneNumber: StateFlow<String?> = _phoneNumber

    // Thêm StateFlow cho display name (tên trong danh bạ hoặc số điện thoại)
    private val _contactDisplayName = MutableStateFlow<String?>(null)
    val contactDisplayName: StateFlow<String?> = _contactDisplayName

    // Contacts list
    private val _allContacts = MutableStateFlow<List<Contact>>(emptyList())
    val allContacts: StateFlow<List<Contact>> = _allContacts

    // Selection mode states
    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode

    private val _selectedMessages = MutableStateFlow<Set<String>>(emptySet())
    val selectedMessages: StateFlow<Set<String>> = _selectedMessages

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting

    // Trạng thái để track tin nhắn cần gửi lại
    private val _messageToResend = MutableStateFlow<String?>(null)
    val messageToResend: StateFlow<String?> = _messageToResend

    // Cache cho contact names để tăng tốc độ
    private val contactNameCache = mutableMapOf<String, String>()
    
    // Thêm StateFlow cho status items
    private val _messageStatusItems = MutableStateFlow<List<MessageStatusItem>>(emptyList())
    val messageStatusItems: StateFlow<List<MessageStatusItem>> = _messageStatusItems.asStateFlow()

    init {
        loadContacts()
        // Đăng ký EventBus để xử lý SMS failed event
        EventBus.getDefault().register(this)
    }
    
    @Subscribe
    fun onSmsFailed(event: SmsFailedEvent) {
        android.util.Log.d("MessageViewModel", "Received SmsFailedEvent: ${event.messageId}")
        viewModelScope.launch {
            // Cập nhật tin nhắn thành FAILED
            _messages.value = _messages.value.map { 
                if (it.id == event.messageId) it.copy(type = Telephony.Sms.MESSAGE_TYPE_FAILED, isFailed = true) else it 
            }
            // Update status items và cache
            updateMessageStatusItems(_messages.value)
            messageCacheRepository.updateMessageStatus(event.messageId, "FAILED")
            android.util.Log.d("MessageViewModel", "Message failed: ${event.messageId}")
        }
    }
    
    @Subscribe
    fun onSmsSent(event: SmsSentEvent) {
        android.util.Log.d("MessageViewModel", "Received SmsSentEvent: ${event.messageId}")
        viewModelScope.launch {
            // Cập nhật tin nhắn thành SENT
            _messages.value = _messages.value.map { 
                if (it.id == event.messageId) it.copy(type = Telephony.Sms.MESSAGE_TYPE_SENT, status = Telephony.Sms.STATUS_COMPLETE) else it 
            }
            // Update status items và cache
            updateMessageStatusItems(_messages.value)
            messageCacheRepository.updateMessageStatus(event.messageId, "SENT")
            android.util.Log.d("MessageViewModel", "Message sent successfully: ${event.messageId}")
        }
    }

    private fun loadContacts() {
        val privateCursor =
            context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            val allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }

            _allContacts.value = allContacts
        }
    }

    private fun findContactNameByPhoneNumber(phoneNumber: String): String? {
        val cleanedQuery = phoneNumber.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
        
        return _allContacts.value.find { contact ->
            contact.phoneNumbers.any { phone ->
                val cleanedPhone = phone.value.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
                cleanedPhone.contains(cleanedQuery) || cleanedQuery.contains(cleanedPhone)
            }
        }?.name
    }

    private fun updateDisplayName(phoneNumber: String?) {
        if (phoneNumber != null) {
            // Kiểm tra cache trước
            contactNameCache[phoneNumber]?.let { cachedName ->
                _contactDisplayName.value = cachedName
                return
            }
            
            val contactName = findContactNameByPhoneNumber(phoneNumber)
            val displayName = contactName ?: phoneNumber
            // Cache kết quả
            contactNameCache[phoneNumber] = displayName
            _contactDisplayName.value = displayName
        } else {
            _contactDisplayName.value = "Đang tải..."
        }
    }

    fun updatePermissionStatus() {
        _hasSmsPermission.value = hasPermission()
    }

    fun updateSendPermissionStatus() {
        _hasSendSmsPermission.value = hasSendPermission()
    }

    fun updatePhoneStatePermissionStatus() {
        _hasPhoneStatePermission.value = hasPhoneStatePermission()
    }

    private fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasSendPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasPhoneStatePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasMmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, "android.permission.READ_MMS"
        ) == PackageManager.PERMISSION_GRANTED
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    fun loadMessages(threadId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            if (hasPermission()) {
                try {
                    // 1. Load từ cache trước (nhanh)
                    val cachedMessages = messageCacheRepository.getCachedMessages(threadId)
                    if (cachedMessages.isNotEmpty()) {
                        _messages.value = cachedMessages
                        updateMessageStatusItems(cachedMessages)
                        // Auto scroll ngay lập tức
                        scrollToBottom()
                    }
                    
                    // 2. Sync với SMS provider (background)
                    withContext(Dispatchers.IO) {
                        // Lấy số điện thoại trước (có thể null cho threadId mới)
                        val phoneNumber = getPhoneNumberFromThreadId(threadId)
                        _phoneNumber.value = phoneNumber ?: "Đang tải..."
                        
                        // Cập nhật display name (tên contact hoặc số điện thoại)
                        updateDisplayName(phoneNumber)

                        // Load SMS messages
                        val smsCursor = context.contentResolver.query(
                            Telephony.Sms.CONTENT_URI,
                            arrayOf(
                                Telephony.Sms._ID,
                                Telephony.Sms.ADDRESS,
                                Telephony.Sms.BODY,
                                Telephony.Sms.DATE,
                                Telephony.Sms.TYPE,
                                Telephony.Sms.READ,
                                Telephony.Sms.SUBSCRIPTION_ID
                            ),
                            "${Telephony.Sms.THREAD_ID} = ?",
                            arrayOf(threadId.toString()),
                            "${Telephony.Sms.DATE} ASC"
                        )
                        
                        val messages = mutableListOf<Message>()
                        smsCursor?.use {
                            val idIndex = it.getColumnIndex(Telephony.Sms._ID)
                            val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                            val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
                            val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)
                            val readIndex = it.getColumnIndex(Telephony.Sms.READ)
                            val subscriptionIdIndex = it.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)

                            while (it.moveToNext()) {
                                val messageId = it.getLong(idIndex).toString()
                                val body = it.getString(bodyIndex) ?: ""
                                val date = it.getLong(dateIndex)
                                val type = it.getInt(typeIndex)
                                val isRead = it.getInt(readIndex) == 1
                                val isFailed = type == Telephony.Sms.MESSAGE_TYPE_FAILED
                                val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT || type == Telephony.Sms.MESSAGE_TYPE_OUTBOX || isFailed
                                Log.d("MessageViewModel", "Loading message: id=$messageId, type=$type, isSent=$isSent, isFailed=$isFailed")
                                val subscriptionId = if (subscriptionIdIndex >= 0) it.getInt(subscriptionIdIndex) else -1

                                // Convert subscriptionId to simSlot (1 or 2)
                                val simSlot = if (_simInfoList.value.isNotEmpty()) {
                                    _simInfoList.value.indexOfFirst { sim -> sim.subscriptionId == subscriptionId }.let { index ->
                                        if (index >= 0) index + 1 else 1
                                    }
                                } else {
                                    if (subscriptionId > 0) 1 else 1
                                }
                                
                                messages.add(
                                    Message(
                                        messageId,
                                        body,
                                        date,
                                        isSent,
                                        isRead,
                                        simSlot,
                                        isFailed,
                                        type
                                    )
                                )
                            }
                        }
                        
                        // Load MMS messages
                        val mmsMessages = loadMMSMessages(threadId)
                        messages.addAll(mmsMessages)
                        
                        // Giới hạn số lượng tin nhắn như project Messages gốc
                        val finalMessages = if (messages.size > MessageConstants.MESSAGES_LIMIT) {
                            messages.takeLast(MessageConstants.MESSAGES_LIMIT)
                        } else {
                            messages
                        }
                        
                        // Update cache và UI
                        messageCacheRepository.cacheMessages(finalMessages, threadId)
                        _messages.value = finalMessages
                        updateMessageStatusItems(finalMessages)
                        
                        Log.d("MessageViewModel", "Loaded ${finalMessages.size} messages for thread $threadId")
                    }
                } catch (e: Exception) {
                    _error.value = "Lỗi khi tải tin nhắn: ${e.message}"
                    Log.e("MessageViewModel", "Error loading messages", e)
                }
            }
            _isLoading.value = false
        }
    }



    // Load MMS messages
    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun loadMMSMessages(threadId: Long): List<Message> {
        return withContext(Dispatchers.IO) {
            try {
                val mmsUri = Telephony.Mms.CONTENT_URI
                val projection = arrayOf(
                    Telephony.Mms._ID,
                    Telephony.Mms.DATE,
                    Telephony.Mms.READ,
                    Telephony.Mms.MESSAGE_BOX,
                    Telephony.Mms.THREAD_ID,
                    Telephony.Mms.SUBSCRIPTION_ID,
                    Telephony.Mms.STATUS
                )
                
                val selection = "${Telephony.Mms.THREAD_ID} = ?"
                val selectionArgs = arrayOf(threadId.toString())
                val sortOrder = "${Telephony.Mms.DATE} ASC"
                
                val mmsMessages = mutableListOf<Message>()
                val cursor = context.contentResolver.query(
                    mmsUri, projection, selection, selectionArgs, sortOrder, null
                )
                
                cursor?.use {
                    val idIndex = it.getColumnIndex(Telephony.Mms._ID)
                    val dateIndex = it.getColumnIndex(Telephony.Mms.DATE)
                    val readIndex = it.getColumnIndex(Telephony.Mms.READ)
                    val typeIndex = it.getColumnIndex(Telephony.Mms.MESSAGE_BOX)
                    val subscriptionIdIndex = it.getColumnIndex(Telephony.Mms.SUBSCRIPTION_ID)
                    val statusIndex = it.getColumnIndex(Telephony.Mms.STATUS)
                    
                    while (it.moveToNext()) {
                        val mmsId = it.getLong(idIndex)
                        val date = it.getLong(dateIndex)
                        val isRead = it.getInt(readIndex) == 1
                        val type = it.getInt(typeIndex)
                        val subscriptionId = if (subscriptionIdIndex >= 0) it.getInt(subscriptionIdIndex) else -1
                        val status = if (statusIndex >= 0) it.getInt(statusIndex) else 0
                        
                        val isSent = type == Telephony.Mms.MESSAGE_BOX_SENT
                        val isFailed = type == Telephony.Mms.MESSAGE_BOX_FAILED
                        
                        // Load MMS attachment
                        val attachment = loadMmsAttachment(mmsId)
                        
                        // Convert subscriptionId to simSlot
                        val simSlot = if (_simInfoList.value.isNotEmpty()) {
                            _simInfoList.value.indexOfFirst { sim -> sim.subscriptionId == subscriptionId }.let { index ->
                                if (index >= 0) index + 1 else 1
                            }
                        } else {
                            if (subscriptionId > 0) 1 else 1
                        }
                        
                        mmsMessages.add(Message(
                            id = mmsId.toString(),
                            text = attachment.text,
                            timestamp = date,
                            isSent = isSent,
                            isRead = isRead,
                            simSlot = simSlot,
                            isFailed = isFailed,
                            type = type,
                            isMMS = true,
                            attachment = attachment
                        ))
                    }
                }
                
                mmsMessages
            } catch (e: Exception) {
                Log.e("MessageViewModel", "Error loading MMS messages", e)
                emptyList()
            }
        }
    }
    
    // Load MMS attachment
    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun loadMmsAttachment(mmsId: Long): MessageAttachment {
        return withContext(Dispatchers.IO) {
            try {
                val uri = Telephony.Mms.Part.CONTENT_URI
                val projection = arrayOf(
                    Telephony.Mms.Part._ID,
                    Telephony.Mms.Part.CONTENT_TYPE,
                    Telephony.Mms.Part.TEXT
                )
                val selection = "${Telephony.Mms.Part.MSG_ID} = ?"
                val selectionArgs = arrayOf(mmsId.toString())
                
                val attachments = mutableListOf<Attachment>()
                val attachment = MessageAttachment(mmsId, "", attachments)
                val cursor = context.contentResolver.query(uri, projection, selection, selectionArgs, null)
                
                cursor?.use {
                    val idIndex = it.getColumnIndex(Telephony.Mms.Part._ID)
                    val contentTypeIndex = it.getColumnIndex(Telephony.Mms.Part.CONTENT_TYPE)
                    val textIndex = it.getColumnIndex(Telephony.Mms.Part.TEXT)
                    
                    while (it.moveToNext()) {
                        val partId = it.getLong(idIndex)
                        val contentType = it.getString(contentTypeIndex) ?: ""
                        val text = it.getString(textIndex) ?: ""
                        
                        when {
                            contentType == "text/plain" -> {
                                attachment.text = text
                            }
                            contentType.startsWith("image/") || contentType.startsWith("video/") -> {
                                val fileUri = Uri.withAppendedPath(uri, partId.toString())
                                attachments.add(Attachment(
                                    id = partId,
                                    messageId = mmsId,
                                    uriString = fileUri.toString(),
                                    mimetype = contentType,
                                    width = 0,
                                    height = 0,
                                    filename = ""
                                ))
                            }
                            contentType != "application/smil" -> {
                                val fileUri = Uri.withAppendedPath(uri, partId.toString())
                                attachments.add(Attachment(
                                    id = partId,
                                    messageId = mmsId,
                                    uriString = fileUri.toString(),
                                    mimetype = contentType,
                                    width = 0,
                                    height = 0,
                                    filename = ""
                                ))
                            }
                        }
                    }
                }
                
                attachment
            } catch (e: Exception) {
                Log.e("MessageViewModel", "Error loading MMS attachment", e)
                MessageAttachment(mmsId, "", emptyList())
            }
        }
    }

    fun loadSimInfo() {
        viewModelScope.launch {
            if (hasPhoneStatePermission()) {
                try {
                    withContext(Dispatchers.IO) {
                        val subscriptionManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            context.getSystemService(SubscriptionManager::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            SubscriptionManager.from(context)
                        }
                        val sims = subscriptionManager.activeSubscriptionInfoList?.map {
                            SimInfo(
                                subscriptionId = it.subscriptionId,
                                displayName = it.displayName?.toString() ?: "SIM ${it.simSlotIndex + 1}"
                            )
                        } ?: emptyList()
                        _simInfoList.value = sims
                        if (sims.isNotEmpty() && _selectedSim.value == null) {
                            _selectedSim.value = sims.first()
                        }
                        Log.d("MessageViewModel", "Loaded ${sims.size} SIM cards")
                    }
                } catch (e: Exception) {
                    _error.value = "Lỗi khi tải thông tin SIM: ${e.message}"
                    Log.e("MessageViewModel", "Error loading SIM info", e)
                }
            }
        }
    }

    fun selectSim(sim: SimInfo) {
        _selectedSim.value = sim
    }

    fun sendMessage(threadId: Long, text: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            // Xóa tin nhắn thất bại cũ nếu gửi lại
            val resendMessageId = _messageToResend.value
            if (resendMessageId != null) {
                _messages.value = _messages.value.filter { it.id != resendMessageId }
                _messageToResend.value = null
            }
            
            // Gửi RefreshMessages event để cập nhật tin nhắn
            EventBus.getDefault().post(Events.RefreshMessages())
            
            try {
                val phoneNumber = getPhoneNumberFromThreadId(threadId)
                if (phoneNumber == null) {
                    _error.value = "Không tìm thấy số điện thoại để gửi tin nhắn"
                    return@launch
                }
                
                val smsManager = _selectedSim.value?.let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        @Suppress("DEPRECATION")
                        SmsManager.getSmsManagerForSubscriptionId(it.subscriptionId)
                    } else {
                        @Suppress("DEPRECATION")
                        SmsManager.getDefault()
                    }
                } ?: run {
                    @Suppress("DEPRECATION")
                    SmsManager.getDefault()
                }

                val parts = smsManager.divideMessage(text)
                
                // Tạo message trong database với TYPE = OUTBOX (giống project Messages)
                val messageUri = insertSmsMessage(
                    phoneNumber = phoneNumber,
                    text = text,
                    timestamp = System.currentTimeMillis(),
                    threadId = threadId,
                    subscriptionId = _selectedSim.value?.subscriptionId
                )
                
                val messageId = messageUri.lastPathSegment ?: "${System.currentTimeMillis()}_${text.hashCode()}"
                val newMessage = Message(
                    messageId, text, System.currentTimeMillis(), true, true,
                    _selectedSim.value?.let { sim ->
                        _simInfoList.value.indexOfFirst { it.subscriptionId == sim.subscriptionId }.let { index ->
                            if (index >= 0) index + 1 else 1
                        }
                    } ?: 1, false, Telephony.Sms.MESSAGE_TYPE_OUTBOX, false, null, Telephony.Sms.STATUS_PENDING
                )
                Log.d("MessageViewModel", "Created message with OUTBOX type: id=$messageId")
                _messages.value = _messages.value + newMessage
                
                // Update status items để hiển thị animation
                updateMessageStatusItems(_messages.value)
                
                // Cache message mới
                messageCacheRepository.cacheMessages(listOf(newMessage), threadId)

                if (parts.size > 1) {
                    // Gửi tin nhắn dài (multipart SMS)
                    try {
                        val sentIntents = ArrayList<PendingIntent>()
                        val deliveredIntents = ArrayList<PendingIntent?>()
                        
                        for (i in parts.indices) {
                            val sentIntent = Intent(SendStatusReceiver.SMS_SENT_ACTION, messageUri, context, SmsStatusSentReceiver::class.java).apply {
                                putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                            }
                            
                            var flags = PendingIntent.FLAG_UPDATE_CURRENT
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                flags = flags or PendingIntent.FLAG_MUTABLE
                            }
                            
                            sentIntents.add(PendingIntent.getBroadcast(context, i, sentIntent, flags))
                            
                            if (i == parts.size - 1) {
                                val deliveredIntent = Intent(SendStatusReceiver.SMS_DELIVERED_ACTION, messageUri, context, SmsStatusDeliveredReceiver::class.java).apply {
                                    putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                                }
                                deliveredIntents.add(PendingIntent.getBroadcast(context, i, deliveredIntent, flags))
                            } else {
                                deliveredIntents.add(null)
                            }
                        }
                        
                        smsManager.sendMultipartTextMessage(phoneNumber, null, parts, sentIntents, deliveredIntents)
                        
                    } catch (e: Exception) {
                        // Cập nhật tin nhắn thành FAILED nếu gửi thất bại
                        _messages.value = _messages.value.map { 
                            if (it.id == messageId) it.copy(type = Telephony.Sms.MESSAGE_TYPE_FAILED, isFailed = true) else it 
                        }
                        updateMessageStatusItems(_messages.value)
                        messageCacheRepository.updateMessageStatus(messageId, "FAILED")
                        throw e
                    }
                } else {
                    // Gửi tin nhắn ngắn
                    try {
                        val sentIntent = Intent(SendStatusReceiver.SMS_SENT_ACTION, messageUri, context, SmsStatusSentReceiver::class.java).apply {
                            putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                        }
                        val deliveredIntent = Intent(SendStatusReceiver.SMS_DELIVERED_ACTION, messageUri, context, SmsStatusDeliveredReceiver::class.java).apply {
                            putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                        }
                        
                        var flags = PendingIntent.FLAG_UPDATE_CURRENT
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                            flags = flags or PendingIntent.FLAG_MUTABLE
                        }
                        
                        val sentPendingIntent = PendingIntent.getBroadcast(context, 0, sentIntent, flags)
                        val deliveredPendingIntent = PendingIntent.getBroadcast(context, 0, deliveredIntent, flags)
                        
                        smsManager.sendTextMessage(phoneNumber, null, text, sentPendingIntent, deliveredPendingIntent)
                        
                    } catch (e: Exception) {
                        // Cập nhật tin nhắn thành FAILED nếu gửi thất bại
                        _messages.value = _messages.value.map { 
                            if (it.id == messageId) it.copy(type = Telephony.Sms.MESSAGE_TYPE_FAILED, isFailed = true) else it 
                        }
                        updateMessageStatusItems(_messages.value)
                        messageCacheRepository.updateMessageStatus(messageId, "FAILED")
                        throw e
                    }
                }
                
            } catch (e: Exception) {
                _error.value = "Lỗi khi gửi tin nhắn: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Map để lưu phoneNumber cho threadId mới
    private val threadPhoneMap = mutableMapOf<Long, String>()

    @SuppressLint("Range")
    fun getPhoneNumberFromThreadId(threadId: Long): String? {
        // Check NewConversationHelper cho cuộc trò chuyện mới
        NewConversationHelper.getPhoneNumberForThread(threadId)?.let { phoneNumber ->
            threadPhoneMap[threadId] = phoneNumber
            return phoneNumber
        }
        
        // Check local cache
        threadPhoneMap[threadId]?.let { return it }
        
        var phoneNumber: String? = null
        try {
            val cursor = context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS),
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString()),
                null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    phoneNumber = it.getString(it.getColumnIndex(Telephony.Sms.ADDRESS))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MessageViewModel", "Lỗi khi lấy số điện thoại: ${e.message}")
        }
        
        if (phoneNumber != null) {
            threadPhoneMap[threadId] = phoneNumber!!
        }
        
        return phoneNumber
    }

    fun setPhoneNumberForThread(threadId: Long, phoneNumber: String) {
        threadPhoneMap[threadId] = phoneNumber
        _phoneNumber.value = phoneNumber
    }

    fun markMessagesAsRead(threadId: Long) {
        viewModelScope.launch {
            if (hasPermission()) {
                try {
                    val success = SmsUtils.markMessagesAsRead(context, threadId)
                    if (success) {
                        // Hủy thông báo
                        val notificationId = threadId.hashCode()
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                            val notificationManager = NotificationManagerCompat.from(context)
                            notificationManager.cancel(notificationId)
                            android.util.Log.d("MessageViewModel", "Hủy thông báo với notificationId: $notificationId")
                        } else {
                            android.util.Log.d("MessageViewModel", "Missing POST_NOTIFICATIONS permission")
                        }
                    } else {
                        android.util.Log.d("MessageViewModel", "Không thể đánh dấu tin nhắn đã đọc (có thể do không phải SMS mặc định)")
                    }
                } catch (e: Exception) {
                    _error.value = "Lỗi khi đánh dấu tin nhắn là đã đọc: ${e.message}"
                    android.util.Log.e("MessageViewModel", "Error marking messages as read: ${e.message}")
                }
            }
        }
    }

    // Selection mode methods
    fun toggleSelectionMode() {
        _selectionMode.value = !_selectionMode.value
        if (!_selectionMode.value) {
            _selectedMessages.value = emptySet()
        }
    }

    fun toggleMessageSelection(messageId: String) {
        val currentSelected = _selectedMessages.value
        _selectedMessages.value = if (messageId in currentSelected) {
            currentSelected - messageId
        } else {
            currentSelected + messageId
        }
        if (_selectedMessages.value.isEmpty()) {
            _selectionMode.value = false
        }
    }

    fun selectAllMessages() {
        val allMessageIds = _messages.value.map { it.id }.toSet()
        _selectedMessages.value = allMessageIds
    }

    fun deselectAllMessages() {
        _selectedMessages.value = emptySet()
    }

    fun deleteSelectedMessages() {
        viewModelScope.launch {
            val selectedIds = _selectedMessages.value
            if (selectedIds.isEmpty()) return@launch

            // Kiểm tra permission

            _isLoading.value = true
            _error.value = null
            _isDeleting.value = true

            try {
                // Xóa trong database
                withContext(Dispatchers.IO) {
                    selectedIds.forEach { messageId ->
                        val realId = messageId.split("_").first()
                        context.contentResolver.delete(
                            Telephony.Sms.CONTENT_URI,
                            "${Telephony.Sms._ID} = ? OR ${Telephony.Sms.DATE} = ?",
                            arrayOf(realId, realId)
                        )
                    }
                }

                // Cập nhật UI
                _messages.value = _messages.value.filter { it.id !in selectedIds }
                _selectedMessages.value = emptySet()
                _selectionMode.value = false

                // Cập nhật danh sách hội tho
                EventBus.getDefault().post(Events.RefreshConversations())

            } catch (e: Exception) {
                android.util.Log.e("MessageViewModel", "Lỗi khi xóa tin nhắn", e)
                _error.value = "Lỗi khi xóa tin nhắn: ${e.message}"
            } finally {
                _isLoading.value = false
                _isDeleting.value = false
            }
        }
    }

    fun setMessageToResend(messageId: String) {
        _messageToResend.value = messageId
    }

    // Function để clear tin nhắn cần gửi lại
    fun clearMessageToResend() {
        _messageToResend.value = null
    }

    private fun insertSmsMessage(
        phoneNumber: String,
        text: String,
        timestamp: Long,
        threadId: Long,
        subscriptionId: Int?
    ): android.net.Uri {
        val values = ContentValues().apply {
            put(Telephony.Sms.ADDRESS, phoneNumber)
            put(Telephony.Sms.DATE, timestamp)
            put(Telephony.Sms.READ, 1)
            put(Telephony.Sms.SEEN, 1)
            put(Telephony.Sms.BODY, text)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_OUTBOX)
            put(Telephony.Sms.THREAD_ID, threadId)
            
            subscriptionId?.let { subId ->
                put(Telephony.Sms.SUBSCRIPTION_ID, subId)
            }
        }

        val response = context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
        return response ?: throw Exception("Failed to insert SMS message")
    }


    // Hàm update status items
    private fun updateMessageStatusItems(messages: List<Message>) {
        val statusItems = mutableListOf<MessageStatusItem>()
        
        messages.forEach { message ->
            // Thêm date separator nếu cần
            if (shouldAddDateSeparator(message, messages)) {
                statusItems.add(MessageStatusItem.DateTimeItem(message.timestamp))
            }
            
            // Thêm message item
            statusItems.add(MessageStatusItem.MessageItem(message))
            
            // Thêm status items dựa trên trạng thái
            when {
                message.isFailed -> {
                    statusItems.add(MessageStatusItem.ErrorItem(message.id, "Gửi thất bại"))
                }
                message.type == Telephony.Sms.MESSAGE_TYPE_OUTBOX -> {
                    statusItems.add(MessageStatusItem.SendingItem(message.id))
                }
                message.type == Telephony.Sms.MESSAGE_TYPE_SENT -> {
                    statusItems.add(MessageStatusItem.SentItem(message.id, true))
                }
            }
        }
        
        _messageStatusItems.value = statusItems
    }
    
    private fun shouldAddDateSeparator(message: Message, messages: List<Message>): Boolean {
        val messageIndex = messages.indexOf(message)
        if (messageIndex == 0) return true
        
        val prevMessage = messages[messageIndex - 1]
        val timeDiff = message.timestamp - prevMessage.timestamp
        return timeDiff > 300000 // 5 phút
    }
    
    // Hàm scroll to bottom
    private fun scrollToBottom() {
        // Sẽ được implement trong MessageScreen
    }
    
    override fun onCleared() {
        super.onCleared()
        EventBus.getDefault().unregister(this)
    }

    fun getThreadId(): Long? {
        return savedStateHandle.get<String>("threadId")?.toLongOrNull()
    }
}