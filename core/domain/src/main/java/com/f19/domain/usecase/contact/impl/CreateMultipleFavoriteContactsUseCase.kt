package com.f19.domain.usecase.contact.impl

import com.f19.model.request.CreateContactRequest
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject


class CreateMultipleFavoriteContactsUseCase @Inject constructor(
    private val repo: ContactVloRepository
)  {
    suspend fun execute(requests: List<CreateContactRequest> ) = repo.createMultipleFavoriteContacts(requests)
} 