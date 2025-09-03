package com.f19.remote.search

import com.f19.model.common.Resource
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
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.GetContactRequestResponse
import com.f19.model.response.ContactRequestActionResponse
import com.f19.model.response.GetContactHistoryRequestResponse
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.model.response.SearchAllDomainEntity
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPersonalTaxDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity

interface SearchRepository {
    suspend fun searchAll(
        keySearch: String,
        pageSize: Int,
    ): Resource<SearchAllDomainEntity>

    suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): Resource<SearchPhoneNumberDomainEntity>

    suspend fun searchBankAccounts(
        request: SearchBankAccountRequest,
    ): Resource<SearchBankAccountDomainEntity>

    suspend fun getSearchHistories(
        request: SearchHistoryRequest
    ): Resource<SearchHistoryResponse>

    suspend fun getProfileSearchHistories(
        request: SearchHistoryRequest
    ): Resource<SearchHistoryResponse>

    suspend fun getBankAccountSearchHistories(
        request: SearchHistoryRequest
    ): Resource<SearchHistoryResponse>

    suspend fun getPersonalTaxSearchHistories(
        request: SearchHistoryRequest
    ): Resource<SearchHistoryResponse>

    suspend fun getBusinessTaxSearchHistories(
        request: SearchHistoryRequest
    ): Resource<SearchHistoryResponse>

    suspend fun getHotlineSearchHistories(
        request: SearchHistoryRequest
    ): Resource<SearchHistoryResponse>

    suspend fun searchPersonalTax(
        request: SearchPersonalTaxRequest
    ): Resource<SearchPersonalTaxDomainEntity>

    suspend fun searchBusinessTax(
        request: SearchBusinessTaxRequest
    ): Resource<SearchBusinessTaxDomainEntity>

    suspend fun getPersonalTaxById(
        id: String
    ): PersonalTaxDetailResponse

    suspend fun getBusinessTaxById(
        id: String
    ): BusinessTaxDetailResponse

    suspend fun searchHotlines(
        request: SearchHotlineRequest
    ): Resource<SearchHotlineDomainEntity>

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