package com.f19.domain.usecase.user

import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse

interface RegisterUserUseCase {
    suspend fun execute(request: RegisterRequest): Result<RegisterResponse>
}