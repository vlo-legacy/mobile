package com.f19.domain.usecase.search

import com.f19.model.request.SearchHistoryRequest
import com.f19.model.response.SearchPersonalTaxResponse
import com.f19.model.response.TaxSearchHistoryResponse

interface GetPersonalTaxSearchHistoriesUseCase {
    suspend fun execute(request: SearchHistoryRequest): Result<TaxSearchHistoryResponse>
}
