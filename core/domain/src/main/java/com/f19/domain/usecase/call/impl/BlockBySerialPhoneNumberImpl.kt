package com.f19.domain.usecase.call.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.call.BlockBySerialPhoneNumberUseCase
import com.f19.model.SerialType
import com.f19.model.response.BlockBySerialPhoneNumberResponse
import com.f19.remote.call.CallRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class BlockBySerialPhoneNumberImpl @Inject constructor(
    private val repo: CallRepository
) : BlockBySerialPhoneNumberUseCase {
    
    override suspend fun execute(
        serialType: SerialType,
        phoneNumberValid: String
    ): Result<BlockBySerialPhoneNumberResponse> {
        return try {
            val response = repo.blockBySerialPhoneNumber(serialType, phoneNumberValid)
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