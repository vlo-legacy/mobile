package com.f19.domain.usecase.search.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.search.GetBusinessTaxSearchHistoriesUseCase
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.response.SearchHistoryResponse
import com.f19.remote.search.SearchRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject
import com.f19.model.response.BusinessTaxDetailResponse
import com.f19.model.response.TaxSearchHistoryResponse

class GetBusinessTaxSearchHistoriesUseCaseImpl @Inject constructor(
    private val repo: SearchRepository
) : GetBusinessTaxSearchHistoriesUseCase {

    override suspend fun execute(request: SearchHistoryRequest): Result<TaxSearchHistoryResponse> {
        return try {
            val response = repo.getBusinessTaxSearchHistories(request)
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
