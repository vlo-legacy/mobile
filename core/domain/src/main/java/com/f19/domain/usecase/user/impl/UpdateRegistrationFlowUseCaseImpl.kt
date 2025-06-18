package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.UserSetting
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.SendOtpResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.Result

class UpdateRegistrationFlowUseCaseImpl @Inject constructor(
    private val repo: UserRepository,
    private val userSettingRepository: UserSettingLocalRepository
) : UpdateRegistrationFlowUseCase {

    override suspend fun execute(request: UpdateRegistrationFlowRequest): Result<SendOtpResponse> {
        return try {
            val response = repo.updateRegistrationFlow(request)
                val userSetting = UserSetting(
                    userId = "",
                    sessionToken = response.sessionToken
                )
            userSettingRepository.saveUserSetting(userSetting)
            Result.success(
                SendOtpResponse(
                    code = 200,
                    sessionToken = response.sessionToken // Giả sử response đã có sessionToken
                )
            )
        } catch (e: HttpException) {
            when (e.code()) {
                400 -> {
                    // Xử lý HTTP 400
                    val errorBody = e.response()?.errorBody()?.string() ?: "{}"
                    try {
                        val gson = Gson()
                        val type = object : TypeToken<Map<String, Any>>() {}.type
                        val jsonMap: Map<String, Any> = gson.fromJson(errorBody, type)

                        // Truy cập mảng "messages" từ "ui"
                        val ui = jsonMap["ui"] as? Map<*, *>
                        val messages = ui?.get("messages") as? List<Map<String, Any>>

                        val sendOtpResponse = if (!messages.isNullOrEmpty()) {
                            val firstMessage = messages.first()
                            SendOtpResponse(
                                code = 400,
                                id = firstMessage["id"] as? Double,
                                message = firstMessage["text"] as? String
                            )
                        } else {
                            SendOtpResponse(code = 400) // Trả về default với code 400
                        }
                        Result.success(sendOtpResponse)
                    } catch (parseException: Exception) {
                        // Nếu parse thất bại, trả về failure
                        val errorMessage = errorBody.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
                        Result.failure(ApiException(Status(e.code(), errorMessage)))
                    }
                }
                else -> {
                    // Các mã trạng thái khác
                    val errorBody = e.response()?.errorBody()?.string()
                    val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
                    Result.failure(ApiException(Status(e.code(), errorMessage)))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
}