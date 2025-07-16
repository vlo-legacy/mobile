package com.f19.domain.usecase.search.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.search.SearchPersonalTaxUseCase
import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.response.SearchPersonalTaxResponse
import com.f19.remote.search.SearchRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class SearchPersonalTaxUseCaseImpl @Inject constructor(
    private val repo: SearchRepository
) : SearchPersonalTaxUseCase {

    override suspend fun execute(request: SearchPersonalTaxRequest): Result<SearchPersonalTaxResponse> {
        return try {
            val response = repo.searchPersonalTax(request)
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