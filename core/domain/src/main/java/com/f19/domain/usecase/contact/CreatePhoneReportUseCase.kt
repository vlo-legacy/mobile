package com.f19.domain.usecase.contact

import com.f19.model.request.CreatePhoneReportRequest
import com.f19.model.response.CreatePhoneReportResponse

interface CreatePhoneReportUseCase {
    suspend fun execute(
        phone: String,
        request: CreatePhoneReportRequest
    ): Result<CreatePhoneReportResponse>
} 