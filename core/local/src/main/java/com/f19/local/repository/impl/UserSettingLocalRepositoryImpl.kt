package com.f19.local.repository.impl

import com.f19.local.dao.UserSettingDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toModel
import com.f19.local.model.UserSettingEntity
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.UserSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserSettingLocalRepositoryImpl @Inject constructor(
    private val userSettingDao: UserSettingDAO
) : UserSettingLocalRepository {

    override fun getUserSetting(): Flow<UserSetting?> {
        return userSettingDao.getUserSetting().map { it?.toModel() }
    }

    override suspend fun saveUserSetting(setting: UserSetting) {
        userSettingDao.upsertUserSetting(setting.toEntity())
    }
    override suspend fun updateMessageLockSettings(isMessageLockEnabled: Boolean, passcode: String?) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                isMessageLockEnabled = false,
                passcode = null,
                isFingerprintLockEnabled = false,
                isNotificationViewMe = true,
                isCallAnnouncementEnabled = true
            )
        val updatedSetting = currentSetting.copy(
            isMessageLockEnabled = isMessageLockEnabled,
            passcode = passcode
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }
    override suspend fun updateFingerprintLockSettings(isFingerprintLockEnabled: Boolean) {
        val currentSetting = userSettingDao.getUserSettingSynchronous() 
            ?: UserSettingEntity(
                isMessageLockEnabled = false,
                passcode = null,
                isFingerprintLockEnabled = false,
                isNotificationViewMe = true,
                isCallAnnouncementEnabled = true
            )
        val updatedSetting = currentSetting.copy(
            isFingerprintLockEnabled = isFingerprintLockEnabled
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }
    override suspend fun clearUserSetting() {
        userSettingDao.deleteUserSetting()
    }

    override suspend fun clearSessionToken() {
        val currentSetting = userSettingDao.getUserSettingSynchronous() ?: UserSettingEntity()
        val updatedSetting = currentSetting.copy(sessionToken = null)
        userSettingDao.upsertUserSetting(updatedSetting)
    }
    override suspend fun updateNotificationViewMeSettings(isNotificationViewMe: Boolean) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                isNotificationViewMe = true,
                isCallAnnouncementEnabled = true
            )
        val updatedSetting = currentSetting.copy(
            isNotificationViewMe = isNotificationViewMe
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }

    override suspend fun updateCallAnnouncementSettings(isCallAnnouncementEnabled: Boolean) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                isNotificationViewMe = true,
                isCallAnnouncementEnabled = true,
                isFullScreenCallEnabled = true
            )
        val updatedSetting = currentSetting.copy(
            isCallAnnouncementEnabled = isCallAnnouncementEnabled
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }

    override suspend fun updateFullScreenCallSettings(isFullScreenCallEnabled: Boolean) {
        val currentSetting = userSettingDao.getUserSettingSynchronous()
            ?: UserSettingEntity(
                isNotificationViewMe = true,
                isCallAnnouncementEnabled = true,
                isFullScreenCallEnabled = true
            )
        val updatedSetting = currentSetting.copy(
            isFullScreenCallEnabled = isFullScreenCallEnabled
        )
        userSettingDao.upsertUserSetting(updatedSetting)
    }
}