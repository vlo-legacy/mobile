package com.f19.local.repository

import com.f19.model.UserSetting
import kotlinx.coroutines.flow.Flow

interface UserSettingLocalRepository {
    fun getUserSetting(): Flow<UserSetting?>
    suspend fun isLogin(): Boolean

    suspend fun saveUserSetting(setting: UserSetting)
    suspend fun clearUserSetting()
    suspend fun clearSessionToken()
    suspend fun updateNotificationViewMeSettings(isNotificationViewMeEnabled: Boolean)
    suspend fun updateNotificationSearchMeSettings(isNotificationSearchMeEnabled: Boolean)
    suspend fun updateVoiceIncomingCallSettings(isVoiceIncomingCallEnabled: Boolean)
    suspend fun updateNotificationBlockedCallSettings(isNotificationBlockedCallEnabled: Boolean)
}