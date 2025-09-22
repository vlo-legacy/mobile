package com.f19.general_setting.setting_notification.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.impl.NotificationViewMeUseCase
import com.f19.general_setting.setting_notification.ui.event.SettingNotificationEvent
import com.f19.general_setting.setting_notification.ui.state.SettingNotificationState
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.common.NotificationStatus
import com.f19.model.common.NotificationType
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.NotificationDomainEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingNotificationViewModel @Inject constructor(
    private val notificationViewMeUseCase: NotificationViewMeUseCase,
    private val userSettingRepository: UserSettingLocalRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingNotificationState())
    val state: StateFlow<SettingNotificationState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            userSettingRepository.getUserSetting().collect { userSetting ->

                val isViewMe = userSetting?.isNotificationViewMe ?: true
                val isSearchMe = userSetting?.isNotificationSearchMe ?: true
                val isVoiceIncomingCall = userSetting?.voiceIncomingCall ?: false
                val isShowBlockedCall = userSetting?.isNotificationBlockedCall ?: true

                // Cập nhật state với giá trị mới từ local storage
                _state.update {
                    it.copy(
                        isViewMe = isViewMe,
                        isSearchMe = isSearchMe,
                        isVoiceIncomingCall = isVoiceIncomingCall,
                        isShowBlockedCall = isShowBlockedCall,
                    )
                }
            }
        }
    }

    fun onEvent(event: SettingNotificationEvent) {
        when (event) {
            is SettingNotificationEvent.ToggleWhoViewMe -> {
                updateNotificationViewMe(event.enabled)
            }
            is SettingNotificationEvent.ToggleWhoSearchMe -> {
                updateNotificationSearchMe(event.enabled)
            }
            is SettingNotificationEvent.ToggleVoiceIncomingCall -> {
                updateVoiceIncomingCallSettings(event.enabled)
            }
            is SettingNotificationEvent.ToggleBlockedCall -> {
                updateNotificationBlockedCallSettings(event.enabled)
            }
        }
    }

    private fun updateNotificationViewMeInLocal(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                userSettingRepository.updateNotificationViewMeSettings(isEnabled)
                Log.d(
                    "SettingNotificationViewModel",
                    "Saved isNotificationViewMe to local: $isEnabled"
                )
            } catch (e: Exception) {
                Log.e("SettingNotificationViewModel", "Error saving to local", e)
            }
        }
    }

    private fun updateNotificationSearchMeInLocal(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                userSettingRepository.updateNotificationSearchMeSettings(isEnabled)
                Log.d(
                    "SettingNotificationViewModel",
                    "Saved isNotificationViewMe to local: $isEnabled"
                )
            } catch (e: Exception) {
                Log.e("SettingNotificationViewModel", "Error saving to local", e)
            }
        }
    }

    private fun updateNotificationBlockedCallSettings(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                userSettingRepository.updateNotificationBlockedCallSettings(isEnabled)
                _state.update { it.copy(isShowBlockedCall = isEnabled) }
            } catch (e: Exception) {
                _state.update { it.copy(isShowBlockedCall = !isEnabled) }
            }
        }
    }

    private fun updateVoiceIncomingCallSettings(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                userSettingRepository.updateVoiceIncomingCallSettings(isEnabled)
                _state.update { it.copy(isVoiceIncomingCall = isEnabled) }
            } catch (e: Exception) {
                _state.update { it.copy(isVoiceIncomingCall = !isEnabled) }
            }
        }
    }

    private fun updateNotificationViewMe(isEnabled: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // Gọi API để cập nhật server
                val status =
                    if (isEnabled) NotificationStatus.ON.value else NotificationStatus.OFF.value
                notificationViewMeUseCase.execute(NotificationType.VIEW_ME.value, status)
                    .onSuccess { response: NotificationDomainEntity ->

                        // API thành công -> lưu vào local storage
                        updateNotificationViewMeInLocal(isEnabled)

                        _state.update {
                            it.copy(
                                isViewMe = isEnabled,
                                successMessage = if (isEnabled) "Đã bật thông báo xem hồ sơ" else "Đã tắt thông báo xem hồ sơ",
                                isLoading = false
                            )
                        }
                    }.onError { err ->
                    // API error -> revert UI state
                    _state.update {
                        it.copy(
                            isViewMe = !isEnabled, // Revert về giá trị cũ
                            error = err.message ?: "Lỗi kết nối",
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                // Exception -> revert UI state
                _state.update {
                    it.copy(
                        isViewMe = !isEnabled, // Revert về giá trị cũ
                        error = "Lỗi không xác định",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun updateNotificationSearchMe(isEnabled: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // Gọi API để cập nhật server
                val status =
                    if (isEnabled) NotificationStatus.ON.value else NotificationStatus.OFF.value
                notificationViewMeUseCase.execute(NotificationType.SEARCH_ME.value, status)
                    .onSuccess { response: NotificationDomainEntity ->

                        updateNotificationSearchMeInLocal(isEnabled)

                        _state.update {
                            it.copy(
                                isSearchMe = isEnabled,
                                successMessage = if (isEnabled) "Đã bật thông báo xem hồ sơ" else "Đã tắt thông báo xem hồ sơ",
                                isLoading = false
                            )
                        }

                        Log.d(
                            "SettingNotificationViewModel",
                            "NotificationViewMe updated successfully: $isEnabled"
                        )

                    }.onError { err ->
                    // API error -> revert UI state
                    _state.update {
                        it.copy(
                            isSearchMe = !isEnabled, // Revert về giá trị cũ
                            error = err.message ?: "Lỗi kết nối",
                            isLoading = false
                        )
                    }
                    Log.e(
                        "SettingNotificationViewModel",
                        "Error updating notification view me",
                        err
                    )
                }
            } catch (e: Exception) {
                // Exception -> revert UI state
                _state.update {
                    it.copy(
                        isSearchMe = !isEnabled, // Revert về giá trị cũ
                        error = "Lỗi không xác định",
                        isLoading = false
                    )
                }
            }
        }
    }
}
