package com.f19.domain.usecase.call.impl

import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.remote.call.CallRepository
import javax.inject.Inject

class GetServerPublicKeyUseCase @Inject constructor(private val repository: CallRepository) {
    suspend operator fun invoke(request: GetServerPublicKeyRequest) =
        repository.getServerPublicKey(request)
}