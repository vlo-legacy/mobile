package com.f19.general_setting.setting_notification.ui.state


data class SettingNotificationState(
//    val voiceAnnouncement: Boolean = true,
//    val blockedCalls: Boolean = true,
//    val missedCalls: Boolean = true,
//    val smartMessages: Boolean = true,
//    val reminders: Boolean = true,
//    val fullScreenCall: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,

    val isViewMe: Boolean = true,
    val isSearchMe: Boolean = true,
    val isVoiceIncomingCall: Boolean = false,
    val isShowBlockedCall: Boolean = true,
)