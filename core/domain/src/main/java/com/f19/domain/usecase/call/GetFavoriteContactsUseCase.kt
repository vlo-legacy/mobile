package com.f19.domain.usecase.call

import com.f19.model.response.GetFavoriteContactsResponse


interface GetFavoriteContactsUseCase {
    suspend fun execute(): Result<GetFavoriteContactsResponse>
}