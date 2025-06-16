package com.f19.domain.usecase.user

import com.f19.model.response.GetCountryResponse

interface GetCountryUseCase {
    suspend fun execute(): Result<GetCountryResponse>
}