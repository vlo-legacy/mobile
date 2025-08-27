package com.f19.general_setting.setting_notification.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.GetAboutUseCase
import com.f19.domain.usecase.user.GetSearchedUsersUseCase
import com.f19.domain.usecase.user.GetViewedUsersUseCase
import com.f19.domain.usecase.user.NotificationViewMeUseCase
import com.f19.general_setting.setting_notification.ui.event.SettingNotificationEvent
import com.f19.general_setting.setting_notification.ui.state.SettingNotificationState
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
import com.f19.general_setting.viewed_me.ui.state.ViewedMeState
import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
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

                val isNotificationViewMe = userSetting?.isNotificationViewMe ?: true
                val isCallAnnouncementEnabled = userSetting?.isCallAnnouncementEnabled ?: true
                val isFullScreenCallEnabled = userSetting?.isFullScreenCallEnabled ?: true

                // Cập nhật state với giá trị mới từ local storage
                _state.update { currentState ->
                    val newState = currentState.copy(
                        profileViews = isNotificationViewMe,
                        callAnnouncement = isCallAnnouncementEnabled,
                        fullScreenCall = isFullScreenCallEnabled,
                        voiceAnnouncement = currentState.voiceAnnouncement,
                        blockedCalls = currentState.blockedCalls,
                        missedCalls = currentState.missedCalls,
                        smartMessages = currentState.smartMessages,
                        reminders = currentState.reminders
                    )

                    newState
                }
            }
        }
    }

    fun onEvent(event: SettingNotificationEvent) {
        when (event) {
            is SettingNotificationEvent.ToggleVoiceAnnouncement -> {
                _state.update { it.copy(voiceAnnouncement = event.enabled) }
            }
            is SettingNotificationEvent.ToggleBlockedCalls -> {
                _state.update { it.copy(blockedCalls = event.enabled) }
            }
            is SettingNotificationEvent.ToggleMissedCalls -> {
                _state.update { it.copy(missedCalls = event.enabled) }
            }
            is SettingNotificationEvent.ToggleSmartMessages -> {
                _state.update { it.copy(smartMessages = event.enabled) }
            }

            is SettingNotificationEvent.ToggleProfileViews -> {

                // Cập nhật UI state ngay lập tức
                _state.update { it.copy(profileViews = event.enabled) }
                updateNotificationViewMe(event.enabled)

                // Lưu setting vào local storage
                updateNotificationViewMeInLocal(event.enabled)
            }
            is SettingNotificationEvent.ToggleReminders -> {
                _state.update { it.copy(reminders = event.enabled) }
            }
            is SettingNotificationEvent.ToggleCallAnnouncement -> {
                // Cập nhật UI state ngay lập tức
                _state.update { it.copy(callAnnouncement = event.enabled) }
                // Lưu setting vào local storage
                updateCallAnnouncementInLocal(event.enabled)
            }
            is SettingNotificationEvent.ToggleFullScreenCall -> {
                // Cập nhật UI state ngay lập tức
                _state.update { it.copy(fullScreenCall = event.enabled) }
                // Lưu setting vào local storage
                updateFullScreenCallInLocal(event.enabled)
            }
        }
    }
    private fun updateNotificationViewMeInLocal(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                userSettingRepository.updateNotificationViewMeSettings(isEnabled)
                Log.d("SettingNotificationViewModel", "Saved isNotificationViewMe to local: $isEnabled")
            } catch (e: Exception) {
                Log.e("SettingNotificationViewModel", "Error saving to local", e)
            }
        }
    }

    private fun updateCallAnnouncementInLocal(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                userSettingRepository.updateCallAnnouncementSettings(isEnabled)
                Log.d("SettingNotificationViewModel", "Saved isCallAnnouncementEnabled to local: $isEnabled")
            } catch (e: Exception) {
                Log.e("SettingNotificationViewModel", "Error saving to local", e)
            }
        }
    }

    private fun updateFullScreenCallInLocal(isEnabled: Boolean) {
        viewModelScope.launch {
            try {
                userSettingRepository.updateFullScreenCallSettings(isEnabled)
                Log.d("SettingNotificationViewModel", "Saved isFullScreenCallEnabled to local: $isEnabled")
            } catch (e: Exception) {
                Log.e("SettingNotificationViewModel", "Error saving to local", e)
            }
        }
    }
    private fun updateNotificationViewMe(isEnabled: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // Gọi API để cập nhật server
                notificationViewMeUseCase.execute(isEnabled).onSuccess { response ->
                    if (response.success) {
                        // API thành công -> lưu vào local storage
                        updateNotificationViewMeInLocal(isEnabled)

                        _state.update {
                            it.copy(
                                successMessage = if (isEnabled) "Đã bật thông báo xem hồ sơ" else "Đã tắt thông báo xem hồ sơ",
                                isLoading = false
                            )
                        }

                        Log.d("SettingNotificationViewModel", "NotificationViewMe updated successfully: $isEnabled")
                    } else {
                        // API thất bại -> revert UI state
                        _state.update {
                            it.copy(
                                profileViews = !isEnabled, // Revert về giá trị cũ
                                error = response.message,
                                isLoading = false
                            )
                        }
                        Log.e("SettingNotificationViewModel", "Failed to update notification view me: ${response.message}")
                    }
                }.onFailure { err ->
                    // API error -> revert UI state
                    _state.update {
                        it.copy(
                            profileViews = !isEnabled, // Revert về giá trị cũ
                            error = err.message ?: "Lỗi kết nối",
                            isLoading = false
                        )
                    }
                    Log.e("SettingNotificationViewModel", "Error updating notification view me", err)
                }
            } catch (e: Exception) {
                // Exception -> revert UI state
                _state.update {
                    it.copy(
                        profileViews = !isEnabled, // Revert về giá trị cũ
                        error = "Lỗi không xác định",
                        isLoading = false
                    )
                }
            }
        }
    }
}
