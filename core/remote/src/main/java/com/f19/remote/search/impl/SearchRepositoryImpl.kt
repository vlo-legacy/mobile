package com.f19.remote.search.impl

import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.SearchPhoneNumberResponse
import com.f19.network.api.SearchApi
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val searchApi: SearchApi
) : SearchRepository {
    override suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): SearchPhoneNumberResponse {
        return searchApi.searchPhoneNumbers(request.toQueryMap())
    }
}