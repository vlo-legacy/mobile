package com.f19.domain.usecase.user

import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameResponse

interface CreateNameUseCase {
    suspend fun execute(request: CreateNameRequest): Result<CreateNameResponse>
}