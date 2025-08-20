package com.f19.domain.usecase.call.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.call.GetProfileByUserIdUseCase
import com.f19.model.response.GetProfileByUserIdResponse
import com.f19.remote.call.CallRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class GetProfileByUserIdImpl @Inject constructor(
    private val repo: CallRepository
) : GetProfileByUserIdUseCase {
    
    override suspend fun execute(userId: String): Result<GetProfileByUserIdResponse> {
        return try {
            val response = repo.getProfileByUserId(userId)
            Result.success(response)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
}
