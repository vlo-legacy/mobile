package com.f19.chat.create_password_mesage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.create_password_mesage.event.CreatePasswordMessageEvent
import com.f19.chat.create_password_mesage.state.CreatePasswordMessageState
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.chat.conversation.session.ConversationSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel

class CreatePasswordMessageViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CreatePasswordMessageState())
    val state: StateFlow<CreatePasswordMessageState> = _state.asStateFlow()

    fun onEvent(event: CreatePasswordMessageEvent) {
        when (event) {
            is CreatePasswordMessageEvent.OnKeyPressed -> {
                if (event.value.all { it.isDigit() } && event.value.length <= 4) {
                    _state.update { it.copy(password = event.value, error = null) }
                    if (event.value.length == 4) {
                        onEvent(CreatePasswordMessageEvent.SetPassword(event.value))
                    }
                } else {
                    _state.update { it.copy(error = "Vui lòng chỉ nhập số, tối đa 4 chữ số") }
                }
            }
            is CreatePasswordMessageEvent.OnBackspace -> {
                _state.update { it.copy(password = it.password.dropLast(1), error = null) }
            }
            is CreatePasswordMessageEvent.SetPassword -> {
//                viewModelScope.launch {
//                    try {
//                        userSettingRepository.updateMessageLockSettings(
//                            isMessageLockEnabled = true,
//                            passcode = event.password
//                        )
//                        _state.update { it.copy(isPasswordSet = true, error = null) }
//
//                        // Set session để tránh việc tự động chuyển hướng khi quay về ConversationScreen
//                        // Chỉ set session nếu không phải đang thay đổi mật khẩu
//                        ConversationSession.setAuthenticated(true)
//                    } catch (e: Exception) {
//                        _state.update { it.copy(error = "Lỗi khi lưu mật khẩu: ${e.message}") }
//                    }
//                }
            }
            is CreatePasswordMessageEvent.EnableFingerprint -> {
//                viewModelScope.launch {
//                    try {
//                        userSettingRepository.updateFingerprintLockSettings(
//                            isFingerprintLockEnabled = event.enable
//                        )
//                        _state.update { it.copy(isFingerprintEnabled = event.enable, error = null) }
//                    } catch (e: Exception) {
//                        _state.update { it.copy(error = "Lỗi khi bật vân tay: ${e.message}") }
//                    }
//                }
            }
            is CreatePasswordMessageEvent.ResetPassword -> {
                _state.update { it.copy(password = "", isPasswordSet = false, error = null) }
            }
            is CreatePasswordMessageEvent.SetError -> { // Xử lý sự kiện SetError
                _state.update { it.copy(error = event.error) }
            }
            
            // Events cho bước xác nhận mật khẩu
            is CreatePasswordMessageEvent.OnConfirmKeyPressed -> {
                if (event.value.all { it.isDigit() } && event.value.length <= 4) {
                    _state.update { it.copy(confirmPassword = event.value, error = null) }
                    
                    if (event.value.length == 4) {
                        // Kiểm tra xem mật khẩu xác nhận có khớp với mật khẩu gốc không
                        if (event.value == _state.value.password) {
                            _state.update { it.copy(isPasswordConfirmed = true, error = null) }
                            
                            // Set session để tránh việc tự động chuyển hướng khi quay về ConversationScreen
                            ConversationSession.setAuthenticated(true)
                        } else {
                            _state.update { it.copy(error = "Mật khẩu xác nhận không khớp") }
                        }
                    }
                } else {
                    _state.update { it.copy(error = "Vui lòng chỉ nhập số, tối đa 4 chữ số") }
                }
            }
            is CreatePasswordMessageEvent.OnConfirmBackspace -> {
                _state.update { it.copy(confirmPassword = it.confirmPassword.dropLast(1), error = null) }
            }
            is CreatePasswordMessageEvent.ResetConfirmPassword -> {
                _state.update { it.copy(confirmPassword = "", isPasswordConfirmed = false, error = null) }
            }
        }
    }
}