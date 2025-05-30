package com.f19.domain.usecase.user.impl

import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.domain.usecase.user.RegisterUseCase
import com.f19.domain.usecase.user.VerifyOtpUseCase
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.LoginRequest
import com.f19.model.request.RegisterRequest
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.RegisterResponse
import com.f19.model.response.VerifyOtpResponse
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class CreateNameUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : CreateNameUseCase {
    override suspend fun execute(request: CreateNameRequest): Result<CreateNameResponse> =
        runCatching { repo.createName(request) }

}