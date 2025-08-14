package com.f19.domain.usecase.search

import com.f19.model.request.SearchHotlineRequest
import com.f19.model.response.SearchHotlineResponse

interface SearchHotlineUseCase {
    suspend fun execute(request: SearchHotlineRequest): Result<SearchHotlineResponse>
}
