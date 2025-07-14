package com.f19.domain.usecase.user.impl

import android.os.Build
import androidx.annotation.RequiresExtension
import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.RegisterRequest
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.RegisterResponse
import com.f19.model.response.VerifyOtpResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class CheckPhoneUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : CheckPhoneUseCase {
//    override suspend fun execute(request: CheckPhoneRequest): Result<CheckPhoneResponse> =
//        runCatching { repo.checkPhone(request) }
    ///
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun execute(request: CheckPhoneRequest): Result<CheckPhoneResponse> {
        return try {
            val response = repo.checkPhone(request)
//            ZoomSession.userId = data.userId
//            ZoomSession.sessionToken = data.sessionToken
            Result.success(response)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?:ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
}