package com.f19.domain.usecase.contact

import com.f19.model.request.SetGivenNameRequest
import com.f19.model.response.SetGivenNameResponse

interface SetGivenNameUseCase {
    suspend fun execute(request: SetGivenNameRequest): Result<SetGivenNameResponse>
} 