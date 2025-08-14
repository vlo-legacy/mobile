package com.f19.domain.usecase.search

import com.f19.model.response.SearchBusinessTaxResponse

interface GetBusinessTaxByIdUseCase {
    suspend fun execute(id: String): Result<SearchBusinessTaxResponse>
}
