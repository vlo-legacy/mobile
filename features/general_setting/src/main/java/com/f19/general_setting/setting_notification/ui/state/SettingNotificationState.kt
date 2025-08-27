package com.f19.general_setting.setting_notification.ui.state

import com.f19.model.response.ViewerResponse


data class SettingNotificationState(
    val voiceAnnouncement: Boolean = true,
    val blockedCalls: Boolean = true,
    val missedCalls: Boolean = true,
    val smartMessages: Boolean = true,
    val profileViews: Boolean = true,
    val reminders: Boolean = true,
    val callAnnouncement: Boolean = true,
    val fullScreenCall: Boolean = true,
    val isLoading: Boolean = false, // Thêm trường này
    val error: String? = null,
    val successMessage: String? = null
)