package com.f19.domain.usecase.contact.impl

import com.f19.model.common.Resource
import com.f19.model.response.PhoneReportsDomainEntity
import com.f19.model.response.PhoneReportsResponse
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class GetPhoneReportsUseCase @Inject constructor(
    private val contactVloRepository: ContactVloRepository
)  {
    suspend fun execute(phone: String, page: Int, pageSize: Int): Resource<PhoneReportsDomainEntity>  =
        contactVloRepository.getPhoneReports(phone, page, pageSize)
}