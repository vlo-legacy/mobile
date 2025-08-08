package com.f19.domain.usecase.contact.impl

import com.f19.model.request.CreatePhoneReportRequest
import com.f19.model.response.CreatePhoneReportResponse
import com.f19.domain.usecase.contact.CreatePhoneReportUseCase
import com.f19.remote.repository.ContactVloRepository

class CreatePhoneReportUseCaseImpl(
    private val contactVloRepository: ContactVloRepository
) : CreatePhoneReportUseCase {
    
    override suspend fun execute(
        phone: String,
        request: CreatePhoneReportRequest
    ): Result<CreatePhoneReportResponse> {
        return try {
            val response = contactVloRepository.createPhoneReport(phone, request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
} 