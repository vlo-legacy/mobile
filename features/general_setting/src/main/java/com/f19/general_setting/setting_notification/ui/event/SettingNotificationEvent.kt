package com.f19.general_setting.setting_notification.ui.event

sealed class SettingNotificationEvent {

    data class ToggleWhoViewMe(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleWhoSearchMe(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleBlockedCall(val enabled: Boolean) : SettingNotificationEvent()
    data class ToggleVoiceIncomingCall(val enabled: Boolean) : SettingNotificationEvent()
}
