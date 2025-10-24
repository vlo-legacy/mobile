package com.f19.local.repository.impl

import com.f19.local.dao.UserSettingDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toModel
import com.f19.local.model.UserSettingEntity
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.UserSetting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserSettingLocalRepositoryImpl @Inject constructor(
    private val userSettingDao: UserSettingDAO
) : UserSettingLocalRepository {

    override fun getUserSetting(): Flow<UserSetting?> {
        return userSettingDao.getUserSetting().map { it?.toModel() }
    }

    override suspend fun isLogin(): Boolean = withContext(Dispatchers.IO) {
        val userSetting = userSettingDao.getUserSettingSynchronous()
        userSetting?.sessionToken?.isNotEmpty() == true
    }

    override suspend fun saveUserSetting(setting: UserSetting) {
        userSettingDao.upsertUserSetting(setting.toEntity())
    }

    override suspend fun clearUserSetting() {
        userSettingDao.deleteUserSetting()
    }

    override suspend fun clearSessionToken() {
        val currentSetting = userSettingDao.getUserSettingSynchronous() ?: UserSettingEntity()
        val updatedSetting = currentSetting.copy(userId = null, phoneNumber = null,sessionToken = null,isNotificationViewMe=false,isNotificationSearchMe=false,isNotificationBlockedCall=false,voiceIncomingCall=false )
        userSettingDao.upsertUserSetting(updatedSetting)
    }

    override suspend fun updateNotificationViewMeSettings(
        isNotificationViewMeEnabled: Boolean,
    ) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                isNotificationViewMe = isNotificationViewMeEnabled,
            )
        val updatedSetting = currentSetting.copy(
            isNotificationViewMe = isNotificationViewMeEnabled
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }

    override suspend fun updateNotificationSearchMeSettings(
        isNotificationSearchMeEnabled: Boolean,
    ) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                isNotificationSearchMe = isNotificationSearchMeEnabled,
            )
        val updatedSetting = currentSetting.copy(
            isNotificationSearchMe = isNotificationSearchMeEnabled
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }

    override suspend fun updateVoiceIncomingCallSettings(
        isVoiceIncomingCallEnabled: Boolean,
    ) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                voiceIncomingCall = isVoiceIncomingCallEnabled,
            )
        val updatedSetting = currentSetting.copy(
            voiceIncomingCall = isVoiceIncomingCallEnabled
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }

    override suspend fun updateNotificationBlockedCallSettings(
        isNotificationBlockedCallEnabled: Boolean,
    ) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                isNotificationBlockedCall = isNotificationBlockedCallEnabled,
            )
        val updatedSetting = currentSetting.copy(
            isNotificationBlockedCall = isNotificationBlockedCallEnabled
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }
}