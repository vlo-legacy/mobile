package com.f19.remote.search.impl

import com.f19.model.request.CancelContactRequestRequest
import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.request.SendContactRequestRequest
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
import com.f19.network.api.SearchApi
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val searchApi: SearchApi
) : SearchRepository {
    override suspend fun searchAll(keySearch: String, pageSize: Int): SearchAllResponse =
        searchApi.searchAll(keySearch, pageSize)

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

    override suspend fun getProfileSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse {
        return searchApi.getProfileSearchHistories(request.toQueryMap())
    }

    override suspend fun getBankAccountSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse {
        return searchApi.getBankAccountSearchHistories(request.toQueryMap())
    }

    override suspend fun getPersonalTaxSearchHistories(
        request: SearchHistoryRequest
    ): TaxSearchHistoryResponse {
        return searchApi.getPersonalTaxSearchHistories(request.toQueryMap())
    }

    override suspend fun getBusinessTaxSearchHistories(
        request: SearchHistoryRequest
    ): TaxSearchHistoryResponse {
        return searchApi.getBusinessTaxSearchHistories(request.toQueryMap())
    }

    override suspend fun getHotlineSearchHistories(
        request: SearchHistoryRequest
    ): SearchHistoryResponse {
        return searchApi.getHotlineSearchHistories(request.toQueryMap())
    }

    override suspend fun searchPersonalTax(request: SearchPersonalTaxRequest): SearchPersonalTaxResponse {
        return searchApi.searchPersonalTax(request.toQueryMap())
    }

    override suspend fun searchBusinessTax(request: SearchBusinessTaxRequest): SearchBusinessTaxResponse {
        return searchApi.searchBusinessTax(request.toQueryMap())
    }

    override suspend fun getPersonalTaxById(id: String): PersonalTaxDetailResponse {
        return searchApi.getPersonalTaxById(id)
    }

    override suspend fun getBusinessTaxById(id: String): BusinessTaxDetailResponse {
        return searchApi.getBusinessTaxById(id)
    }

    override suspend fun searchHotlines(request: SearchHotlineRequest): SearchHotlineResponse {
        return searchApi.searchHotlines(request.toQueryMap())
    }

    override suspend fun createSearchHistory(request: CreateSearchHistoryRequest): CreateSearchHistoryResponse {
        return searchApi.createSearchHistory(request)
    }

    override suspend fun getContactRequest(page: Int, size: Int): GetContactRequestResponse {
        return searchApi.getContactRequest(page, size)
    }

    override suspend fun getContactHistoryRequest(
        page: Int,
        size: Int
    ): GetContactHistoryRequestResponse {
        return searchApi.getContactHistoryRequest(page, size)
    }

    override suspend fun sendContactRequest(targetId: String): ContactRequestActionResponse {
        val request = SendContactRequestRequest(targetId = targetId)
        return searchApi.sendContactRequest(request)
    }

    override suspend fun cancelContactRequest(targetId: String): ContactRequestActionResponse {
        val request = CancelContactRequestRequest(targetId = targetId)
        return searchApi.cancelContactRequest(request)
    }

    override suspend fun rejectContactRequest(requestId: String): ContactRequestActionResponse {
        return searchApi.rejectContactRequest(requestId)
    }

    override suspend fun acceptContactRequest(requestId: String): ContactRequestActionResponse {
        return searchApi.acceptContactRequest(requestId)
    }

    override suspend fun getProfilesBasicInfo(phoneNumbers: List<String>): GetProfilesBasicInfoResponse {
        return searchApi.getProfilesBasicInfo(phoneNumbers)
    }

    override suspend fun deleteAllSearchHistories() = searchApi.deleteAllSearchHistories()
}