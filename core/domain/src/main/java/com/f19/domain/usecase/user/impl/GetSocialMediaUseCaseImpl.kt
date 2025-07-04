package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.BlockSettingUseCase
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.domain.usecase.user.GetProfileUseCase
import com.f19.domain.usecase.user.GetSocialMediaUseCase
import com.f19.domain.usecase.user.UpdateBlockSettingUseCase
import com.f19.domain.usecase.user.UpdateProfileUseCase
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.SettingBlockResponse
import com.f19.model.response.SocialMediaResponse
import com.f19.model.response.UserProfileResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.Result

class GetSocialMediaUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : GetSocialMediaUseCase {

    override suspend fun execute(): Result<SocialMediaResponse> {
        return try {
            val response = repo.getSocialMedia()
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