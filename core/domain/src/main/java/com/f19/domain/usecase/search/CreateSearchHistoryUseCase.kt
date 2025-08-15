package com.f19.domain.usecase.search

import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.response.CreateSearchHistoryResponse

interface CreateSearchHistoryUseCase {
    suspend fun execute(request: CreateSearchHistoryRequest): Result<CreateSearchHistoryResponse>
}
