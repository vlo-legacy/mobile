package com.f19.local.repository

import com.f19.model.UserSetting
import kotlinx.coroutines.flow.Flow

interface UserSettingLocalRepository {
    fun getUserSetting(): Flow<UserSetting?>

    suspend fun saveUserSetting(setting: UserSetting)

    suspend fun clearUserSetting()
    suspend fun updateMessageLockSettings(isMessageLockEnabled: Boolean, passcode: String?)
    suspend fun updateFingerprintLockSettings(isFingerprintLockEnabled: Boolean)
    suspend fun clearSessionToken()
    suspend fun updateNotificationViewMeSettings(isNotificationViewMe: Boolean)
    suspend fun updateCallAnnouncementSettings(isCallAnnouncementEnabled: Boolean)
    suspend fun updateFullScreenCallSettings(isFullScreenCallEnabled: Boolean)
}