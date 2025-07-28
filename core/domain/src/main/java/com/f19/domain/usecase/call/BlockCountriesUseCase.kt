package com.f19.domain.usecase.call

import com.f19.model.response.BlockCountriesResponse

interface BlockCountriesUseCase {
    suspend fun execute(countryCode: String): Result<BlockCountriesResponse>
} 