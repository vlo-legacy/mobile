package com.f19.remote.search.impl

import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.CancelContactRequestRequest
import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchHotlineRequest
import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.request.SendContactRequestRequest
import com.f19.model.response.BusinessTaxDetailResponse
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.model.response.PersonalTaxDetailResponse
import com.f19.model.response.SearchAllDomainEntity
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPersonalTaxDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.SearchApi
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val searchApi: SearchApi,
) : SearchRepository {
    override suspend fun searchAll(keySearch: String, pageSize: Int): Resource<SearchAllDomainEntity> =
        searchApi.searchAll(keySearch, pageSize).map { it.toDomainEntity() }

    override suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): Resource<SearchPhoneNumberDomainEntity> {
        return searchApi.searchPhoneNumbers(request.toQueryMap()).map { it.toDomainEntity() }
    }

    override suspend fun searchBankAccounts(
        request: SearchBankAccountRequest,
    ): Resource<SearchBankAccountDomainEntity> {
        return searchApi.searchBankAccounts(request.toQueryMap()).map { it.toDomainEntity() }
    }

    override suspend fun getSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchApi.getSearchHistories(request.toQueryMap())
    }

    override suspend fun getProfileSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchApi.getProfileSearchHistories(request.toQueryMap())
    }

    override suspend fun getBankAccountSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchApi.getBankAccountSearchHistories(request.toQueryMap())
    }

    override suspend fun getPersonalTaxSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchApi.getPersonalTaxSearchHistories(request.toQueryMap())
    }

    override suspend fun getBusinessTaxSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchApi.getBusinessTaxSearchHistories(request.toQueryMap())
    }

    override suspend fun getHotlineSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchApi.getHotlineSearchHistories(request.toQueryMap())
    }

    override suspend fun searchPersonalTax(request: SearchPersonalTaxRequest): Resource<SearchPersonalTaxDomainEntity> {
        return searchApi.searchPersonalTax(request.toQueryMap()).map { it.toDomainEntity() }
    }

    override suspend fun searchBusinessTax(request: SearchBusinessTaxRequest): Resource<SearchBusinessTaxDomainEntity> {
        return searchApi.searchBusinessTax(request.toQueryMap()).map { it.toDomainEntity() }
    }

    override suspend fun getPersonalTaxById(id: String): PersonalTaxDetailResponse {
        return searchApi.getPersonalTaxById(id)
    }

    override suspend fun getBusinessTaxById(id: String): BusinessTaxDetailResponse {
        return searchApi.getBusinessTaxById(id)
    }

    override suspend fun searchHotlines(request: SearchHotlineRequest): Resource<SearchHotlineDomainEntity> {
        return searchApi.searchHotlines(request.toQueryMap()).map { it.toDomainEntity() }
    }

    override suspend fun createSearchHistory(request: CreateSearchHistoryRequest): Resource<Unit> {
        return searchApi.createSearchHistory(request)
    }

    override suspend fun getContactRequest(page: Int, size: Int) =
        searchApi.getContactRequest(page, size).map { it.toDomainEntity() }

    override suspend fun getContactHistoryRequest(
        page: Int,
        size: Int,
    ) = searchApi.getContactHistoryRequest(page, size).map { it.toDomainEntity() }

    override suspend fun sendContactRequest(targetId: String) = searchApi.sendContactRequest(SendContactRequestRequest(targetId = targetId))

    override suspend fun cancelContactRequest(targetId: String) = searchApi.cancelContactRequest(CancelContactRequestRequest(targetId = targetId))

    override suspend fun rejectContactRequest(requestId: String) = searchApi.rejectContactRequest(requestId)

    override suspend fun acceptContactRequest(requestId: String) = searchApi.acceptContactRequest(requestId)

    override suspend fun getProfilesBasicInfo(phoneNumbers: List<String>) = searchApi.getProfilesBasicInfo(phoneNumbers)

    override suspend fun deleteAllSearchHistories() = searchApi.deleteAllSearchHistories()
}