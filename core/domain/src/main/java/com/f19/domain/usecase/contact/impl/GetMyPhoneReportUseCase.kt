package com.f19.domain.usecase.contact.impl

import com.f19.model.common.Resource
import com.f19.model.response.PhoneReportMeDomainEntity
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class GetMyPhoneReportUseCase @Inject constructor(
    private val contactVloRepository: ContactVloRepository
)  {
    suspend fun execute(phone: String): Resource<PhoneReportMeDomainEntity> = contactVloRepository.getMyPhoneReport(phone)
}