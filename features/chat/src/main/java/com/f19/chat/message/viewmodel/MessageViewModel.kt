package com.f19.chat.message.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.SmsManager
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
import javax.inject.Inject
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.contacts.Contact
import com.f19.common.BlockedNumbersManager
import com.f19.common.utils.SmsUtils
import org.greenrobot.eventbus.Subscribe

data class Message(
    val id: String, // Unique identifier for each message
    val text: String,
    val timestamp: Long,
    val isSent: Boolean,
    var isRead: Boolean = false,
    val simSlot: Int = 1, // SIM slot của tin nhắn (1 hoặc 2)
    val isFailed: Boolean = false, // Trạng thái thất bại
    val type: Int = 0 // Loại tin nhắn: OUTBOX=4, SENT=2, FAILED=5, INBOX=1
)

data class SimInfo(
    val subscriptionId: Int,
    val displayName: String
)

// BroadcastReceiver để xử lý SMS sent status (giống Messages app)
class SmsStatusSentReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        android.util.Log.d("MessageViewModel", "SMS SENT RECEIVER CALLED")
        
        if (context == null || intent == null) {
            android.util.Log.e("MessageViewModel", "SMS error: Context or Intent is null")
            return
        }
        
        val resultCode = resultCode
        val messageUri = intent.data
        
        android.util.Log.d("MessageViewModel", "SMS sent resultCode: $resultCode")
        android.util.Log.d("MessageViewModel", "SMS sent messageUri: $messageUri")
        android.util.Log.d("MessageViewModel", "SMS sent action: ${intent.action}")
        
        if (messageUri != null) {
            val messageId = messageUri.lastPathSegment
            android.util.Log.d("MessageViewModel", "SMS sent messageId: $messageId")
            
            if (messageId != null) {
                // Xử lý trực tiếp như Messages app
                val type = if (resultCode == android.app.Activity.RESULT_OK) {
                    android.provider.Telephony.Sms.MESSAGE_TYPE_SENT
                } else {
                    android.provider.Telephony.Sms.MESSAGE_TYPE_FAILED
                }
                
                android.util.Log.d("MessageViewModel", "SMS updating database: messageId=$messageId, type=$type")
                
                // Cập nhật database
                try {
                    val values = android.content.ContentValues().apply {
                        put(android.provider.Telephony.Sms.TYPE, type)
                    }
                    val updateResult = context.contentResolver.update(messageUri, values, null, null)
                    android.util.Log.d("MessageViewModel", "SMS database update result: $updateResult")
                    
                    // Gửi event để refresh messages (giống Messages app)
                    EventBus.getDefault().post(RefreshMessagesEvent)
                } catch (e: Exception) {
                    android.util.Log.e("MessageViewModel", "SMS error updating database: ${e.message}")
                }
            } else {
                android.util.Log.e("MessageViewModel", "SMS error: MessageId is null from Uri: $messageUri")
            }
        } else {
            android.util.Log.e("MessageViewModel", "SMS error: MessageUri is null")
        }
    }
}

// BroadcastReceiver để xử lý SMS delivered status (giống Messages app)
class SmsStatusDeliveredReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        android.util.Log.d("MessageViewModel", "SMS DELIVERED RECEIVER CALLED")
        
        if (context == null || intent == null) {
            android.util.Log.e("MessageViewModel", "SMS error: Context or Intent is null")
            return
        }
        
        val resultCode = resultCode
        val messageUri = intent.data
        
        android.util.Log.d("MessageViewModel", "SMS delivered resultCode: $resultCode")
        android.util.Log.d("MessageViewModel", "SMS delivered messageUri: $messageUri")
        android.util.Log.d("MessageViewModel", "SMS delivered action: ${intent.action}")
        
        if (messageUri != null) {
            val messageId = messageUri.lastPathSegment
            android.util.Log.d("MessageViewModel", "SMS delivered messageId: $messageId")
            
            if (messageId != null) {
                // Xử lý trực tiếp như Messages app
                val type = if (resultCode == android.app.Activity.RESULT_OK) {
                    android.provider.Telephony.Sms.MESSAGE_TYPE_SENT
                } else {
                    android.provider.Telephony.Sms.MESSAGE_TYPE_FAILED
                }
                
                android.util.Log.d("MessageViewModel", "SMS updating database: messageId=$messageId, type=$type")
                
                // Cập nhật database
                try {
                    val values = android.content.ContentValues().apply {
                        put(android.provider.Telephony.Sms.TYPE, type)
                    }
                    val updateResult = context.contentResolver.update(messageUri, values, null, null)
                    android.util.Log.d("MessageViewModel", "SMS database update result: $updateResult")
                    
                    // Gửi event để refresh messages (giống Messages app)
                    EventBus.getDefault().post(RefreshMessagesEvent)
                } catch (e: Exception) {
                    android.util.Log.e("MessageViewModel", "SMS error updating database: ${e.message}")
                }
            } else {
                android.util.Log.e("MessageViewModel", "SMS error: MessageId is null from Uri: $messageUri")
            }
        } else {
            android.util.Log.e("MessageViewModel", "SMS error: MessageUri is null")
        }
    }
}

