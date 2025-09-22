package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_setting")
data class UserSettingEntity(
    @PrimaryKey val id: String = "user_setting",
    val userId: String? = null,
    val phoneNumber: String? = null,
    val sessionToken: String? = null,
    val isNotificationViewMe: Boolean = true,
    val isNotificationSearchMe: Boolean = true,
    val isNotificationBlockedCall: Boolean = true,
    val voiceIncomingCall: Boolean = false,
)