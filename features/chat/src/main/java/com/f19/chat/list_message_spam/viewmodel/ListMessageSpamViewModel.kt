package com.f19.chat.list_message_spam.viewmodel

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.conversation.data_class.ConversationData
import com.f19.chat.list_message_spam.event.ListMessageSpamEvent
import com.f19.chat.list_message_spam.state.ListMessageSpamState
import com.f19.common.BlockedNumbersManager
import com.f19.common.utils.ContactUtils.getContactNameFromPhoneNumber
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListMessageSpamViewModel @Inject constructor(
    private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ListMessageSpamState())
    val state: StateFlow<ListMessageSpamState> = _state.asStateFlow()

    fun onEvent(event: ListMessageSpamEvent) {
        when (event) {
            is ListMessageSpamEvent.LoadBlockedConversations -> {
                loadBlockedConversations()
            }
            is ListMessageSpamEvent.UpdatePermissionStatus -> {
                updatePermissionStatus()
            }
            is ListMessageSpamEvent.ToggleSelectionMode -> {
                _state.update { it.copy(selectionMode = !it.selectionMode, selectedItems = emptySet()) }
            }
            is ListMessageSpamEvent.SelectItem -> {
                val currentSelected = _state.value.selectedItems.toMutableSet()
                if (currentSelected.contains(event.threadId)) {
                    currentSelected.remove(event.threadId)
                } else {
                    currentSelected.add(event.threadId)
                }
                _state.update { it.copy(selectedItems = currentSelected) }
            }
            is ListMessageSpamEvent.SelectAllItems -> {
                val allThreadIds = _state.value.blockedConversations.map { it.threadId.toString() }.toSet()
                _state.update { it.copy(selectedItems = allThreadIds) }
            }
            is ListMessageSpamEvent.DeselectAllItems -> {
                _state.update { it.copy(selectedItems = emptySet()) }
            }
            is ListMessageSpamEvent.DeleteSelectedConversations -> {
                deleteSelectedConversations()
            }
            is ListMessageSpamEvent.DeleteAllBlockedNumbers -> {
                deleteAllBlockedNumbers()
            }
            is ListMessageSpamEvent.MarkSelectedConversationsAsRead -> {
                markSelectedConversationsAsRead()
            }
            is ListMessageSpamEvent.UnblockSelectedNumbers -> {
                unblockSelectedNumbers()
            }
            is ListMessageSpamEvent.NavigateToMessage -> {
                event.navController.navigate("message/${event.threadId}")
            }
        }
    }

    private fun loadBlockedConversations() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            try {
                // Lấy danh sách các số đã chặn
                val blockedNumbers = BlockedNumbersManager.getAllBlockedNumbers(context)
                
                // Tạo danh sách conversation cho các số đã chặn
                val blockedConversations = blockedNumbers.map { phoneNumber ->
                    val contactName = getContactNameFromPhoneNumber(context, phoneNumber)
                    val displayName = contactName ?: phoneNumber
                    
                    ConversationData(
                        threadId = phoneNumber.hashCode().toLong(), // Sử dụng hash code làm threadId
                        phoneNumber = phoneNumber,
                        contactName = contactName,
                        lastMessage = "", // Bỏ dòng "Số này đã bị chặn"
                        timestamp = System.currentTimeMillis(),
                        unreadCount = 0,
                        isBlocked = true
                    )
                }
                
                _state.update { 
                    it.copy(
                        isLoading = false,
                        blockedConversations = blockedConversations
                    )
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = "Lỗi khi tải danh sách chặn: ${e.message}"
                    )
                }
            }
        }
    }

    private fun updatePermissionStatus() {
        viewModelScope.launch {
            val hasReadSmsPermission = context.checkSelfPermission(android.Manifest.permission.READ_SMS) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val hasReceiveSmsPermission = context.checkSelfPermission(android.Manifest.permission.RECEIVE_SMS) == android.content.pm.PackageManager.PERMISSION_GRANTED
            
            _state.update { 
                it.copy(hasSmsPermission = hasReadSmsPermission && hasReceiveSmsPermission)
            }
            
            // Nếu có quyền thì load dữ liệu
            if (hasReadSmsPermission && hasReceiveSmsPermission) {
                loadBlockedConversations()
            }
        }
    }

    private fun deleteSelectedConversations() {
        // Xóa các conversation đã chọn
        // Trong trường hợp này, có thể là xóa khỏi danh sách chặn
        viewModelScope.launch {
            val selectedThreadIds = _state.value.selectedItems
            val updatedConversations = _state.value.blockedConversations.filter { conversation -> 
                conversation.threadId.toString() !in selectedThreadIds 
            }
            
            _state.update { 
                it.copy(
                    blockedConversations = updatedConversations,
                    selectedItems = emptySet(),
                    selectionMode = false
                )
            }
        }
    }
    
    private fun deleteAllBlockedNumbers() {
        // Xóa tất cả số đã chặn
        viewModelScope.launch {
            val success = BlockedNumbersManager.clearAllBlockedNumbers(context)
            if (success) {
                _state.update { 
                    it.copy(
                        blockedConversations = emptyList(),
                        selectedItems = emptySet(),
                        selectionMode = false
                    )
                }
            }
        }
    }

    private fun markSelectedConversationsAsRead() {
        // Đánh dấu đã đọc - không áp dụng cho danh sách chặn
    }

    private fun unblockSelectedNumbers() {
        viewModelScope.launch {
            val selectedThreadIds = _state.value.selectedItems
            
            selectedThreadIds.forEach { threadId ->
                // Tìm phoneNumber từ threadId
                val conversation = _state.value.blockedConversations.find { it.threadId.toString() == threadId }
                conversation?.let { conv ->
                    BlockedNumbersManager.removeBlockedNumber(context, conv.phoneNumber)
                }
            }
            
            // Reload danh sách sau khi bỏ chặn
            loadBlockedConversations()
            
            _state.update { 
                it.copy(
                    selectedItems = emptySet(),
                    selectionMode = false
                )
            }
        }
    }
} 