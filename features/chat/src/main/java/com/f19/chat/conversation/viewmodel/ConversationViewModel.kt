package com.f19.chat.conversation.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.net.Uri.withAppendedPath
import android.provider.ContactsContract.PhoneLookup
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.conversation.data_class.ConversationData
import com.f19.chat.conversation.data_class.Seg
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.session.ConversationSession
import com.f19.chat.conversation.state.ConversationState
import com.f19.common.BlockedNumbersManager
import com.f19.common.SpamMemoryManager
import com.f19.common.Events
import com.f19.common.constants.Destination
import com.f19.common.utils.SmsUtils
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.chat.conversation.manager.PinnedConversationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val context: Context,
    private val userSettingRepository: UserSettingLocalRepository,
    private val pinnedConversationManager: PinnedConversationManager
) : ViewModel() {

    private val _state = MutableStateFlow(ConversationState())
    val state = _state.asStateFlow()

    // Cache system giống project Messages với real-time updates
    private var cachedConversations = mutableListOf<ConversationData>()
    private var lastLoadTime = 0L
    private val CACHE_DURATION = 30000L // 30 giây
    
    // Smart cache để track changes
    private var lastConversationCount = 0
    private var lastUnreadCount = 0
    
    // Function để lấy tên danh bạ từ số điện thoại
    // Cache để tránh query lại cùng một số điện thoại
    private val contactNameCache = mutableMapOf<String, String?>()
    
    private fun getContactNameFromPhoneNumber(phoneNumber: String): String? {
        // Kiểm tra cache trước
        if (contactNameCache.containsKey(phoneNumber)) {
            return contactNameCache[phoneNumber]
        }
        
        return try {
            val uri = withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
            val projection = arrayOf(PhoneLookup.DISPLAY_NAME)
            
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(PhoneLookup.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        val name = cursor.getString(nameIndex)
                        // Chỉ trả về tên nếu khác với số điện thoại
                        if (name != null && name != phoneNumber) {
                            contactNameCache[phoneNumber] = name
                            return name
                        }
                    }
                }
            }
            contactNameCache[phoneNumber] = null
            null
        } catch (e: Exception) {
            android.util.Log.e("ConversationViewModel", "Error getting contact name: ${e.message}")
            contactNameCache[phoneNumber] = null
            null
        }
    }
    
    // Function để kiểm tra số có bị chặn không (kết hợp ObjectBox và SpamMemoryManager)
    private suspend fun isNumberBlocked(number: String): Boolean {
        val isBlockedInObjectBox = BlockedNumbersManager.isNumberBlocked(context, number)
        val isBlockedInSpam = SpamMemoryManager.isSpamNumber(context, number)
        return isBlockedInObjectBox || isBlockedInSpam
    }
    
    // Smart load conversations với real-time updates
    private fun loadConversations() {
        viewModelScope.launch {
            android.util.Log.d("ConversationViewModel", "Loading conversations")
            
            if (hasPermission()) {
                withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val currentTime = System.currentTimeMillis()
                        
                        // 1. Smart cache check - chỉ reload nếu thực sự cần
                        if (currentTime - lastLoadTime < CACHE_DURATION && cachedConversations.isNotEmpty()) {
                            // Kiểm tra xem có tin nhắn mới không
                            val hasNewMessages = checkForNewMessages()
                            if (!hasNewMessages) {
                                android.util.Log.d("ConversationViewModel", "Using cached conversations: ${cachedConversations.size}")
                                _state.update { it.copy(allConversations = cachedConversations) }
                                _state.update { it.copy(conversations = filterConversations(it.selectedSeg)) }
                                return@withContext
                            } else {
                                android.util.Log.d("ConversationViewModel", "New messages detected, updating cache")
                            }
                        }
                        
                        // 2. Query SMS và MMS như logic cũ (đáng tin cậy hơn)
                        val conversationMap = mutableMapOf<Long, ConversationData>()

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
                                val isBlocked = isNumberBlocked(address)
                                val contactName = getContactNameFromPhoneNumber(address)

                                var conversation = conversationMap[threadId]
                                if (conversation == null) {
                                    conversation = ConversationData(
                                        threadId = threadId,
                                        phoneNumber = address,
                                        contactName = contactName,
                                        lastMessage = body,
                                        timestamp = date,
                                        unreadCount = if (!isRead) 1 else 0,
                                        isBlocked = isBlocked,
                                        messageId = messageId,
                                        isMms = false
                                    )
                                    conversationMap[threadId] = conversation
                                } else {
                                    if (date > conversation.timestamp) {
                                        conversation.lastMessage = body
                                        conversation.timestamp = date
                                        conversation.unreadCount = if (!isRead) 1 else 0
                                    }
                                    if (!isRead) conversation.unreadCount++
                                }
                            }
                        }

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
                                val isBlocked = isNumberBlocked(address)
                                val contactName = getContactNameFromPhoneNumber(address)

                                var conversation = conversationMap[threadId]
                                if (conversation == null) {
                                    val body = getMmsBody(context, messageId) ?: "MMS Content"
                                    conversation = ConversationData(
                                        threadId = threadId,
                                        phoneNumber = address,
                                        contactName = contactName,
                                        lastMessage = body,
                                        timestamp = date,
                                        unreadCount = if (!isRead) 1 else 0,
                                        isBlocked = isBlocked,
                                        messageId = messageId,
                                        isMms = true
                                    )
                                    conversationMap[threadId] = conversation
                                } else {
                                    if (date > conversation.timestamp) {
                                        val body = getMmsBody(context, messageId) ?: "MMS Content"
                                        conversation.lastMessage = body
                                        conversation.timestamp = date
                                        conversation.unreadCount = if (!isRead) 1 else 0
                                    }
                                    if (!isRead) conversation.unreadCount++
                                }
                            }
                        }

                        val conversations = conversationMap.values.map { it.copy() }
                            .sortedByDescending { it.timestamp }
                        
                        // 3. Cập nhật trạng thái isPinned cho tất cả cuộc trò chuyện
                        val pinnedThreadIds = pinnedConversationManager.getPinnedThreadIds()
                        conversations.forEach { conversation ->
                            conversation.isPinned = pinnedThreadIds.contains(conversation.threadId)
                        }
                        
                        // 4. Sắp xếp cuộc trò chuyện: ghim lên đầu, sau đó theo thời gian
                        val sortedConversations = sortConversations(conversations)
                        
                        // 5. Smart cache update - chỉ update nếu có thay đổi
                        val hasChanges = hasConversationChanges(sortedConversations)
                        if (hasChanges) {
                            cachedConversations = sortedConversations.toMutableList()
                            lastLoadTime = currentTime
                            lastConversationCount = sortedConversations.size
                            lastUnreadCount = sortedConversations.sumOf { it.unreadCount }
                            
                            android.util.Log.d(
                                "ConversationViewModel",
                                "Updated cache with ${sortedConversations.size} conversations"
                            )
                        } else {
                            android.util.Log.d(
                                "ConversationViewModel",
                                "No changes detected, keeping existing cache"
                            )
                        }
                        
                        _state.update { it.copy(allConversations = sortedConversations) }
                        _state.update { it.copy(conversations = filterConversations(it.selectedSeg)) }
                        
                    } catch (e: Exception) {
                        _state.value = _state.value.copy(error = "Không thể tải hội thoại: ${e.message}")
                        e.printStackTrace()
                    }
                }
            }
            _state.value = _state.value.copy(isLoading = false)
        }
    }
    
    // Smart check cho tin nhắn mới
    private fun checkForNewMessages(): Boolean {
        return try {
            val cursor = context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms.DATE),
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )
            
            cursor?.use {
                if (it.moveToFirst()) {
                    val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
                    val latestDate = it.getLong(dateIndex)
                    val currentTime = System.currentTimeMillis()
                    
                    // Nếu tin nhắn mới nhất trong 5 phút qua
                    return (currentTime - latestDate) < 5 * 60 * 1000
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }
    
    // Smart check cho thay đổi conversations
    private fun hasConversationChanges(newConversations: List<ConversationData>): Boolean {
        if (cachedConversations.size != newConversations.size) return true
        
        val newUnreadCount = newConversations.sumOf { it.unreadCount }
        if (lastUnreadCount != newUnreadCount) return true
        
        // Check từng conversation
        for (i in newConversations.indices) {
            if (i >= cachedConversations.size) return true
            
            val newConv = newConversations[i]
            val cachedConv = cachedConversations[i]
            
            if (newConv.threadId != cachedConv.threadId ||
                newConv.lastMessage != cachedConv.lastMessage ||
                newConv.timestamp != cachedConv.timestamp ||
                newConv.unreadCount != cachedConv.unreadCount) {
                return true
            }
        }
        
        return false
    }
    
    // Helper functions cho MMS (giữ nguyên logic cũ)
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

    init {
        EventBus.getDefault().register(this)
        // Khởi tạo SpamMemoryManager
        SpamMemoryManager.initialize(context)
        viewModelScope.launch {
            val settings = userSettingRepository.getUserSetting().firstOrNull()
            // Giữ trạng thái isAuthenticated từ SessionManager2
            val currentAuthenticated = ConversationSession.isAuthenticatedInSession
//            _state.value = _state.value.copy(
//                isMessageLockEnabled = settings?.isMessageLockEnabled ?: false,
//                passcode = settings?.passcode,
//                isAuthenticated = currentAuthenticated,
//                isFingerprintEnabled = settings?.isFingerprintLockEnabled ?: false
//            )
            // Tải hội thoại nếu đã xác thực
            if (currentAuthenticated) {
                loadConversations()
            }
        }
    }


    override fun onCleared() {
        super.onCleared()
        EventBus.getDefault().unregister(this)
    }
    
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEventBus(event: Any) {
        when (event) {
            is Events.RefreshConversations -> {
                android.util.Log.d("ConversationViewModel", "Received RefreshConversations event")
                // Force refresh để cập nhật trạng thái chặn/bỏ chặn
                viewModelScope.launch {
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        // Clear cache để force reload (giống project Messages)
                        cachedConversations.clear()
                        lastLoadTime = 0L
                        
                        android.util.Log.d("ConversationViewModel", "Force refreshing conversations after block/unblock")
                        loadConversations()
                    }
                }
            }
        }
    }
    fun onEvent(event: ConversationEvent) {
        when (event) {
            is ConversationEvent.LoadConversations -> loadConversations()
            is ConversationEvent.SegmentChanged -> onSegmentChange(event.seg)
            is ConversationEvent.RefreshConversations -> loadConversations()
            is ConversationEvent.UpdatePermissionStatus -> updatePermissionStatus()
            is ConversationEvent.ToggleSelectionMode -> toggleSelectionMode()
            is ConversationEvent.SelectItem -> toggleItemSelection(event.threadId)
            is ConversationEvent.SelectAllItems -> selectAllItems()
            is ConversationEvent.DeselectAllItems -> deselectAllItems()
            is ConversationEvent.EnableMessageLock -> enableMessageLock(event.passcode)
            is ConversationEvent.DisableMessageLock -> disableMessageLock()
            is ConversationEvent.VerifyPasscode -> verifyPasscode(event.passcode)
            is ConversationEvent.DeleteSelectedConversations -> deleteSelectedConversations()
            is ConversationEvent.MarkSelectedConversationsAsRead -> markSelectedConversationsAsRead()
            is ConversationEvent.SettingMore -> settingMore()
            is ConversationEvent.ResetNavigation -> resetNavigation()
            is ConversationEvent.MessageArchive -> {
                event.navController.navigate(Destination.MessageArchive.path)
            }
            is ConversationEvent.MessageSearch -> {
                event.navController.navigate(Destination.SearchMessage.path)
            }
            is ConversationEvent.MessageStar -> {
                event.navController.navigate(Destination.MessageStar.path)
            }
            is ConversationEvent.MessageDelete -> {
                event.navController.navigate(Destination.MessageDelete.path)
            }
            is ConversationEvent.MessageLock -> {
//                viewModelScope.launch {
//                    try {
//                        val settings = userSettingRepository.getUserSetting().firstOrNull()
//                        val hasPassword = !settings?.passcode.isNullOrEmpty()
//                        val isMessageLockEnabled = settings?.isMessageLockEnabled ?: false
//
//                        if (hasPassword && isMessageLockEnabled) {
//                            // Nếu đã có mật khẩu VÀ đã bật khóa, chuyển đến màn hình cài đặt
//                            event.navController.navigate(Destination.SettingPasswordMessage.path)
//                        } else {
//                            // Nếu chưa có mật khẩu HOẶC đã tắt khóa, chuyển đến màn hình tạo mật khẩu
//                            event.navController.navigate(Destination.CreatePasswordMessage.path)
//                        }
//                    } catch (e: Exception) {
//                        // Nếu có lỗi, mặc định chuyển đến màn hình tạo mật khẩu
//                        event.navController.navigate(Destination.CreatePasswordMessage.path)
//                    }
//                }
            }
            is ConversationEvent.CreateMessage -> {
                event.navController.navigate(Destination.CreateMessage.path)
            }
            is ConversationEvent.EnterPassword -> {
                _state.update { it.copy(hasNavigatedToLockScreen = true) } // Đánh dấu đã điều hướng
                event.navController.navigate(Destination.EnterPasswordMessage.path)
            }
            is ConversationEvent.CreatePasswordMessage -> {
                if (_state.value.passcode.isNullOrEmpty()) {
                    _state.update { it.copy(hasNavigatedToLockScreen = true) }
                    event.navController.navigate(Destination.CreatePasswordMessage.path)
                } else {
                    event.navController.navigate(Destination.SettingPasswordMessage.path)
                }
            }
            is ConversationEvent.NavigateToListMessageSpam -> {
                event.navController.navigate(Destination.ListMessageSpam.path)
            }
            is ConversationEvent.PinSelectedConversations -> {
                pinSelectedConversations()
            }
            is ConversationEvent.UnpinSelectedConversations -> {
                unpinSelectedConversations()
            }
            is ConversationEvent.CheckPasswordStatus -> {
//                viewModelScope.launch {
//                    try {
//                        val settings = userSettingRepository.getUserSetting().firstOrNull()
//                        val hasPassword = !settings?.passcode.isNullOrEmpty()
//
//                        if (hasPassword) {
//                            // Nếu đã có mật khẩu, chuyển đến màn hình nhập mật khẩu
//                            event.navController.navigate(Destination.EnterPasswordMessage.path)
//                        } else {
//                            // Nếu chưa có mật khẩu, chuyển đến màn hình tạo mật khẩu
//                            event.navController.navigate(Destination.CreatePasswordMessage.path)
//                        }
//                        _state.update { it.copy(hasNavigatedToLockScreen = true) }
//                    } catch (e: Exception) {
//                        // Nếu có lỗi, mặc định chuyển đến màn hình tạo mật khẩu
//                        event.navController.navigate(Destination.CreatePasswordMessage.path)
//                        _state.update { it.copy(hasNavigatedToLockScreen = true) }
//                    }
//                }
            }
            is ConversationEvent.RefreshPasswordStatus -> {
//                viewModelScope.launch {
//                    try {
//                        val settings = userSettingRepository.getUserSetting().firstOrNull()
//
//                        _state.update {
//                            it.copy(
//                                isMessageLockEnabled = settings?.isMessageLockEnabled ?: false,
//                                passcode = settings?.passcode
//                            )
//                        }
//                    } catch (e: Exception) {
//                        // Handle error silently
//                    }
//                }
            }
        }
    }
    private fun settingMore(){
        _state.update { it.copy(navigateToSettingMore = true) }
    }
    private fun resetNavigation(){
        _state.update { it.copy(navigateToSettingMore = false) }
    }
    private fun deleteSelectedConversations() {
        viewModelScope.launch {
            val selectedThreadIds = _state.value.selectedItems
            android.util.Log.d("ConversationViewModel", "Deleting conversations with threadIds: $selectedThreadIds")
            try {
                // Xóa tin nhắn SMS
                selectedThreadIds.forEach { threadId ->
                    context.contentResolver.delete(
                        Telephony.Sms.CONTENT_URI,
                        "${Telephony.Sms.THREAD_ID} = ?",
                        arrayOf(threadId.toString())
                    )
                }

                // Xóa tin nhắn MMS
                selectedThreadIds.forEach { threadId ->
                    context.contentResolver.delete(
                        Telephony.Mms.CONTENT_URI,
                        "${Telephony.Mms.THREAD_ID} = ?",
                        arrayOf(threadId.toString())
                    )
                }

                // Clear cache để force reload (giống project Messages)
                cachedConversations.clear()
                lastLoadTime = 0L
                
                // Tải lại danh sách hội thoại
                loadConversations()

                // Cập nhật trạng thái để thoát chế độ chọn
                _state.update { currentState ->
                    currentState.copy(
                        selectedItems = emptySet(),
                        selectionMode = false
                    )
                }
                android.util.Log.d("ConversationViewModel", "Conversations deleted successfully")
            } catch (e: Exception) {
                _state.update { it.copy(error = "Không thể xóa hội thoại: ${e.message}") }
                e.printStackTrace()
            }
        }
    }

    private fun markSelectedConversationsAsRead() {
        viewModelScope.launch {
            val selectedThreadIds = _state.value.selectedItems
            android.util.Log.d("ConversationViewModel", "Marking conversations as read with threadIds: $selectedThreadIds")
            try {
                val success = SmsUtils.markMultipleThreadsAsRead(context, selectedThreadIds.toList())
                if (success) {
                    // Clear cache để force reload (giống project Messages)
                    cachedConversations.clear()
                    lastLoadTime = 0L
                    
                    // Tải lại danh sách hội thoại
                    loadConversations()

                    // Đặt lại chế độ chọn
                    _state.value = _state.value.copy(
                        selectedItems = emptySet(),
                        selectionMode = false
                    )
                    android.util.Log.d("ConversationViewModel", "Conversations marked as read successfully")
                } else {
                    android.util.Log.d("ConversationViewModel", "Không thể đánh dấu tin nhắn đã đọc (có thể do không phải SMS mặc định)")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Không thể đánh dấu đã đọc: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private fun enableMessageLock(passcode: String) {
//        viewModelScope.launch {
//            userSettingRepository.updateMessageLockSettings(isMessageLockEnabled = true, passcode = passcode)
//            _state.value = _state.value.copy(
//                isMessageLockEnabled = true,
//                passcode = passcode,
//                isAuthenticated = false // Không tự động xác thực
//            )
//            android.util.Log.d("ConversationViewModel", "Message lock enabled with passcode: $passcode")
//        }
    }

    private fun disableMessageLock() {
//        viewModelScope.launch {
//            userSettingRepository.updateMessageLockSettings(isMessageLockEnabled = false, passcode = null)
//            _state.value = _state.value.copy(
//                isMessageLockEnabled = false,
//                passcode = null,
//                isAuthenticated = false,
//                hasNavigatedToLockScreen = false
//            )
//            android.util.Log.d("ConversationViewModel", "Message lock disabled")
//        }
    }

    private fun verifyPasscode(passcode: String) {
        val isAuthenticated = passcode == _state.value.passcode
        _state.value = _state.value.copy(isAuthenticated = isAuthenticated)
        android.util.Log.d("ConversationViewModel", "Passcode verification: $isAuthenticated")
        if (isAuthenticated) {
            android.util.Log.d("ConversationViewModel", "Authentication successful, maintaining isAuthenticated state")
        } else {
            android.util.Log.d("ConversationViewModel", "Authentication failed, keeping isAuthenticated as false")
        }
    }

    private fun updatePermissionStatus() {
        _state.value = _state.value.copy(hasSmsPermission = hasPermission())
        
        // Load conversations nếu có quyền (giống project Messages)
        if (hasPermission()) {
            loadConversations()
        }
    }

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

    private fun onSegmentChange(seg: Seg) {
        android.util.Log.d("ConversationViewModel", "Changing segment to $seg")
        _state.value = _state.value.copy(selectedSeg = seg)
        _state.value = _state.value.copy(conversations = filterConversations(seg))
    }

    private fun toggleSelectionMode() {
        android.util.Log.d("ConversationViewModel", "Toggling selection mode to ${_state.value.selectionMode.not()}")
        _state.value = _state.value.copy(selectionMode = !_state.value.selectionMode)
        if (!_state.value.selectionMode) {
            _state.value = _state.value.copy(selectedItems = emptySet())
        }
    }

    private fun toggleItemSelection(threadId: Long) {
        android.util.Log.d("ConversationViewModel", "Toggling selection for threadId: $threadId, current selected: ${_state.value.selectedItems}")
        val currentSelected = _state.value.selectedItems
        _state.value = _state.value.copy(
            selectedItems = if (threadId in currentSelected) {
                currentSelected - threadId
            } else {
                currentSelected + threadId
            }
        )
        if (_state.value.selectedItems.isEmpty()) {
            _state.value = _state.value.copy(selectionMode = false)
        }
    }

    private fun selectAllItems() {
        val allThreadIds = _state.value.conversations.map { it.threadId }.toSet()
        _state.value = _state.value.copy(selectedItems = allThreadIds)
    }

    private fun filterConversations(seg: Seg): List<ConversationData> {
        val allConversations = _state.value.allConversations
        val filteredConversations = when (seg) {
            Seg.INBOX -> allConversations.filter { !it.isBlocked }
            Seg.UNREAD -> allConversations.filter { it.unreadCount > 0 && !it.isBlocked }
            Seg.OTP -> allConversations.filter { it.lastMessage.contains("OTP", ignoreCase = true) && !it.isBlocked }
            Seg.BLOCKED -> allConversations.filter { it.isBlocked }
        }
        
        // Sắp xếp lại sau khi filter để đảm bảo ghim vẫn ở đầu
        return sortConversations(filteredConversations)
    }

    private fun deselectAllItems() {
        _state.value = _state.value.copy(selectedItems = emptySet())
    }

    /**
     * Ghim các cuộc trò chuyện đã chọn
     */
    private fun pinSelectedConversations() {
        viewModelScope.launch {
            val selectedThreadIds = _state.value.selectedItems.toList()
            android.util.Log.d("ConversationViewModel", "Pinning conversations with threadIds: $selectedThreadIds")
            
            try {
                // Ghim các cuộc trò chuyện đã chọn
                pinnedConversationManager.pinConversations(selectedThreadIds)
                
                // Cập nhật trạng thái isPinned cho các cuộc trò chuyện
                updateConversationsPinStatus()
                
                // Tải lại danh sách hội thoại để sắp xếp lại
                loadConversations()
                
                // Cập nhật trạng thái để thoát chế độ chọn
                _state.update { currentState ->
                    currentState.copy(
                        selectedItems = emptySet(),
                        selectionMode = false
                    )
                }
                
                android.util.Log.d("ConversationViewModel", "Successfully pinned ${selectedThreadIds.size} conversations")
            } catch (e: Exception) {
                android.util.Log.e("ConversationViewModel", "Error pinning conversations: ${e.message}")
            }
        }
    }

    /**
     * Bỏ ghim các cuộc trò chuyện đã chọn
     */
    private fun unpinSelectedConversations() {
        viewModelScope.launch {
            val selectedThreadIds = _state.value.selectedItems.toList()
            android.util.Log.d("ConversationViewModel", "Unpinning conversations with threadIds: $selectedThreadIds")
            
            try {
                // Bỏ ghim các cuộc trò chuyện đã chọn
                pinnedConversationManager.unpinConversations(selectedThreadIds)
                
                // Cập nhật trạng thái isPinned cho các cuộc trò chuyện
                updateConversationsPinStatus()
                
                // Tải lại danh sách hội thoại để sắp xếp lại
                loadConversations()
                
                // Cập nhật trạng thái để thoát chế độ chọn
                _state.update { currentState ->
                    currentState.copy(
                        selectedItems = emptySet(),
                        selectionMode = false
                    )
                }
                
                android.util.Log.d("ConversationViewModel", "Successfully unpinned ${selectedThreadIds.size} conversations")
            } catch (e: Exception) {
                android.util.Log.e("ConversationViewModel", "Error unpinning conversations: ${e.message}")
            }
        }
    }

    /**
     * Cập nhật trạng thái isPinned cho tất cả cuộc trò chuyện
     */
    private fun updateConversationsPinStatus() {
        val pinnedThreadIds = pinnedConversationManager.getPinnedThreadIds()
        
        // Cập nhật trạng thái isPinned cho cached conversations
        cachedConversations.forEach { conversation ->
            conversation.isPinned = pinnedThreadIds.contains(conversation.threadId)
        }
        
        // Cập nhật state
        _state.update { currentState ->
            currentState.copy(
                allConversations = cachedConversations,
                conversations = filterConversations(currentState.selectedSeg)
            )
        }
    }

    /**
     * Sắp xếp cuộc trò chuyện: ghim lên đầu, sau đó theo thời gian
     */
    private fun sortConversations(conversations: List<ConversationData>): List<ConversationData> {
        return conversations.sortedWith(
            compareByDescending<ConversationData> { it.isPinned }
                .thenByDescending { it.timestamp }
        )
    }
}