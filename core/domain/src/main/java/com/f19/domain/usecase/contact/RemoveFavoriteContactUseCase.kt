package com.f19.domain.usecase.contact

import com.f19.model.response.RemoveFavoriteContactResponse

interface RemoveFavoriteContactUseCase {
    suspend fun execute(phone: String): Result<RemoveFavoriteContactResponse>
} 