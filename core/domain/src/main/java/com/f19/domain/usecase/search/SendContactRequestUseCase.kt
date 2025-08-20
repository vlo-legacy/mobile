package com.f19.domain.usecase.search

import com.f19.model.response.ContactRequestActionResponse

interface SendContactRequestUseCase {
    suspend fun execute(targetId: String): Result<ContactRequestActionResponse>
}
