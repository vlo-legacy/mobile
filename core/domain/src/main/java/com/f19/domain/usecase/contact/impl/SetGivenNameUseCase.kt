package com.f19.domain.usecase.contact.impl

import com.f19.model.request.SetGivenNameRequest
import com.f19.model.response.SetGivenNameResponse
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class SetGivenNameUseCase @Inject constructor(
    private val contactVloRepository: ContactVloRepository
)  {
     suspend fun execute(request: SetGivenNameRequest) = contactVloRepository.setGivenName(request)
} 