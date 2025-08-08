package com.f19.domain.usecase.contact

import com.f19.model.response.PhoneReportMeResponse

interface GetMyPhoneReportUseCase {
    suspend fun execute(phone: String): Result<PhoneReportMeResponse>
}