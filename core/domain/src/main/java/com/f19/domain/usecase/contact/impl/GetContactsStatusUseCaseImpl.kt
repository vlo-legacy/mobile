package com.f19.domain.usecase.contact.impl

import com.f19.model.response.GetContactsStatusResponse
import com.f19.domain.usecase.contact.GetContactsStatusUseCase
import com.f19.remote.repository.ContactVloRepository

class GetContactsStatusUseCaseImpl(
    private val contactVloRepository: ContactVloRepository
) : GetContactsStatusUseCase {
    
    override suspend fun execute(): Result<GetContactsStatusResponse> {
        return try {
            val response = contactVloRepository.getContactsStatus()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
