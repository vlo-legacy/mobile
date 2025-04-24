package com.f19.domain.usecase.user.impl

import com.f19.domain.usecase.user.RegisterUserUseCase
import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class RegisterUserUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : RegisterUserUseCase {
    override suspend fun execute(request: RegisterRequest): Result<RegisterResponse> =
        runCatching { repo.register(request) }
}