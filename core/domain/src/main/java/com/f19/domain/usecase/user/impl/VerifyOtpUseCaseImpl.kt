package com.f19.domain.usecase.user.impl

import com.f19.domain.usecase.user.RegisterUserUseCase
import com.f19.domain.usecase.user.VerifyOtpUseCase
import com.f19.model.request.LoginRequest
import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse
import com.f19.model.response.VerifyOtpResponse
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class VerifyOtpUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : VerifyOtpUseCase {
    override suspend fun execute(request: LoginRequest): Result<VerifyOtpResponse> =
        runCatching { repo.login(request) }
}