package com.f19.domain.usecase.contact.impl

import com.f19.model.request.CreatePhoneReportRequest
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class CreatePhoneReportUseCase @Inject constructor(
    private val contactVloRepository: ContactVloRepository
)  {
    suspend fun execute(
        phone: String,
        request: CreatePhoneReportRequest
    )= contactVloRepository.createPhoneReport(phone, request)
} 