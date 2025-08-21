package com.f19.domain.usecase.call.impl


import android.util.Log
import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.call.UpdateCallLogFromProfileUseCase
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.local.mapper.ProfileMapper.toProfileEntity
import com.f19.local.repository.ProfileLocalRepository
import com.f19.model.response.ViewProfileResponse
import com.f19.remote.call.CallRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject


class ViewProfileImpl @Inject constructor(
    private val repo: CallRepository,
    private val profileLocalRepository: ProfileLocalRepository,
    private val updateCallLogFromProfileUseCase: UpdateCallLogFromProfileUseCase
) : ViewProfileUseCase {
    override suspend fun execute(phoneNumber: String,view: Boolean): Result<ViewProfileResponse> {
        return try {
            Log.d("ViewProfileImpl", "Starting API call for $phoneNumber")
            val response = repo.viewProfile(phoneNumber,view)
            Log.d("ViewProfileImpl", "API call completed for $phoneNumber - returning response immediately")
            
            // KHÔNG thực hiện database operations ở đây để API response nhanh hơn
            // Database operations sẽ được thực hiện trong ProfileHelper sau khi loading state đã tắt
            
            Result.success(response)
        } catch (e: HttpException) {
            Log.e("ViewProfileImpl", "HTTP exception for $phoneNumber: ${e.message}")
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            Log.e("ViewProfileImpl", "General exception for $phoneNumber: ${e.message}")
            Result.failure(Exception(e.message ?:ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
}