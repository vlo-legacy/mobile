package com.f19.domain.usecase.contact

import com.f19.model.response.PhoneReportsResponse

interface GetPhoneReportsUseCase {
    suspend fun execute(phone: String, page: Int = 0, pageSize: Int = 10): Result<PhoneReportsResponse>
}