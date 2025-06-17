package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.CreateLoginFlowUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import com.google.gson.Gson
import retrofit2.HttpException
import javax.inject.Inject

class UpdateRegistrationFlowUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : UpdateRegistrationFlowUseCase {

    override suspend fun execute(request: UpdateRegistrationFlowRequest): Result<SubmitLoginResponse> {
        return try {
            val response = repo.updateRegistrationFlow(request)
            Result.success(response)
        } catch (e: HttpException) {
            if (e.code() == 400) {
                // Parse response body cho status 400
                val errorBody = e.response()?.errorBody()?.string()
                try {
                    // Giả sử dùng Gson để parse
                    val response = Gson().fromJson(errorBody, SubmitLoginResponse::class.java)
                    Result.success(response) // Trả về success với response
                } catch (parseException: Exception) {
                    // Nếu parse thất bại, trả về failure
                    val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
                    Result.failure(ApiException(Status(e.code(), errorMessage)))
                }
            } else {
                // Các status khác
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
                Result.failure(ApiException(Status(e.code(), errorMessage)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
}