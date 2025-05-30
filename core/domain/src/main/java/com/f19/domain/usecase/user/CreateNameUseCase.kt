package com.f19.domain.usecase.user

import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.RegisterRequest
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.RegisterResponse
import com.f19.model.response.VerifyOtpResponse

interface CreateNameUseCase {
    suspend fun execute(request: CreateNameRequest): Result<CreateNameResponse>
}