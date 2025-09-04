package com.f19.domain.usecase.search.impl

import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class CreateSearchHistoryUseCase @Inject constructor(
    private val repo: SearchRepository,
) {
    suspend fun execute(request: CreateSearchHistoryRequest) = repo.createSearchHistory(request)
}
