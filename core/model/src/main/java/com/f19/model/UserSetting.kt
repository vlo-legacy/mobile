package com.f19.model


data class UserSetting(
    val id: String = "user_setting",
    val userId: String? = null,
    val phoneNumber: String? = null,
    val sessionToken: String? = null,
    val isNotificationViewMe: Boolean = true,
    val isNotificationSearchMe: Boolean = true,
    val voiceIncomingCall: Boolean = false,
    val isNotificationBlockedCall: Boolean = true,
)