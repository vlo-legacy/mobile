package com.f19.domain.usecase.call

import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.ViewProfileResponse

interface ViewProfileUseCase {
    suspend fun execute(phoneNumber: String,view: Boolean): Result<ViewProfileResponse>
}