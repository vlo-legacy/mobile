package com.f19.remote.search

import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchPhoneNumberResponse

interface SearchRepository {
    suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): SearchPhoneNumberResponse

    suspend fun getSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse
}