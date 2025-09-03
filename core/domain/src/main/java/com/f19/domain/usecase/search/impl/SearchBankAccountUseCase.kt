package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchBankAccountUseCase @Inject constructor(private val repository: SearchRepository) {
    suspend operator fun invoke(request: SearchBankAccountRequest): Resource<SearchBankAccountDomainEntity> =
        repository.searchBankAccounts(request)
} 