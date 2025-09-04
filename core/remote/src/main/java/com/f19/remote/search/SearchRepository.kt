package com.f19.remote.search

import com.f19.model.common.Resource
import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchHotlineRequest
import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.GetContactHistoryRequestDomainEntity
import com.f19.model.response.GetContactRequestDomainEntity
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SearchAllDomainEntity
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.model.response.SearchHistoryResponse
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
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse>

    suspend fun getProfileSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse>

    suspend fun getBankAccountSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse>

    suspend fun getPersonalTaxSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse>

    suspend fun getBusinessTaxSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse>

    suspend fun getHotlineSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse>

    suspend fun searchPersonalTax(
        request: SearchPersonalTaxRequest,
    ): Resource<SearchPersonalTaxDomainEntity>

    suspend fun searchBusinessTax(
        request: SearchBusinessTaxRequest,
    ): Resource<SearchBusinessTaxDomainEntity>

    suspend fun getPersonalTaxById(
        id: String,
    ): Resource<PersonalTaxInfoDomainEntity>

    suspend fun getBusinessTaxById(
        id: String,
    ): Resource<BusinessTaxInfoDomainEntity>

    suspend fun searchHotlines(
        request: SearchHotlineRequest,
    ): Resource<SearchHotlineDomainEntity>

    suspend fun createSearchHistory(
        request: CreateSearchHistoryRequest,
    ): Resource<Unit>

    suspend fun getContactRequest(
        page: Int,
        size: Int,
    ): Resource<GetContactRequestDomainEntity>

    suspend fun getContactHistoryRequest(
        page: Int,
        size: Int,
    ): Resource<GetContactHistoryRequestDomainEntity>

    suspend fun sendContactRequest(targetId: String): Resource<Unit>

    suspend fun cancelContactRequest(targetId: String): Resource<Unit>

    suspend fun rejectContactRequest(requestId: String): Resource<Unit>

    suspend fun acceptContactRequest(requestId: String): Resource<Unit>

    suspend fun getProfilesBasicInfo(phoneNumbers: List<String>): Resource<GetProfilesBasicInfoResponse>

    suspend fun deleteAllSearchHistories(): Resource<Unit>
}