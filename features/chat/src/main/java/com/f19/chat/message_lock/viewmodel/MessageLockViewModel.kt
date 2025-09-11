package com.f19.chat.message_lock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.message_lock.event.MessageLockEvent
import com.f19.chat.message_lock.state.MessageLockState
import com.f19.chat.message_setting.event.MessageSettingEvent
import com.f19.common.constants.Destination
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageLockViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MessageLockState())
    val state = _state.asStateFlow()

    init {
        loadLockStatus()
    }
    fun onEvent(event: MessageLockEvent) {
        when (event) {
            is MessageLockEvent.CreatePasswordMessage -> {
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
        }
    }

    fun loadLockStatus() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                // Giả sử bạn có phương thức lấy trạng thái khoá từ repository
//                val locked = userSettingRepository.isMessageLocked()
//                _state.update {
//                    it.copy(isLoading = false, isLocked = locked)
//                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }

    fun setMessageLock(enabled: Boolean) {
        viewModelScope.launch {
            try {
//                userSettingRepository.setMessageLocked(enabled)
                _state.update { it.copy(isLocked = enabled) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }
}
