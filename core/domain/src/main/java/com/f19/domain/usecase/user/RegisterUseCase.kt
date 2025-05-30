package com.f19.domain.usecase.user

import com.f19.model.request.LoginRequest
import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse
import com.f19.model.response.VerifyOtpResponse

interface RegisterUseCase {
    suspend fun execute(request: LoginRequest): Result<VerifyOtpResponse>
}