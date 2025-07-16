package com.f19.remote.search

import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.SearchPhoneNumberResponse

interface SearchRepository {
    suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): SearchPhoneNumberResponse
}