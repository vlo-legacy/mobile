package com.f19.remote.search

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

interface SearchRepository {
    suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): SearchPhoneNumberResponse

    suspend fun searchBankAccounts(
        request: SearchBankAccountRequest,
    ): SearchBankAccountResponse

    suspend fun getSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse

    suspend fun searchPersonalTax(
        request: SearchPersonalTaxRequest
    ): SearchPersonalTaxResponse

    suspend fun searchBusinessTax(
        request: SearchBusinessTaxRequest
    ): SearchBusinessTaxResponse

    suspend fun getPersonalTaxById(
        id: String
    ): SearchPersonalTaxResponse

    suspend fun getBusinessTaxById(
        id: String
    ): SearchBusinessTaxResponse

    suspend fun searchHotlines(
        request: SearchHotlineRequest
    ): SearchHotlineResponse
}