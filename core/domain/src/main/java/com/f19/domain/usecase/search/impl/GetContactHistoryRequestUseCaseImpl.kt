package com.f19.domain.usecase.search.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.search.GetContactHistoryRequestUseCase
import com.f19.domain.usecase.search.GetContactRequestUseCase
import com.f19.model.response.GetContactHistoryRequestResponse
import com.f19.model.response.GetContactRequestResponse
import com.f19.remote.search.SearchRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class GetContactHistoryRequestUseCaseImpl @Inject constructor(
    private val repo: SearchRepository
) : GetContactHistoryRequestUseCase {
    
    override suspend fun execute(page: Int, size: Int): Result<GetContactHistoryRequestResponse> {
        return try {
            val response = repo.getContactHistoryRequest(page, size)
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
