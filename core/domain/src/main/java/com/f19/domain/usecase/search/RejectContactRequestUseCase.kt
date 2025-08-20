package com.f19.domain.usecase.search

import com.f19.model.response.ContactRequestActionResponse

interface RejectContactRequestUseCase {
    suspend fun execute(requestId: String): Result<ContactRequestActionResponse>
}
