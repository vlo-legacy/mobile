package com.f19.domain.usecase.contact.impl

import com.f19.model.common.Resource
import com.f19.model.response.GetContactsStatusDomainEntity
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class GetContactsStatusUseCase @Inject constructor(
    private val contactVloRepository: ContactVloRepository
) {
    suspend fun execute(): Resource<GetContactsStatusDomainEntity> = contactVloRepository.getContactsStatus()
}