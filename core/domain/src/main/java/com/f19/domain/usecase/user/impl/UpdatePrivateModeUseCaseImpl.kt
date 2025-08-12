package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.UpdatePrivateModeUseCase
import com.f19.model.request.RelationshipRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.response.BaseResponse
import com.f19.model.response.UpdateAvatarResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.Result

class UpdatePrivateModeUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : UpdatePrivateModeUseCase {

    override suspend fun execute(request: Boolean): Result<UpdateAvatarResponse> {
        return try {
            val response = repo.updateUpdatePrivateMode(request)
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