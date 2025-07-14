package com.f19.domain.usecase.call

import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetServerPublicKeyResponse

interface GetServerPublicKeyUseCase {
    suspend fun execute(request: GetServerPublicKeyRequest): Result<GetServerPublicKeyResponse>
}