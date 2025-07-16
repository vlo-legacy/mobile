package com.f19.domain.usecase.search

import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.response.SearchBankAccountResponse

interface SearchBankAccountUseCase {
    suspend fun execute(request: SearchBankAccountRequest): Result<SearchBankAccountResponse>
} 