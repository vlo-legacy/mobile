package com.f19.domain.usecase.user.impl

import com.f19.remote.user.UserRepository
import javax.inject.Inject

class NotificationViewMeUseCase @Inject constructor(
    private val repo: UserRepository
)  {
    suspend fun execute(notification: Boolean) = repo.notificationViewMe(notification)
}