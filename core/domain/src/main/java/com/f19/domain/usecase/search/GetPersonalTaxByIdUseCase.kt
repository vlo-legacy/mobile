package com.f19.domain.usecase.search

import com.f19.model.response.SearchPersonalTaxResponse

interface GetPersonalTaxByIdUseCase {
    suspend fun execute(id: String): Result<SearchPersonalTaxResponse>
}
