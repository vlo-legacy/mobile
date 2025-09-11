package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.response.NotificationDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class NotificationViewMeUseCase @Inject constructor(
    private val repo: UserRepository
)  {
    suspend fun execute(notificationType: String, status: String): Resource<NotificationDomainEntity> = 
        repo.updateNotificationSetting(notificationType, status)
}