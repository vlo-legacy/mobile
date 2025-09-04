package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.request.SearchHotlineRequest
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchHotlineUseCase @Inject constructor(private val repository: SearchRepository) {
    suspend operator fun invoke(request: SearchHotlineRequest): Resource<SearchHotlineDomainEntity> =
        repository.searchHotlines(request)
}
