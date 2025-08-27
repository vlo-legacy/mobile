package com.f19.general_setting.setting_notification.ui.event

import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab

sealed class SettingNotificationEvent {
    data class ToggleVoiceAnnouncement(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleBlockedCalls(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleMissedCalls(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleSmartMessages(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleProfileViews(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleReminders(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleCallAnnouncement(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleFullScreenCall(val enabled: Boolean) : SettingNotificationEvent()
}
