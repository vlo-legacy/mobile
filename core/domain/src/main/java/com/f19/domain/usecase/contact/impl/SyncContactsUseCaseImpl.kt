package com.f19.domain.usecase.contact.impl

import com.f19.model.request.SyncContactsRequest
import com.f19.model.response.SyncContactsResponse
import com.f19.domain.usecase.contact.SyncContactsUseCase
import com.f19.remote.repository.ContactVloRepository

class SyncContactsUseCaseImpl(
    private val contactVloRepository: ContactVloRepository
) : SyncContactsUseCase {
    
    override suspend fun execute(request: SyncContactsRequest): Result<SyncContactsResponse> {
        return try {
            val response = contactVloRepository.syncContacts(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
