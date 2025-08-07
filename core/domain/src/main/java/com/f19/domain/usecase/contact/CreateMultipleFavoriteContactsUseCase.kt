package com.f19.domain.usecase.contact

import com.f19.model.request.CreateContactRequest
import com.f19.model.response.CreateMultipleFavoriteContactsResponse

interface CreateMultipleFavoriteContactsUseCase {
    suspend fun execute(requests: List<CreateContactRequest>): Result<CreateMultipleFavoriteContactsResponse>
} 