package com.f19.domain.usecase.contact.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.contact.CreateFavoriteContactUseCase
import com.f19.model.request.CreateContactRequest
import com.f19.model.response.CreateFavoriteContactResponse
import com.f19.remote.repository.ContactVloRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class CreateFavoriteContactImpl @Inject constructor(
    private val repo: ContactVloRepository
) : CreateFavoriteContactUseCase {
    override suspend fun execute(request: CreateContactRequest): Result<CreateFavoriteContactResponse> {
        return try {
            val response = repo.createFavoriteContact(request)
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