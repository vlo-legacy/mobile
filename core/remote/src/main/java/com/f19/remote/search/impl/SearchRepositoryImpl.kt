package com.f19.remote.search.impl

import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchHotlineRequest
import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchBankAccountResponse
import com.f19.model.response.SearchBusinessTaxResponse
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineResponse
import com.f19.model.response.SearchPersonalTaxResponse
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

    override suspend fun searchBankAccounts(
        request: SearchBankAccountRequest,
    ): SearchBankAccountResponse {
        return searchApi.searchBankAccounts(request.toQueryMap())
    }

    override suspend fun getSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse {
        return searchApi.getSearchHistories(request.toQueryMap())
    }

    override suspend fun searchPersonalTax(request: SearchPersonalTaxRequest): SearchPersonalTaxResponse {
        return searchApi.searchPersonalTax(request.toQueryMap())
    }

    override suspend fun searchBusinessTax(request: SearchBusinessTaxRequest): SearchBusinessTaxResponse {
        return searchApi.searchBusinessTax(request.toQueryMap())
    }

    override suspend fun getPersonalTaxById(id: String): SearchPersonalTaxResponse {
        return searchApi.getPersonalTaxById(id)
    }

    override suspend fun getBusinessTaxById(id: String): SearchBusinessTaxResponse {
        return searchApi.getBusinessTaxById(id)
    }

    override suspend fun searchHotlines(request: SearchHotlineRequest): SearchHotlineResponse {
        return searchApi.searchHotlines(request.toQueryMap())
    }
}