package com.f19.chat.change_password_mesage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.change_password_mesage.event.ChangePasswordMessageEvent
import com.f19.chat.change_password_mesage.state.ChangePasswordMessageState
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
class ChangePasswordMessageViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordMessageState())
    val state: StateFlow<ChangePasswordMessageState> = _state.asStateFlow()

    fun onEvent(event: ChangePasswordMessageEvent) {
        when (event) {
            // Events cho bước xác thực mật khẩu cũ
            is ChangePasswordMessageEvent.OnOldPasswordKeyPressed -> {
                if (event.value.all { it.isDigit() } && event.value.length <= 4) {
                    _state.update { it.copy(oldPassword = event.value, error = null) }
                    if (event.value.length == 4) {
                        onEvent(ChangePasswordMessageEvent.VerifyOldPassword(event.value))
                    }
                } else {
                    _state.update { it.copy(error = "Vui lòng chỉ nhập số, tối đa 4 chữ số") }
                }
            }
            is ChangePasswordMessageEvent.OnOldPasswordBackspace -> {
                _state.update { it.copy(oldPassword = it.oldPassword.dropLast(1), error = null) }
            }
            is ChangePasswordMessageEvent.VerifyOldPassword -> {
//                viewModelScope.launch {
//                    try {
//                        val currentSettings = userSettingRepository.getUserSetting().firstOrNull()
//                        val currentPassword = currentSettings?.passcode
//
//                        if (currentPassword == event.password) {
//                            _state.update { it.copy(isOldPasswordVerified = true, error = null) }
//                        } else {
//                            _state.update { it.copy(error = "Mật khẩu cũ không đúng") }
//                        }
//                    } catch (e: Exception) {
//                        _state.update { it.copy(error = "Lỗi khi xác thực mật khẩu: ${e.message}") }
//                    }
//                }
            }
            is ChangePasswordMessageEvent.ResetOldPassword -> {
                _state.update { it.copy(oldPassword = "", isOldPasswordVerified = false, error = null) }
            }
            
            // Events cho bước nhập mật khẩu mới
            is ChangePasswordMessageEvent.OnNewPasswordKeyPressed -> {
                if (event.value.all { it.isDigit() } && event.value.length <= 4) {
                    _state.update { it.copy(newPassword = event.value, error = null) }
                    if (event.value.length == 4) {
                        onEvent(ChangePasswordMessageEvent.SetNewPassword(event.value))
                    }
                } else {
                    _state.update { it.copy(error = "Vui lòng chỉ nhập số, tối đa 4 chữ số") }
                }
            }
            is ChangePasswordMessageEvent.OnNewPasswordBackspace -> {
                _state.update { it.copy(newPassword = it.newPassword.dropLast(1), error = null) }
            }
            is ChangePasswordMessageEvent.SetNewPassword -> {
                _state.update { it.copy(isNewPasswordSet = true, error = null) }
            }
            
            // Events cho bước xác nhận mật khẩu mới
            is ChangePasswordMessageEvent.OnConfirmKeyPressed -> {
//                if (event.value.all { it.isDigit() } && event.value.length <= 4) {
//                    _state.update { it.copy(confirmPassword = event.value, error = null) }
//
//                    if (event.value.length == 4) {
//                        // Kiểm tra xem mật khẩu xác nhận có khớp với mật khẩu mới không
//                        if (event.value == _state.value.newPassword) {
//                            // Lưu mật khẩu mới
//                            viewModelScope.launch {
//                                try {
//                                    userSettingRepository.updateMessageLockSettings(
//                                        isMessageLockEnabled = true,
//                                        passcode = event.value
//                                    )
//                                    _state.update { it.copy(isPasswordConfirmed = true, error = null) }
//
//                                    // Set session để tránh việc tự động chuyển hướng khi quay về ConversationScreen
//                                    ConversationSession.setAuthenticated(true)
//                                } catch (e: Exception) {
//                                    _state.update { it.copy(error = "Lỗi khi lưu mật khẩu: ${e.message}") }
//                                }
//                            }
//                        } else {
//                            _state.update { it.copy(error = "Mật khẩu xác nhận không khớp") }
//                        }
//                    }
//                } else {
//                    _state.update { it.copy(error = "Vui lòng chỉ nhập số, tối đa 4 chữ số") }
//                }
            }
            is ChangePasswordMessageEvent.OnConfirmBackspace -> {
                _state.update { it.copy(confirmPassword = it.confirmPassword.dropLast(1), error = null) }
            }
            is ChangePasswordMessageEvent.ResetConfirmPassword -> {
                _state.update { it.copy(confirmPassword = "", isPasswordConfirmed = false, error = null) }
            }
            
            // Events khác
            is ChangePasswordMessageEvent.EnableFingerprint -> {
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
            is ChangePasswordMessageEvent.SetError -> {
                _state.update { it.copy(error = event.error) }
            }
        }
    }
} 