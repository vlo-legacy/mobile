package com.f19.domain.usecase.user.impl

import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameResponse
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class CreateNameUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : CreateNameUseCase {
    override suspend fun execute(request: CreateNameRequest): Result<CreateNameResponse> =
        runCatching { repo.createName(request) }

}