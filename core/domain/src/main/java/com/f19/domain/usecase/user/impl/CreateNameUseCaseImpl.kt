package com.f19.domain.usecase.user.impl

import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameResponse
import com.f19.remote.user.UserRepository
import javax.inject.Inject
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.VerifyOtpUseCase
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.UserSetting
import com.f19.model.request.LoginRequest
import com.f19.model.response.VerifyOtpResponse
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException
class CreateNameUseCaseImpl @Inject constructor(
    private val repo: UserRepository,
    private val userSettingRepository: UserSettingLocalRepository
) : CreateNameUseCase {
    override suspend fun execute(request: CreateNameRequest): Result<CreateNameResponse> {
        return try {
            val response = repo.createName(request)

            response.data?.let { data ->
                val userSetting = UserSetting(
                    userId = data.userId,
                    sessionToken = data.token
                )
                userSettingRepository.saveUserSetting(userSetting)
                userSettingRepository.getUserSetting().firstOrNull() // Nếu muốn kiểm tra
            }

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