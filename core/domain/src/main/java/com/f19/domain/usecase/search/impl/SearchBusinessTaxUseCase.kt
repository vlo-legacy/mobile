package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchBusinessTaxUseCase @Inject constructor(private val repository: SearchRepository) {
    suspend operator fun invoke(request: SearchBusinessTaxRequest): Resource<SearchBusinessTaxDomainEntity> =
        repository.searchBusinessTax(request)
} 