package com.f19.domain.usecase.contact.impl

import com.f19.domain.usecase.contact.GetPhoneReportsUseCase
import com.f19.model.response.PhoneReportsResponse
import com.f19.remote.repository.ContactVloRepository

class GetPhoneReportsUseCaseImpl(
    private val contactVloRepository: ContactVloRepository
) : GetPhoneReportsUseCase {
    override suspend fun execute(phone: String, page: Int, pageSize: Int): Result<PhoneReportsResponse> {
        return try {
            val res = contactVloRepository.getPhoneReports(phone, page, pageSize)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}