// Event để refresh messages (giống Messages app)
object RefreshMessagesEvent

// Constants cho SMS delivery (giống Messages app)
object SendStatusReceiver {
    const val SMS_SENT_ACTION = "org.fossify.messages.SMS_SENT"
    const val SMS_DELIVERED_ACTION = "org.fossify.messages.SMS_DELIVERED"
    const val EXTRA_SUB_ID = "subId"
}

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val context: Context,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _hasSmsPermission = MutableStateFlow(hasPermission())
    val hasSmsPermission: StateFlow<Boolean> = _hasSmsPermission

    private val _hasSendSmsPermission = MutableStateFlow(hasSendPermission())
    val hasSendSmsPermission: StateFlow<Boolean> = _hasSendSmsPermission

    private val _hasPhoneStatePermission = MutableStateFlow(hasPhoneStatePermission())
    val hasPhoneStatePermission: StateFlow<Boolean> = _hasPhoneStatePermission

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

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

    init {
        loadContacts()
        EventBus.getDefault().register(this)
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
            val contactName = findContactNameByPhoneNumber(phoneNumber)
            _contactDisplayName.value = contactName ?: phoneNumber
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

    fun loadMessages(threadId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            if (hasPermission()) {
                try {
                    // Lấy số điện thoại trước (có thể null cho threadId mới)
                    val phoneNumber = getPhoneNumberFromThreadId(threadId)
                    _phoneNumber.value = phoneNumber ?: "Đang tải..."
                    
                    // Cập nhật display name (tên contact hoặc số điện thoại)
                    updateDisplayName(phoneNumber)

                    val cursor = context.contentResolver.query(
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
                    cursor?.use {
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
                            val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT || isFailed // Tin nhắn thất bại vẫn là tin nhắn gửi đi
                            val subscriptionId = if (subscriptionIdIndex >= 0) it.getInt(subscriptionIdIndex) else -1

                            // Convert subscriptionId to simSlot (1 or 2)
                            val simSlot = if (_simInfoList.value.isNotEmpty()) {
                                _simInfoList.value.indexOfFirst { sim -> sim.subscriptionId == subscriptionId }.let { index ->
                                    if (index >= 0) index + 1 else 1
                                }
                            } else {
                                // Fallback đơn giản khi simInfoList chưa được load
                                if (subscriptionId > 0) 1 else 1 // Tạm thời set = 1, sẽ đúng khi reload
                            }
                            
                            messages.add(Message(messageId, body, date, isSent, isRead, simSlot, isFailed, type))
                        }
                    }
                    _messages.value = messages
                } catch (e: Exception) {
                    _error.value = "Lỗi khi tải tin nhắn: ${e.message}"
                }
            }
            _isLoading.value = false
        }
    }

    fun loadSimInfo() {
        viewModelScope.launch {
            if (hasPhoneStatePermission()) {
                try {
                    val subscriptionManager = SubscriptionManager.from(context)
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
                } catch (e: Exception) {
                    _error.value = "Lỗi khi tải thông tin SIM: ${e.message}"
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
            
            // Kiểm tra xem có phải gửi lại tin nhắn không
            val resendMessageId = _messageToResend.value
            if (resendMessageId != null) {
                // Xóa tin nhắn thất bại cũ
                _messages.value = _messages.value.filter { it.id != resendMessageId }
                _messageToResend.value = null
            }
            
            try {
                android.util.Log.d("MessageViewModel", "SMS send start: ThreadId=$threadId, Text=$text, SIM=${_selectedSim.value}")
                
                // BƯỚC 1: Lấy số điện thoại từ threadId
                val phoneNumber = getPhoneNumberFromThreadId(threadId)
                android.util.Log.d("MessageViewModel", "SMS phone number: $phoneNumber")
                
                if (phoneNumber == null) {
                    android.util.Log.e("MessageViewModel", "SMS error: Phone number is null")
                    _error.value = "Không tìm thấy số điện thoại để gửi tin nhắn"
                    return@launch
                }
                
                // BƯỚC 2: Tạo SMS Manager cho SIM được chọn
                val smsManager = _selectedSim.value?.let {
                    SmsManager.getSmsManagerForSubscriptionId(it.subscriptionId)
                } ?: SmsManager.getDefault()

                // BƯỚC 3: Chia tin nhắn dài thành nhiều phần (nếu cần)
                val parts = smsManager.divideMessage(text)
                
                // BƯỚC 4: Tạo message trong database trước (giống Messages app)
                android.util.Log.d("MessageViewModel", "SMS insert database start")
                val messageUri = insertSmsMessage(
                    phoneNumber = phoneNumber,
                    text = text,
                    timestamp = System.currentTimeMillis(),
                    threadId = threadId,
                    subscriptionId = _selectedSim.value?.subscriptionId
                )
                android.util.Log.d("MessageViewModel", "SMS URI created: $messageUri")
                
                // Tạo tin nhắn pending trong UI (giống Messages app - trạng thái "đang gửi")
                val messageId = messageUri.lastPathSegment ?: "${System.currentTimeMillis()}_${text.hashCode()}_pending"
                android.util.Log.d("MessageViewModel", "SMS message ID: $messageId")
                _messages.value = _messages.value + Message(
                    messageId, text, System.currentTimeMillis(), true, true, // isSent = true (đang gửi nhưng vẫn ở bên phải)
                    _selectedSim.value?.let { sim ->
                        _simInfoList.value.indexOfFirst { it.subscriptionId == sim.subscriptionId }.let { index ->
                            if (index >= 0) index + 1 else 1
                        }
                    } ?: 1, false
                )

                if (parts.size > 1) {
                    // BƯỚC 4A: Gửi tin nhắn dài (multipart SMS) với PendingIntent
                    try {
                        val sentIntents = ArrayList<PendingIntent>()
                        val deliveredIntents = ArrayList<PendingIntent?>()
                        
                        android.util.Log.d("MessageViewModel", "SMS create multipart PendingIntents: ${parts.size} parts")
                        // Tạo PendingIntents cho từng phần
                        for (i in parts.indices) {
                            val sentIntent = Intent(SendStatusReceiver.SMS_SENT_ACTION, messageUri, context, SmsStatusSentReceiver::class.java).apply {
                                putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                            }
                            android.util.Log.d("MessageViewModel", "SMS part $i sent intent: $sentIntent")
                            
                            // Sử dụng flags giống Messages app
                            var flags = PendingIntent.FLAG_UPDATE_CURRENT
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                flags = flags or PendingIntent.FLAG_MUTABLE
                            }
                            
                            sentIntents.add(PendingIntent.getBroadcast(
                                context, i, sentIntent, flags
                            ))
                            
                            // Chỉ thêm delivery intent cho phần cuối
                            if (i == parts.size - 1) {
                                val deliveredIntent = Intent(SendStatusReceiver.SMS_DELIVERED_ACTION, messageUri, context, SmsStatusDeliveredReceiver::class.java).apply {
                                    putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                                }
                                android.util.Log.d("MessageViewModel", "SMS part $i delivered intent: $deliveredIntent")
                                
                                deliveredIntents.add(PendingIntent.getBroadcast(
                                    context, i, deliveredIntent, flags
                                ))
                            } else {
                                deliveredIntents.add(null)
                            }
                        }
                        
                        smsManager.sendMultipartTextMessage(
                            phoneNumber, null, parts, sentIntents, deliveredIntents
                        )
                        android.util.Log.d("MessageViewModel", "SMS sent: ${text.length} chars, ${parts.size} parts")
                        
                    } catch (e: Exception) {
                        // Cập nhật tin nhắn thành thất bại
                        _messages.value = _messages.value.map { 
                            if (it.id == messageId) it.copy(isFailed = true) else it 
                        }
                        android.util.Log.e("MessageViewModel", "SMS send failed: ${e.message}")
                        throw e
                    }
                } else {
                    // BƯỚC 4C: Gửi tin nhắn ngắn bình thường với PendingIntent
                    try {
                        android.util.Log.d("MessageViewModel", "SMS create PendingIntents")
                        val sentIntent = Intent(SendStatusReceiver.SMS_SENT_ACTION, messageUri, context, SmsStatusSentReceiver::class.java).apply {
                            putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                        }
                        val deliveredIntent = Intent(SendStatusReceiver.SMS_DELIVERED_ACTION, messageUri, context, SmsStatusDeliveredReceiver::class.java).apply {
                            putExtra(SendStatusReceiver.EXTRA_SUB_ID, _selectedSim.value?.subscriptionId ?: 0)
                        }
                        
                        android.util.Log.d("MessageViewModel", "SMS sent intent: $sentIntent")
                        android.util.Log.d("MessageViewModel", "SMS sent intent action: ${sentIntent.action}")
                        android.util.Log.d("MessageViewModel", "SMS delivered intent: $deliveredIntent")
                        android.util.Log.d("MessageViewModel", "SMS delivered intent action: ${deliveredIntent.action}")
                        
                        // Sử dụng flags giống Messages app
                        var flags = PendingIntent.FLAG_UPDATE_CURRENT
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                            flags = flags or PendingIntent.FLAG_MUTABLE
                        }
                        
                        val sentPendingIntent = PendingIntent.getBroadcast(
                            context, 0, sentIntent, flags
                        )
                        val deliveredPendingIntent = PendingIntent.getBroadcast(
                            context, 0, deliveredIntent, flags
                        )
                        
                        android.util.Log.d("MessageViewModel", "SMS sent PendingIntent: $sentPendingIntent")
                        android.util.Log.d("MessageViewModel", "SMS delivered PendingIntent: $deliveredPendingIntent")
                        
                        smsManager.sendTextMessage(phoneNumber, null, text, sentPendingIntent, deliveredPendingIntent)
                        android.util.Log.d("MessageViewModel", "SMS sent: ${text.length} chars")
                        
                    } catch (e: Exception) {
                        // Cập nhật tin nhắn thành thất bại
                        _messages.value = _messages.value.map { 
                            if (it.id == messageId) it.copy(isFailed = true) else it 
                        }
                        android.util.Log.e("MessageViewModel", "SMS send failed: ${e.message}")
                        throw e
                    }
                }
                
            } catch (e: Exception) {
                // BƯỚC 8: Xử lý lỗi - tin nhắn thất bại đã được xử lý trong BroadcastReceiver
                android.util.Log.e("MessageViewModel", "SMS send failed: ${e.message}")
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
        // Trước tiên check NewConversationHelper cho cuộc trò chuyện mới
        NewConversationHelper.getPhoneNumberForThread(threadId)?.let { phoneNumber ->
            android.util.Log.d("MessageViewModel", "Found phoneNumber from NewConversationHelper: $phoneNumber")
            threadPhoneMap[threadId] = phoneNumber
            return phoneNumber
        }
        
        // Sau đó check local cache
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
            // Cache phoneNumber nếu tìm thấy
            threadPhoneMap[threadId] = phoneNumber!!
        }
        
        return phoneNumber
    }

    // Method để set phoneNumber cho threadId mới (sẽ được gọi từ bên ngoài)
    fun setPhoneNumberForThread(threadId: Long, phoneNumber: String) {
        android.util.Log.d("MessageViewModel", "Setting phoneNumber $phoneNumber for threadId $threadId")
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

    fun copySelectedMessages(): String {
        val selectedIds = _selectedMessages.value
        val selectedMessagesText = _messages.value
            .filter { it.id in selectedIds }
            .sortedBy { it.timestamp }
            .joinToString("\n") { "${if (it.isSent) "Bạn" else "Người gửi"}: ${it.text}" }
        return selectedMessagesText
    }

    fun forwardSelectedMessages() {
        // TODO: Implement forward functionality
        _selectedMessages.value = emptySet()
        _selectionMode.value = false
    }

    // Function để gửi lại tin nhắn thất bại
    fun retryFailedMessage(messageId: String) {
        viewModelScope.launch {
            val failedMessage = _messages.value.find { it.id == messageId && it.isFailed }
            if (failedMessage == null) {
                android.util.Log.e("MessageViewModel", "Không tìm thấy tin nhắn thất bại với ID: $messageId")
                return@launch
            }

            // Lấy threadId từ savedStateHandle
            val threadId = savedStateHandle.get<String>("threadId")?.toLongOrNull() ?: 0L
            if (threadId == 0L) {
                android.util.Log.e("MessageViewModel", "Không tìm thấy threadId")
                return@launch
            }

            android.util.Log.d("MessageViewModel", "Đang gửi lại tin nhắn thất bại: ${failedMessage.text}")

            // Xóa tin nhắn thất bại cũ
            _messages.value = _messages.value.filter { it.id != messageId }

            // Gửi lại tin nhắn
            sendMessage(threadId, failedMessage.text)
        }
    }

    // Function để set tin nhắn cần gửi lại (theo cách của Messages app)
    fun setMessageToResend(messageId: String) {
        _messageToResend.value = messageId
    }

    // Function để clear tin nhắn cần gửi lại
    fun clearMessageToResend() {
        _messageToResend.value = null
    }

    // Function để tạo message trong database (giống Messages app)
    private fun insertSmsMessage(
        phoneNumber: String,
        text: String,
        timestamp: Long,
        threadId: Long,
        subscriptionId: Int?
    ): android.net.Uri {
        android.util.Log.d("MessageViewModel", "SMS insert database: phone=$phoneNumber, text=$text, threadId=$threadId, subId=$subscriptionId")
        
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

        android.util.Log.d("MessageViewModel", "SMS insert values: $values")
        val response = context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
        android.util.Log.d("MessageViewModel", "SMS insert response: $response")
        
        return response ?: throw Exception("Failed to insert SMS message")
    }

    // Function để cập nhật trạng thái SMS trong database
    private fun updateSmsMessageSendingStatus(messageUri: android.net.Uri?, type: Int) {
        android.util.Log.d("MessageViewModel", "SMS update status: uri=$messageUri, type=$type")
        
        try {
            if (messageUri != null) {
                val values = ContentValues().apply {
                    put(Telephony.Sms.TYPE, type)
                }
                android.util.Log.d("MessageViewModel", "SMS update values: $values")
                val updateResult = context.contentResolver.update(messageUri, values, null, null)
                android.util.Log.d("MessageViewModel", "SMS update result: $updateResult rows affected")
            } else {
                android.util.Log.w("MessageViewModel", "SMS warning: MessageUri is null, cannot update status")
            }
        } catch (e: Exception) {
            android.util.Log.e("MessageViewModel", "SMS error updating status: ${e.message}")
            e.printStackTrace()
        }
    }

    // Xử lý refresh messages event (giống Messages app)
    @Subscribe
    fun onRefreshMessagesEvent(event: RefreshMessagesEvent) {
        android.util.Log.d("MessageViewModel", "SMS refresh messages event received")
        
        // Reload messages từ database để cập nhật trạng thái
        val currentThreadId = savedStateHandle.get<String>("threadId")?.toLongOrNull()
        if (currentThreadId != null) {
            loadMessages(currentThreadId)
        }
    }

    // Function để lấy thông báo lỗi cụ thể (giống Messages app)
    private fun getErrorMessage(resultCode: Int): String {
        return when (resultCode) {
            SmsManager.RESULT_ERROR_NO_SERVICE -> "Dịch vụ không khả dụng"
            SmsManager.RESULT_ERROR_RADIO_OFF -> "Radio đã tắt"
            SmsManager.RESULT_NO_DEFAULT_SMS_APP -> "SIM card không khả dụng"
            SmsManager.RESULT_ERROR_NULL_PDU -> "Lỗi PDU null"
            SmsManager.RESULT_ERROR_GENERIC_FAILURE -> "Lỗi chung (có thể do không đủ tiền)"
            else -> "Lỗi không xác định: $resultCode"
        }
    }

    override fun onCleared() {
        super.onCleared()
        EventBus.getDefault().unregister(this)
    }
    
    // Function để kiểm tra số có bị chặn trong ObjectBox database không
    suspend fun isNumberBlockedInSystem(number: String): Boolean {
        return BlockedNumbersManager.isNumberBlocked(context, number)
    }
    
    // Function để lấy threadId từ savedStateHandle
    fun getThreadId(): Long? {
        return savedStateHandle.get<String>("threadId")?.toLongOrNull()
    }
    

    

}