package com.f19.domain.usecase.search

import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.SearchPhoneNumberResponse

interface SearchPhoneUseCase {
    suspend fun execute(request: SearchPhoneNumberRequest): Result<SearchPhoneNumberResponse>
}