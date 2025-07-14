package com.f19.domain.usecase.user

import com.f19.model.response.CreateFlowResponse

interface CreateLoginFlowUseCase {
    suspend fun execute(): Result<CreateFlowResponse>
}