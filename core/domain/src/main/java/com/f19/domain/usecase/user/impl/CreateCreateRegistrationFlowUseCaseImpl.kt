package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.CreateRegistrationFlowUseCase
import com.f19.model.response.CreateFlowResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class CreateCreateRegistrationFlowUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : CreateRegistrationFlowUseCase {

    override suspend fun execute(): Result<CreateFlowResponse> {
        return try {
            val response = repo.createRegistrationFlow()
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