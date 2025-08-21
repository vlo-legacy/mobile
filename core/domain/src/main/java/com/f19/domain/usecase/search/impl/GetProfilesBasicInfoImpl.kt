package com.f19.domain.usecase.search.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.search.GetProfilesBasicInfoUseCase
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.remote.search.SearchRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class GetProfilesBasicInfoImpl @Inject constructor(
    private val searchRepository: SearchRepository
) : GetProfilesBasicInfoUseCase {
    
    override suspend fun execute(phoneNumbers: List<String>): Result<GetProfilesBasicInfoResponse> {
        return try {
            // Validate input
            if (phoneNumbers.isEmpty()) {
                return Result.failure(IllegalArgumentException("Phone numbers list cannot be empty"))
            }
            
            if (phoneNumbers.size > 100) {
                return Result.failure(IllegalArgumentException("Phone numbers list cannot exceed 100 items"))
            }
            
            // Call API
            val response = searchRepository.getProfilesBasicInfo(phoneNumbers)
            
            // Validate response
            if (response.success && response.code == 200) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message ?: ErrorMessages.UNKNOWN_ERROR))
            }
            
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
