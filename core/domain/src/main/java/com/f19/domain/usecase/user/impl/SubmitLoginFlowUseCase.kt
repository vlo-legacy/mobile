package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.UserSetting
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.response.SendOtpDomainEntity
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.toDomainEntity
import com.f19.remote.user.UserRepository
import com.google.gson.Gson
import retrofit2.HttpException
import javax.inject.Inject

class SubmitLoginFlowUseCase @Inject constructor(
    private val repo: UserRepository,
    private val userSettingRepository: UserSettingLocalRepository
) {
    suspend fun execute(request: SubmitLoginRequest): Result<SendOtpDomainEntity> {
        return try {
            val response = repo.submitLoginFlow(request)
            val userSetting = UserSetting(
                userId = response.session.identity.id,
                sessionToken = response.sessionToken,
                phoneNumber = request.identifier)

            userSettingRepository.saveUserSetting(userSetting)

            Result.success(response)
        } catch (e: HttpException) {
            when (e.code()) {
                400 -> {
                    try {
                        val errorBody = e.response()?.errorBody()?.string()
                        val gson = Gson()
                        val response = gson.fromJson(errorBody, SendOtpResponse::class.java)
                        val domainEntity = response.toDomainEntity()
                        Result.success(domainEntity)
                    } catch (parseException: Exception) {
                        Result.failure(Exception("Error parsing 400 response", parseException))
                    }
                }
                else -> {
                    Result.failure(Exception("HTTP ${e.code()}: ${e.message()}", e))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
}