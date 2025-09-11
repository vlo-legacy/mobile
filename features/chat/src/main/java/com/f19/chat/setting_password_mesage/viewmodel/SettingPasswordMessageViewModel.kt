package com.f19.chat.setting_password_mesage.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.setting_password_mesage.event.SettingPasswordMessageEvent
import com.f19.chat.setting_password_mesage.state.SettingPasswordMessageState
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.common.constants.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingPasswordMessageViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingPasswordMessageState())
    val state: StateFlow<SettingPasswordMessageState> = _state.asStateFlow()

    init {
//        viewModelScope.launch {
//            val settings = userSettingRepository.getUserSetting().firstOrNull()
//            Log.d("SettingPasswordViewModel", "Settings loaded: isMessageLockEnabled=${settings?.isMessageLockEnabled}, isFingerprintLockEnabled=${settings?.isFingerprintLockEnabled}, passcode=${settings?.passcode}")
//            _state.update {
//                it.copy(
//                    isPasswordSet = settings?.isMessageLockEnabled ?: false,
//                    isFingerprintEnabled = settings?.isFingerprintLockEnabled ?: false,
//                    isLoading = false
//                )
//            }
//        }
    }

    fun onEvent(event: SettingPasswordMessageEvent) {
        when (event) {
            is SettingPasswordMessageEvent.ToggleMessagePassword -> {
//                viewModelScope.launch {
//                    try {
//                        if (event.enable) {
//                            // BẬT mật khẩu – cần có passcode
//                            val currentPasscode = userSettingRepository.getUserSetting().firstOrNull()?.passcode
//                            Log.d("SettingPasswordViewModel", "ToggleMessagePassword: enable=${event.enable}, currentPasscode=$currentPasscode")
//                            if (currentPasscode.isNullOrEmpty()) {
//                                _state.update { it.copy(error = "Bạn chưa thiết lập mật khẩu.") }
//                                return@launch
//                            }
//
//                            userSettingRepository.updateMessageLockSettings(
//                                isMessageLockEnabled = true,
//                                passcode = currentPasscode
//                            )
//                        } else {
//                            // TẮT mật khẩu – xóa passcode
//                            userSettingRepository.updateMessageLockSettings(
//                                isMessageLockEnabled = false,
//                                passcode = null
//                            )
//                        }
//
//                        _state.update {
//                            it.copy(isPasswordSet = event.enable, error = null)
//                        }
//                    } catch (e: Exception) {
//                        _state.update {
//                            it.copy(error = "Lỗi khi cập nhật mật khẩu: ${e.message}")
//                        }
//                        Log.e("SettingPasswordViewModel", "Error updating message lock: ${e.message}")
//                    }
//                }
            }

            is SettingPasswordMessageEvent.ToggleFingerprint -> {
//                viewModelScope.launch {
//                    try {
//                        userSettingRepository.updateFingerprintLockSettings(
//                            isFingerprintLockEnabled = event.enable
//                        )
//                        _state.update {
//                            it.copy(isFingerprintEnabled = event.enable, error = null)
//                        }
//                        Log.d("SettingPasswordViewModel", "Fingerprint lock toggled: ${event.enable}")
//                    } catch (e: Exception) {
//                        _state.update {
//                            it.copy(error = "Lỗi khi bật vân tay: ${e.message}")
//                        }
//                        Log.e("SettingPasswordViewModel", "Error updating fingerprint lock: ${e.message}")
//                    }
//                }
            }

            is SettingPasswordMessageEvent.ChangePassword -> {
                // Chuyển đến màn hình thay đổi mật khẩu
                Log.d("SettingPasswordViewModel", "ChangePassword event triggered - navigating to ChangePasswordMessage")
                event.navController.navigate(Destination.ChangePasswordMessage.path)
            }

            is SettingPasswordMessageEvent.SetError -> {
                _state.update { it.copy(error = event.error) }
                Log.d("SettingPasswordViewModel", "Error set: ${event.error}")
            }
        }
    }
}