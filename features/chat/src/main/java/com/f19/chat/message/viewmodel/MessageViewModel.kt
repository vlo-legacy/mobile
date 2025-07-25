package com.f19.chat.message.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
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

data class Message(
    val id: String, // Unique identifier for each message
    val text: String,
    val timestamp: Long,
    val isSent: Boolean,
    var isRead: Boolean = false,
    val simSlot: Int = 1 // SIM slot của tin nhắn (1 hoặc 2)
)

data class SimInfo(
    val subscriptionId: Int,
    val displayName: String
)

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

    init {
        loadContacts()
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
                        val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                        val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
                        val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)
                        val readIndex = it.getColumnIndex(Telephony.Sms.READ)
                        val subscriptionIdIndex = it.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)

                        while (it.moveToNext()) {
                            val body = it.getString(bodyIndex) ?: ""
                            val date = it.getLong(dateIndex)
                            val type = it.getInt(typeIndex)
                            val isRead = it.getInt(readIndex) == 1
                            val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT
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

                            // Create unique ID using timestamp and content hash
                            val messageId = "${date}_${body.hashCode()}_${isSent}"
                            messages.add(Message(messageId, body, date, isSent, isRead, simSlot))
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
            
            try {
                // BƯỚC 1: Lấy số điện thoại từ threadId
                val phoneNumber = getPhoneNumberFromThreadId(threadId)
                if (phoneNumber == null) {
                    _error.value = "Không tìm thấy số điện thoại để gửi tin nhắn"
                    return@launch
                }
                
                // BƯỚC 2: Tạo SMS Manager cho SIM được chọn
                val smsManager = _selectedSim.value?.let {
                    SmsManager.getSmsManagerForSubscriptionId(it.subscriptionId)
                } ?: SmsManager.getDefault()

                // BƯỚC 3: Chia tin nhắn dài thành nhiều phần (nếu cần)
                val parts = smsManager.divideMessage(text)
                var sendSuccess = false
                
                if (parts.size > 1) {
                    // BƯỚC 4A: Gửi tin nhắn dài (multipart SMS)
                    try {
                        val sentIntents = ArrayList<android.app.PendingIntent>()
                        val deliveredIntents = ArrayList<android.app.PendingIntent>()
                        
                        // Tạo PendingIntents cho từng phần
                        for (i in parts.indices) {
                            sentIntents.add(android.app.PendingIntent.getBroadcast(
                                context, i, android.content.Intent("SMS_SENT"), 
                                android.app.PendingIntent.FLAG_IMMUTABLE
                            ))
                            deliveredIntents.add(android.app.PendingIntent.getBroadcast(
                                context, i, android.content.Intent("SMS_DELIVERED"), 
                                android.app.PendingIntent.FLAG_IMMUTABLE
                            ))
                        }
                        
                        smsManager.sendMultipartTextMessage(
                            phoneNumber, null, parts, sentIntents, deliveredIntents
                        )
                        sendSuccess = true
                    } catch (e: Exception) {
                        // BƯỚC 4B: Fallback - gửi từng phần riêng lẻ nếu multipart fail
                        for (i in parts.indices) {
                            try {
                                smsManager.sendTextMessage(phoneNumber, null, parts[i], null, null)
                                sendSuccess = true
                            } catch (partException: Exception) {
                                // Tiếp tục gửi các phần khác nếu 1 phần fail
                            }
                        }
                    }
                } else {
                    // BƯỚC 4C: Gửi tin nhắn ngắn bình thường
                    smsManager.sendTextMessage(phoneNumber, null, text, null, null)
                    sendSuccess = true
                }

                if (!sendSuccess) {
                    throw Exception("Failed to send SMS")
                }

                // BƯỚC 5: Lưu tin nhắn vào database
                val values = ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, phoneNumber)
                    put(Telephony.Sms.BODY, text)
                    put(Telephony.Sms.DATE, System.currentTimeMillis())
                    put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                    put(Telephony.Sms.READ, 1)
                    _selectedSim.value?.subscriptionId?.let { subscriptionId ->
                        put(Telephony.Sms.SUBSCRIPTION_ID, subscriptionId)
                    }
                }
                context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)

                // BƯỚC 6: Cập nhật UI với tin nhắn mới
                val timestamp = System.currentTimeMillis()
                val messageId = "${timestamp}_${text.hashCode()}_true"
                val simSlot = _selectedSim.value?.let { sim ->
                    _simInfoList.value.indexOfFirst { it.subscriptionId == sim.subscriptionId }.let { index ->
                        if (index >= 0) index + 1 else 1
                    }
                } ?: 1
                
                _messages.value = _messages.value + Message(messageId, text, timestamp, true, true, simSlot)
                
                // BƯỚC 7: Cleanup và log thành công
                NewConversationHelper.clearThread(threadId)
                android.util.Log.d("MessageViewModel", "✅ SMS sent successfully: ${text.length} chars, ${parts.size} parts")
                
            } catch (e: Exception) {
                // BƯỚC 8: Xử lý lỗi
                android.util.Log.e("MessageViewModel", "❌ SMS send failed: ${e.message}")
                _error.value = "Lỗi khi gửi tin nhắn: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Map để lưu phoneNumber cho threadId mới
    private val threadPhoneMap = mutableMapOf<Long, String>()

    @SuppressLint("Range")
    private fun getPhoneNumberFromThreadId(threadId: Long): String? {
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
                    withContext(Dispatchers.IO) {
                        val values = ContentValues().apply {
                            put(Telephony.Sms.READ, 1)
                        }
                        val rowsUpdated = context.contentResolver.update(
                            Telephony.Sms.CONTENT_URI,
                            values,
                            "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0",
                            arrayOf(threadId.toString())
                        )
                        android.util.Log.d("MessageViewModel", "Đánh dấu ${rowsUpdated} tin nhắn SMS là đã đọc")

                        // Cập nhật trạng thái đọc MMS
                        val mmsValues = ContentValues().apply {
                            put(Telephony.Mms.READ, 1)
                        }
                        val mmsRowsUpdated = context.contentResolver.update(
                            Telephony.Mms.CONTENT_URI,
                            mmsValues,
                            "${Telephony.Mms.THREAD_ID} = ? AND ${Telephony.Mms.READ} = 0",
                            arrayOf(threadId.toString())
                        )
                        android.util.Log.d("MessageViewModel", "Đánh dấu ${mmsRowsUpdated} tin nhắn MMS là đã đọc")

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
}