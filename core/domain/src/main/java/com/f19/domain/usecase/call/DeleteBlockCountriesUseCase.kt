package com.f19.domain.usecase.call

import com.f19.model.response.DeleteBlockCountriesResponse

interface DeleteBlockCountriesUseCase {
    suspend fun execute(countryCode: String): Result<DeleteBlockCountriesResponse>
}
