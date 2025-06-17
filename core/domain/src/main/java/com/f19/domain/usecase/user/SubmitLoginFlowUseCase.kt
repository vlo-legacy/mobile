package com.f19.domain.usecase.user

import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.SubmitLoginResponse

interface SubmitLoginFlowUseCase {
    suspend fun execute(request: SubmitLoginRequest,): Result<SubmitLoginResponse>
}