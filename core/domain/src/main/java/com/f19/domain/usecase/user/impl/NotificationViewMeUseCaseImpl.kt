package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject
import com.f19.domain.usecase.user.NotificationViewMeUseCase
import com.f19.model.response.BaseResponse

import kotlin.Result

class NotificationViewMeUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : NotificationViewMeUseCase {

    override suspend fun execute(notification: Boolean): Result<BaseResponse> {
        return try {
            val response = repo.notificationViewMe(notification)
            Result.success(response)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            val errorMessage = e.message ?: ErrorMessages.UNKNOWN_ERROR
            Result.failure(Exception(errorMessage, e))
        }
    }
}