package com.f19.domain.usecase.search.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.search.SearchBankAccountUseCase
import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.response.SearchBankAccountResponse
import com.f19.remote.search.SearchRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class SearchBankAccountUseCaseImpl @Inject constructor(
    private val repo: SearchRepository
) : SearchBankAccountUseCase {

    override suspend fun execute(request: SearchBankAccountRequest): Result<SearchBankAccountResponse> {
        return try {
            val response = repo.searchBankAccounts(request)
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