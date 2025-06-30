import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.conversation.data_class.Seg
import com.f19.common.BlockedNumbersManager
import com.f19.common.Events
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject
import com.f19.local.repository.UserSettingLocalRepository
@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val context: Context,
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    // Trạng thái quyền SMS và MMS
    private val _hasSmsPermission = MutableStateFlow(hasPermission())
    val hasSmsPermission: StateFlow<Boolean> = _hasSmsPermission

    // Danh sách hội thoại (SMS và MMS)
    private val _allConversations = MutableStateFlow<List<Conversation>>(emptyList())
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations

    // Trạng thái tải và lỗi
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Tab hiện tại
    private val _selectedSeg = MutableStateFlow(Seg.INBOX)
    val selectedSeg: StateFlow<Seg> = _selectedSeg

    // Trạng thái khóa tin nhắn
    private val _isMessageLockEnabled = MutableStateFlow(false)
    val isMessageLockEnabled: StateFlow<Boolean> = _isMessageLockEnabled
    private val _passcode = MutableStateFlow<String?>(null)
    val passcode: StateFlow<String?> = _passcode
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    init {
        // Khôi phục trạng thái khóa
        viewModelScope.launch {
            val settings = userSettingRepository.getUserSetting().firstOrNull()
            _isMessageLockEnabled.value = settings?.isMessageLockEnabled ?: false
            _passcode.value = settings?.passcode
            _isAuthenticated.value = false
            android.util.Log.d(
                "ConversationViewModel",
                "Initial state: isMessageLockEnabled=${_isMessageLockEnabled.value}, passcode=${_passcode.value}"
            )
        }
        // Đăng ký EventBus
        EventBus.getDefault().register(this)
        android.util.Log.d("ConversationViewModel", "EventBus registered")
    }

    override fun onCleared() {
        EventBus.getDefault().unregister(this)
        android.util.Log.d("ConversationViewModel", "EventBus unregistered")
        super.onCleared()
    }

    // Cập nhật trạng thái quyền
    fun updatePermissionStatus() {
        _hasSmsPermission.value = hasPermission()
    }

    // Xử lý sự kiện (bao gồm khóa tin nhắn)
    fun onEvent(event: ConversationEvent) {
        when (event) {
            is ConversationEvent.LoadConversations -> loadConversations()
            is ConversationEvent.SegmentChanged -> onSegmentChange(event.seg)
            is ConversationEvent.RefreshConversations -> loadConversations()
            is ConversationEvent.UpdatePermissionStatus -> updatePermissionStatus()
            is ConversationEvent.EnableMessageLock -> enableMessageLock(event.passcode)
            is ConversationEvent.DisableMessageLock -> disableMessageLock()
            is ConversationEvent.VerifyPasscode -> verifyPasscode(event.passcode)
            else -> {} // Các sự kiện khác như SelectItem, DeleteSelectedConversations
        }
    }

    private fun enableMessageLock(passcode: String) {
        viewModelScope.launch {
            userSettingRepository.updateMessageLockSettings(isMessageLockEnabled = true, passcode = passcode)
            _isMessageLockEnabled.value = true
            _passcode.value = passcode
            _isAuthenticated.value = false
            android.util.Log.d("ConversationViewModel", "Message lock enabled with passcode: $passcode")
        }
    }

    private fun disableMessageLock() {
        viewModelScope.launch {
            userSettingRepository.updateMessageLockSettings(isMessageLockEnabled = false, passcode = null)
            _isMessageLockEnabled.value = false
            _passcode.value = null
            _isAuthenticated.value = false
            android.util.Log.d("ConversationViewModel", "Message lock disabled")
        }
    }

    private fun verifyPasscode(passcode: String) {
        _isAuthenticated.value = passcode == _passcode.value
        android.util.Log.d("ConversationViewModel", "Passcode verification: ${_isAuthenticated.value}")
    }

    // Kiểm tra quyền
    private fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.RECEIVE_MMS
                ) == PackageManager.PERMISSION_GRANTED
    }

    // Tải danh sách hội thoại
    fun loadConversations() {
        viewModelScope.launch {
            android.util.Log.d("ConversationViewModel", "Loading conversations")
            _isLoading.value = true
            _error.value = null
            if (hasPermission()) {
                try {
                    val conversationMap = mutableMapOf<Long, Conversation>()

                    // Truy vấn SMS
                    val smsCursor = context.contentResolver.query(
                        Telephony.Sms.CONTENT_URI,
                        arrayOf(
                            Telephony.Sms._ID,
                            Telephony.Sms.THREAD_ID,
                            Telephony.Sms.ADDRESS,
                            Telephony.Sms.BODY,
                            Telephony.Sms.DATE,
                            Telephony.Sms.READ
                        ),
                        null,
                        null,
                        "${Telephony.Sms.DATE} DESC"
                    )
                    smsCursor?.use {
                        val messageIdIndex = it.getColumnIndex(Telephony.Sms._ID)
                        val threadIdIndex = it.getColumnIndex(Telephony.Sms.THREAD_ID)
                        val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
                        val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                        val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
                        val readIndex = it.getColumnIndex(Telephony.Sms.READ)

                        while (it.moveToNext()) {
                            val messageId = it.getLong(messageIdIndex)
                            val threadId = it.getLong(threadIdIndex)
                            val address = it.getString(addressIndex) ?: "Unknown"
                            val body = it.getString(bodyIndex) ?: ""
                            val date = it.getLong(dateIndex)
                            val isRead = it.getInt(readIndex) == 1
                            val isBlocked = BlockedNumbersManager.isNumberBlocked(context, address)

                            android.util.Log.d(
                                "ConversationViewModel",
                                "SMS: messageId=$messageId, threadId=$threadId, address=$address, body=$body, date=$date, isRead=$isRead, isBlocked=$isBlocked"
                            )

                            val conversation = conversationMap[threadId] ?: Conversation(
                                threadId = threadId,
                                phoneNumber = address,
                                contactName = null,
                                lastMessage = body,
                                timestamp = date,
                                unreadCount = if (!isRead) 1 else 0,
                                isBlocked = isBlocked,
                                messageId = messageId,
                                isMms = false
                            )
                            if (date > conversation.timestamp) {
                                conversation.lastMessage = body
                                conversation.timestamp = date
                            }
                            if (!isRead) conversation.unreadCount++
                            conversationMap[threadId] = conversation
                        }
                    }

                    // Truy vấn MMS
                    val mmsCursor = context.contentResolver.query(
                        Telephony.Mms.CONTENT_URI,
                        arrayOf(
                            Telephony.Mms._ID,
                            Telephony.Mms.THREAD_ID,
                            Telephony.Mms.DATE,
                            Telephony.Mms.READ
                        ),
                        null,
                        null,
                        "${Telephony.Mms.DATE} DESC"
                    )
                    mmsCursor?.use {
                        val messageIdIndex = it.getColumnIndex(Telephony.Mms._ID)
                        val threadIdIndex = it.getColumnIndex(Telephony.Mms.THREAD_ID)
                        val dateIndex = it.getColumnIndex(Telephony.Mms.DATE)
                        val readIndex = it.getColumnIndex(Telephony.Mms.READ)

                        while (it.moveToNext()) {
                            val messageId = it.getLong(messageIdIndex)
                            val threadId = it.getLong(threadIdIndex)
                            val date = it.getLong(dateIndex) * 1000
                            val isRead = it.getInt(readIndex) == 1
                            val address = getMmsAddress(context, messageId) ?: "Unknown"
                            val isBlocked = BlockedNumbersManager.isNumberBlocked(context, address)

                            android.util.Log.d(
                                "ConversationViewModel",
                                "MMS: messageId=$messageId, threadId=$threadId, address=$address, date=$date, isRead=$isRead, isBlocked=$isBlocked"
                            )

                            val body = getMmsBody(context, messageId) ?: "MMS Content"
                            val conversation = conversationMap[threadId] ?: Conversation(
                                threadId = threadId,
                                phoneNumber = address,
                                contactName = null,
                                lastMessage = body,
                                timestamp = date,
                                unreadCount = if (!isRead) 1 else 0,
                                isBlocked = isBlocked,
                                messageId = messageId,
                                isMms = true
                            )
                            if (date > conversation.timestamp) {
                                conversation.lastMessage = body
                                conversation.timestamp = date
                            }
                            if (!isRead) conversation.unreadCount++
                            conversationMap[threadId] = conversation
                        }
                    }

                    val conversations = conversationMap.values.toList().sortedByDescending { it.timestamp }
                    android.util.Log.d(
                        "ConversationViewModel",
                        "Loaded ${conversations.size} conversations: ${conversations.map { it.threadId to it.lastMessage }}"
                    )
                    _allConversations.value = conversations
                    filterConversations(_selectedSeg.value)
                } catch (e: Exception) {
                    _error.value = "Không thể tải hội thoại: ${e.message}"
                    e.printStackTrace()
                    android.util.Log.e("ConversationViewModel", "Error loading conversations: ${e.message}")
                }
            } else {
                android.util.Log.d("ConversationViewModel", "No SMS permissions, skipping load")
            }
            _isLoading.value = false
        }
    }

    // Thay đổi tab lọc
    fun onSegmentChange(seg: Seg) {
        _selectedSeg.value = seg
        filterConversations(seg)
    }

    // Lọc hội thoại theo tab
    private fun filterConversations(seg: Seg) {
        val allConversations = _allConversations.value
        _conversations.value = when (seg) {
            Seg.INBOX -> allConversations.filter { !it.isBlocked || it.lastMessage.contains("OTP", ignoreCase = true) } // Hiển thị OTP trong INBOX
            Seg.UNREAD -> allConversations.filter { it.unreadCount > 0 && !it.isBlocked }
            Seg.OTP -> allConversations.filter { it.lastMessage.contains("OTP", ignoreCase = true) && !it.isBlocked }
            Seg.BLOCKED -> allConversations.filter { it.isBlocked }
        }
        android.util.Log.d(
            "ConversationViewModel",
            "Filtered ${_conversations.value.size} conversations for seg=$seg: ${_conversations.value.map { it.threadId to it.lastMessage }}"
        )
    }

    // Lấy địa chỉ người gửi MMS
    @SuppressLint("Range")
    private fun getMmsAddress(context: Context, messageId: Long): String? {
        val cursor = context.contentResolver.query(
            Uri.parse("content://mms/$messageId/addr"),
            arrayOf(Telephony.Mms.Addr.ADDRESS),
            "${Telephony.Mms.Addr.TYPE} = 137",
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndex(Telephony.Mms.Addr.ADDRESS))
            }
        }
        return null
    }

    // Lấy nội dung văn bản MMS
    @SuppressLint("Range")
    private fun getMmsBody(context: Context, messageId: Long): String? {
        val cursor = context.contentResolver.query(
            Uri.parse("content://mms/$messageId/part"),
            arrayOf(Telephony.Mms.Part.TEXT),
            "ct = 'text/plain'",
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndex(Telephony.Mms.Part.TEXT))
            }
        }
        return null
    }

    // Xử lý sự kiện EventBus
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onRefreshConversations(event: Events.RefreshConversations) {
        android.util.Log.d("ConversationViewModel", "Received RefreshConversations event")
        loadConversations()
    }
}

data class Conversation(
    val threadId: Long,
    val phoneNumber: String,
    val contactName: String? = null,
    var lastMessage: String = "",
    var timestamp: Long,
    var unreadCount: Int = 0,
    var isBlocked: Boolean = false,
    val messageId: Long = 0L,
    val isMms: Boolean = false
)

// Định nghĩa lại ConversationEvent để hỗ trợ khóa tin nhắn
sealed class ConversationEvent {
    object LoadConversations : ConversationEvent()
    data class SegmentChanged(val seg: Seg) : ConversationEvent()
    object RefreshConversations : ConversationEvent()
    object UpdatePermissionStatus : ConversationEvent()
    data class EnableMessageLock(val passcode: String) : ConversationEvent()
    object DisableMessageLock : ConversationEvent()
    data class VerifyPasscode(val passcode: String) : ConversationEvent()
    // Thêm các sự kiện khác nếu cần (SelectItem, DeleteSelectedConversations, v.v.)
}