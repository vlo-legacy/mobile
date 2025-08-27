package com.f19.local.mapper

import com.f19.local.model.UserSettingEntity
import com.f19.model.UserSetting
import kotlin.Boolean


fun UserSettingEntity.toModel(): UserSetting {
    return UserSetting(
        id = id,
        userId = userId,
        sessionToken = sessionToken,
        stoken = stoken,
        phoneNumber = phoneNumber,
        isMessageLockEnabled = isMessageLockEnabled,
        passcode = passcode,
        isFingerprintLockEnabled = isFingerprintLockEnabled,
        isNotificationViewMe = isNotificationViewMe,
        isCallAnnouncementEnabled = isCallAnnouncementEnabled,
        isFullScreenCallEnabled = isFullScreenCallEnabled
    )
}

fun UserSetting.toEntity(): UserSettingEntity {
    return UserSettingEntity(
        id = id,
        userId = userId,
        sessionToken = sessionToken,
        stoken = stoken,
        phoneNumber = phoneNumber,
        isMessageLockEnabled = isMessageLockEnabled,
        passcode = passcode,
        isFingerprintLockEnabled = isFingerprintLockEnabled,
        isNotificationViewMe = isNotificationViewMe,
        isCallAnnouncementEnabled = isCallAnnouncementEnabled,
        isFullScreenCallEnabled = isFullScreenCallEnabled
    )
}