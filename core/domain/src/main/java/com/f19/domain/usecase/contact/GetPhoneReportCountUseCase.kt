package com.f19.domain.usecase.contact

import com.f19.model.response.PhoneReportCountResponse

interface GetPhoneReportCountUseCase {
    suspend fun execute(phone: String): Result<PhoneReportCountResponse>
}