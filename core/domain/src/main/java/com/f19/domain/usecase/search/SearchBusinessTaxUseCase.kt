package com.f19.domain.usecase.search

import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.response.SearchBusinessTaxResponse

interface SearchBusinessTaxUseCase {
    suspend fun execute(request: SearchBusinessTaxRequest): Result<SearchBusinessTaxResponse>
} 