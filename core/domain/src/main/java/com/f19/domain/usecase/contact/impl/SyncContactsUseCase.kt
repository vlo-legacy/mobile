package com.f19.domain.usecase.contact.impl

import com.f19.model.request.SyncContactsRequest
import com.f19.model.response.SyncContactsResponse
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class SyncContactsUseCase @Inject constructor(
    private val contactVloRepository: ContactVloRepository
)  {
    suspend fun execute(request: SyncContactsRequest) = contactVloRepository.syncContacts(request)
}
