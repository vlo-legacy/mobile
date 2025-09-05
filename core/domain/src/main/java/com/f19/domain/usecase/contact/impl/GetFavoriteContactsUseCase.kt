package com.f19.domain.usecase.contact.impl

import com.f19.model.common.Resource
import com.f19.model.response.GetFavoriteContactsDomainEntity
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class GetFavoriteContactsUseCase @Inject constructor(
    private val repo: ContactVloRepository
)  {
    suspend fun execute(): Resource<GetFavoriteContactsDomainEntity> = repo.getFavoriteContacts()
}