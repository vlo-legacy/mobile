package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.BlockSettingUseCase
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.SettingBlockResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.Result

class BlockSettingUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : BlockSettingUseCase {

    override suspend fun execute(): Result<SettingBlockResponse> {
        return try {
            val response = repo.getBlockSetting()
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