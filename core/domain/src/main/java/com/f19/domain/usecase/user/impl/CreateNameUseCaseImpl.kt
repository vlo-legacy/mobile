package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.Result

class CreateNameUseCaseImpl @Inject constructor(
    private val repo: UserRepository,
) : CreateNameUseCase {

    override suspend fun execute(request: CreateNameRequest): Result<CreateNameResponse> {
        return try {
            val response = repo.createName(request)
            Result.success(response.copy(code = 200))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val errorResponse = CreateNameResponse(
                code = 400,
                message = errorMessage,
                data = null,
                resultMetadata = null
            )
            Result.failure(ApiException(Status(e.code(), errorMessage)))
        } catch (e: Exception) {
            val errorMessage = e.message ?: ErrorMessages.UNKNOWN_ERROR
            val errorResponse = CreateNameResponse(
                code = 400,
                message = errorMessage,
                data = null,
                resultMetadata = null
            )
            Result.failure(Exception(errorResponse.toString(), e))
        }
    }
}