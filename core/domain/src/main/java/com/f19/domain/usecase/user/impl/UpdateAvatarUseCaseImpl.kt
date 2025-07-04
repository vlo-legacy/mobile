package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.UpdateAvatarUseCase
import com.f19.model.response.UpdateAvatarResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import java.io.File
import javax.inject.Inject

class UpdateAvatarUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : UpdateAvatarUseCase {

    override suspend fun execute(imageFile: File): Result<UpdateAvatarResponse> {
        return try {
            if (!imageFile.exists()) {
                throw Exception("File does not exist")
            }

            val response = repo.updateAvatar(imageFile)
            if (response.success) {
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
            val errorMessage = e.message ?: ErrorMessages.UNKNOWN_ERROR
            Result.failure(Exception(errorMessage, e))
        }
    }
}