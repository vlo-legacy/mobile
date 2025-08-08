package com.f19.domain.usecase.contact.impl

import com.f19.domain.usecase.contact.GetPhoneReportCountUseCase
import com.f19.model.response.PhoneReportCountResponse
import com.f19.remote.repository.ContactVloRepository

class GetPhoneReportCountUseCaseImpl(
    private val contactVloRepository: ContactVloRepository
) : GetPhoneReportCountUseCase {
    override suspend fun execute(phone: String): Result<PhoneReportCountResponse> {
        return try {
            val res = contactVloRepository.getPhoneReportCount(phone)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}