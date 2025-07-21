package com.f19.domain.usecase.call.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.contact.GetFavoriteContactsUseCase
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.remote.call.CallRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class GetServerPublicKeyImpl @Inject constructor(
    private val repo: CallRepository
) : GetServerPublicKeyUseCase {
    override suspend fun execute(request: GetServerPublicKeyRequest): Result<GetServerPublicKeyResponse> {
        return try {
            val response = repo.getServerPublicKey(request)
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