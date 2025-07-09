package com.f19.general_setting.setting_notification.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.GetSearchedUsersUseCase
import com.f19.domain.usecase.user.GetViewedUsersUseCase
import com.f19.general_setting.setting_notification.ui.event.SettingNotificationEvent
import com.f19.general_setting.setting_notification.ui.state.SettingNotificationState
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
import com.f19.general_setting.viewed_me.ui.state.ViewedMeState
import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingNotificationViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(SettingNotificationState())
    val state: StateFlow<SettingNotificationState> = _state.asStateFlow()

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
                _state.update { it.copy(profileViews = event.enabled) }
            }
            is SettingNotificationEvent.ToggleReminders -> {
                _state.update { it.copy(reminders = event.enabled) }
            }
        }
    }
}
