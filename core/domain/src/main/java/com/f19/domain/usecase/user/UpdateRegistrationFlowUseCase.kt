package com.f19.domain.usecase.user

import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.SendOtpResponse

interface UpdateRegistrationFlowUseCase {
    suspend fun execute(request: UpdateRegistrationFlowRequest): Result<SendOtpResponse>
}