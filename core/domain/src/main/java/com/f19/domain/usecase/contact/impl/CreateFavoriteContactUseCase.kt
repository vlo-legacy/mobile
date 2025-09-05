package com.f19.domain.usecase.contact.impl

import com.f19.model.common.Resource
import com.f19.model.request.CreateContactRequest
import com.f19.model.response.CreateFavoriteContactDomainEntity
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class CreateFavoriteContactUseCase @Inject constructor(
    private val repo: ContactVloRepository
)  {
    suspend fun execute(request: CreateContactRequest): Resource<CreateFavoriteContactDomainEntity> = repo.createFavoriteContact(request)
} 