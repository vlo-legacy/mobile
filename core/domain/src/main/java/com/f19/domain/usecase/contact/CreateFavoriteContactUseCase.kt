package com.f19.domain.usecase.contact

import com.f19.model.request.CreateContactRequest
import com.f19.model.response.CreateFavoriteContactResponse

interface CreateFavoriteContactUseCase {
    suspend fun execute(request: CreateContactRequest): Result<CreateFavoriteContactResponse>
} 