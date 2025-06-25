package com.f19.domain.usecase.call.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.call.GetFavoriteContactsUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.model.response.GetCountryResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.remote.call.CallRepository
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class GetFavoriteContactsImpl @Inject constructor(
    private val repo: CallRepository
) : GetFavoriteContactsUseCase {
    override suspend fun execute(): Result<GetFavoriteContactsResponse> {
        return try {
            val response = repo.getFavoriteContacts()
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