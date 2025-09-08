package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.response.SearchHistoryResponse
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class GetSearchHistoriesUseCase @Inject constructor(
    private val repo: SearchRepository,
) {

    suspend fun execute(request: SearchHistoryRequest): Resource<SearchHistoryResponse> =
        repo.getSearchHistories(request)
}