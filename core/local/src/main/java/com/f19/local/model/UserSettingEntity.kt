package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_setting")
data class UserSettingEntity(
    @PrimaryKey val id: String = "user_setting",
    val userId: String? = null,
    val sessionToken: String? = null,
    val stoken: String? = null,
    val phoneNumber: String? = null,
    val isMessageLockEnabled: Boolean = false,
    val passcode: String? = null,
    val isFingerprintLockEnabled: Boolean = false,
    val isNotificationViewMe: Boolean = true,
    val isCallAnnouncementEnabled: Boolean = true,
    val isFullScreenCallEnabled: Boolean = true
)