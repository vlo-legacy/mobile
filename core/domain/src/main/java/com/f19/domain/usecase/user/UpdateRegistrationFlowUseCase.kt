package com.f19.domain.usecase.user

import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.CreateFlowResponse
import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SubmitLoginResponse

interface UpdateRegistrationFlowUseCase {
    suspend fun execute(request: UpdateRegistrationFlowRequest): Result<SendOtpResponse>
}