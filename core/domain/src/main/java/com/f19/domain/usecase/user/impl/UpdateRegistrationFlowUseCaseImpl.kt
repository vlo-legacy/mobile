package com.f19.domain.usecase.user.impl

import android.util.Log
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
            // Lưu UserSetting
            val userSetting = UserSetting(
                userId = response.session?.identity?.id ?: "",
                sessionToken = response.sessionToken,
                phoneNumber = request.phoneNumber // Lưu số điện thoại từ request
            )
            Log.d("UpdateRegistrationFlow", "Saving UserSetting: $userSetting")
            userSettingRepository.saveUserSetting(userSetting)

            // Trả về SendOtpResponse
            Result.success(
                SendOtpResponse(
                    code = 200,
                    sessionToken = response.sessionToken,
                    idCreate = response.session?.identity?.id
                )
            )
        } catch (e: HttpException) {
            when (e.code()) {
                400 -> {
                    val errorBody = e.response()?.errorBody()?.string() ?: "{}"
                    try {
                        val gson = Gson()
                        val type = object : TypeToken<Map<String, Any>>() {}.type
                        val jsonMap: Map<String, Any> = gson.fromJson(errorBody, type)

                        // Truy cập mảng "messages" từ "ui"
                        val ui = jsonMap["ui"] as? Map<*, *>
                        var messages = ui?.get("messages") as? List<Map<String, Any>>

                        // Nếu messages null hoặc rỗng, lấy từ "nodes"
                        if (messages.isNullOrEmpty()) {
                            messages = (ui?.get("nodes") as? List<Map<*, *>>)?.firstOrNull { node ->
                                val nodeMessages = node["messages"] as? List<Map<String, Any>>
                                nodeMessages?.isNotEmpty() ?: false
                            }?.get("messages") as? List<Map<String, Any>>
                        }
                        // Truy cập "identity.id"
                        val identity = jsonMap["identity"] as? Map<*, *>
                        val idCreate = identity?.get("id") as? String

                        val sendOtpResponse = if (!messages.isNullOrEmpty()) {
                            val firstMessage = messages.first()
                            val id = firstMessage["id"] as? Double
                            val code = if (id == 400135.0) 200 else 400
                            SendOtpResponse(
                                code = code,
                                id = firstMessage["id"] as? Double,
                                message = firstMessage["text"] as? String,
                                idCreate = idCreate
                            )
                        } else {
                            SendOtpResponse(
                                code = 400,
                                idCreate = idCreate
                            )
                        }
                        Result.success(sendOtpResponse)
                    } catch (parseException: Exception) {
                        val errorMessage = errorBody.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
                        Result.failure(ApiException(Status(e.code(), errorMessage)))
                    }
                }
                else -> {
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