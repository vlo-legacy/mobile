package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.user.CreateLoginFlowUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.Result

class UpdateRegistrationFlowUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : UpdateRegistrationFlowUseCase {

    override suspend fun execute(request: UpdateRegistrationFlowRequest): Result<SendOtpResponse> {
        return try {
            val response = repo.updateRegistrationFlow(request)
            Result.success(response)
        } catch (e: HttpException) {
            if (e.code() == 400) {
                // Parse response body cho status 400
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
                            id = firstMessage["id"] as? Double,
                            message = firstMessage["text"] as? String
                        )
                    } else {
                        SendOtpResponse() // Trả về default nếu không có messages
                    }
                    Result.success(sendOtpResponse)
                } catch (parseException: Exception) {
                    // Nếu parse thất bại, trả về failure
                    val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
                    Result.failure(ApiException(Status(e.code(), errorMessage)))
                }
            } else {
                // Các status khác
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
                Result.failure(ApiException(Status(e.code(), errorMessage)))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
}