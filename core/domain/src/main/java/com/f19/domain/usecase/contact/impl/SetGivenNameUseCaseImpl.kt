package com.f19.domain.usecase.contact.impl

import com.f19.domain.usecase.contact.SetGivenNameUseCase
import com.f19.model.request.SetGivenNameRequest
import com.f19.model.response.SetGivenNameResponse
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class SetGivenNameUseCaseImpl @Inject constructor(
    private val contactVloRepository: ContactVloRepository
) : SetGivenNameUseCase {
    override suspend fun execute(request: SetGivenNameRequest): Result<SetGivenNameResponse> {
        return try {
            val response = contactVloRepository.setGivenName(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
} 