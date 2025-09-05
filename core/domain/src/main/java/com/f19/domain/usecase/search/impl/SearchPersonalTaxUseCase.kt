package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.response.SearchPersonalTaxDomainEntity
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchPersonalTaxUseCase @Inject constructor(private val repository: SearchRepository) {
    suspend operator fun invoke(request: SearchPersonalTaxRequest): Resource<SearchPersonalTaxDomainEntity> =
        repository.searchPersonalTax(request)
} 