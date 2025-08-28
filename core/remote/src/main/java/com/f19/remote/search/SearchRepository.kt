package com.f19.remote.search

import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchHotlineRequest
import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.BusinessTaxDetailResponse
import com.f19.model.response.CreateSearchHistoryResponse
import com.f19.model.response.PersonalTaxDetailResponse
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchBankAccountResponse
import com.f19.model.response.SearchBusinessTaxResponse
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineResponse
import com.f19.model.response.SearchPersonalTaxResponse
import com.f19.model.response.GetContactRequestResponse
import com.f19.model.response.ContactRequestActionResponse
import com.f19.model.response.GetContactHistoryRequestResponse
import com.f19.model.response.SearchPhoneNumberResponse
import com.f19.model.response.TaxSearchHistoryResponse
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.model.response.SearchAllResponse

interface SearchRepository {
    suspend fun searchAll(
        keySearch: String,
        pageSize: Int,
    ): SearchAllResponse

    suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): SearchPhoneNumberResponse

    suspend fun searchBankAccounts(
        request: SearchBankAccountRequest,
    ): SearchBankAccountResponse

    suspend fun getSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse

    suspend fun getProfileSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse

    suspend fun getBankAccountSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse

    suspend fun getPersonalTaxSearchHistories(
        request: SearchHistoryRequest
    ): TaxSearchHistoryResponse

    suspend fun getBusinessTaxSearchHistories(
        request: SearchHistoryRequest
    ): TaxSearchHistoryResponse

    suspend fun getHotlineSearchHistories(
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
    ): PersonalTaxDetailResponse

    suspend fun getBusinessTaxById(
        id: String
    ): BusinessTaxDetailResponse

    suspend fun searchHotlines(
        request: SearchHotlineRequest
    ): SearchHotlineResponse

    suspend fun createSearchHistory(
        request: CreateSearchHistoryRequest
    ): CreateSearchHistoryResponse

    suspend fun getContactRequest(
        page: Int,
        size: Int
    ): GetContactRequestResponse

    suspend fun getContactHistoryRequest(
        page: Int,
        size: Int
    ): GetContactHistoryRequestResponse

    suspend fun sendContactRequest(targetId: String): ContactRequestActionResponse

    suspend fun cancelContactRequest(targetId: String): ContactRequestActionResponse

    suspend fun rejectContactRequest(requestId: String): ContactRequestActionResponse

    suspend fun acceptContactRequest(requestId: String): ContactRequestActionResponse

    suspend fun getProfilesBasicInfo(phoneNumbers: List<String>): GetProfilesBasicInfoResponse

    suspend fun deleteAllSearchHistories()
}