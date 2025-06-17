package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.CreateLoginFlowUseCase
import com.f19.domain.usecase.user.SubmitLoginFlowUseCase
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class SubmitLoginFlowUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : SubmitLoginFlowUseCase {
    override suspend fun execute(request: SubmitLoginRequest): Result<SubmitLoginResponse> {
        return try {
            val response = repo.submitLoginFlow(request)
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