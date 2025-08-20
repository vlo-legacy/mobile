package com.f19.domain.usecase.search

import com.f19.model.request.SearchHistoryRequest
import com.f19.model.response.SearchHistoryResponse

interface GetBankAccountSearchHistoriesUseCase {
    suspend fun execute(request: SearchHistoryRequest): Result<SearchHistoryResponse>
}
