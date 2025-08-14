package com.f19.domain.usecase.contact.impl

import com.f19.domain.usecase.contact.GetMyPhoneReportUseCase
import com.f19.model.response.PhoneReportMeResponse
import com.f19.remote.repository.ContactVloRepository

class GetMyPhoneReportUseCaseImpl(
    private val contactVloRepository: ContactVloRepository
) : GetMyPhoneReportUseCase {
    override suspend fun execute(phone: String): Result<PhoneReportMeResponse> {
        return try {
            val res = contactVloRepository.getMyPhoneReport(phone)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}