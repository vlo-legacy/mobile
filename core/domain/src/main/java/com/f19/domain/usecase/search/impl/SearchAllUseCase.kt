package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.response.SearchAllDomainEntity
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchAllUseCase @Inject constructor(private val repository: SearchRepository) {
    suspend operator fun invoke(keySearch: String, pageSize: Int): Resource<SearchAllDomainEntity> =
        repository.searchAll(keySearch = keySearch, pageSize = pageSize)
}