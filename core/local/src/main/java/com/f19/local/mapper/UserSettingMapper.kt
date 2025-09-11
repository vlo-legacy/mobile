package com.f19.local.mapper

import com.f19.local.model.UserSettingEntity
import com.f19.model.UserSetting
import kotlin.Boolean


fun UserSettingEntity.toModel(): UserSetting {
    return UserSetting(
        id = id,
        phoneNumber = phoneNumber,
        userId = userId,
        sessionToken = sessionToken,
        isNotificationViewMe = isNotificationViewMe,
        isNotificationSearchMe = isNotificationSearchMe,
        voiceIncomingCall = voiceIncomingCall,
        isNotificationBlockedCall = isNotificationBlockedCall,
    )
}

fun UserSetting.toEntity(): UserSettingEntity {
    return UserSettingEntity(
        id = id,
        phoneNumber = phoneNumber,
        userId = userId,
        sessionToken = sessionToken,
        isNotificationViewMe = isNotificationViewMe,
        isNotificationSearchMe = isNotificationSearchMe,
        voiceIncomingCall = voiceIncomingCall,
        isNotificationBlockedCall = isNotificationBlockedCall,
    )
}