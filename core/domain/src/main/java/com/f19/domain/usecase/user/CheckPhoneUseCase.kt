package com.f19.domain.usecase.user

import com.f19.model.request.CheckPhoneRequest
import com.f19.model.response.CheckPhoneResponse

interface CheckPhoneUseCase {
    suspend fun execute(request: CheckPhoneRequest): Result<CheckPhoneResponse>
}