package com.f19.domain.usecase.search

import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.response.SearchPersonalTaxResponse

interface SearchPersonalTaxUseCase {
    suspend fun execute(request: SearchPersonalTaxRequest): Result<SearchPersonalTaxResponse>
} 