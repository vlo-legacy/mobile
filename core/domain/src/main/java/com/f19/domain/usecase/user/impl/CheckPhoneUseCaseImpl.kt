package com.f19.domain.usecase.user.impl

import com.f19.domain.usecase.user.CheckPhoneUseCase
import com.f19.domain.usecase.user.RegisterUserUseCase
import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.RegisterRequest
import com.f19.model.response.CheckPhoneResponse
import com.f19.model.response.RegisterResponse
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class CheckPhoneUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : CheckPhoneUseCase {
    override suspend fun execute(request: CheckPhoneRequest): Result<CheckPhoneResponse> =
        runCatching { repo.checkPhone(request) }
}