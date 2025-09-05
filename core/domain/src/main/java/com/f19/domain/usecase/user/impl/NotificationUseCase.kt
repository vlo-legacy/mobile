package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.model.response.FCMParam
import com.f19.model.response.FCMResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class NotificationUseCase @Inject constructor(
    private val repo: UserRepository
) {
    suspend fun execute(fcmParam: FCMParam)  = repo.getNotification(fcmParam)
}