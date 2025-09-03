package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchPhoneUseCase @Inject constructor(private val repository: SearchRepository) {
    suspend operator fun invoke(request: SearchPhoneNumberRequest): Resource<SearchPhoneNumberDomainEntity> =
        repository.searchPhoneNumbers(request)
}