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
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SearchAllDomainEntity
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.SearchApi
import com.f19.network.graphql.api.SearchGraphQLApi
import com.f19.network.graphql.api.UserGraphQLApi
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val searchApi: SearchApi,
    private val searchGraphQLApi: SearchGraphQLApi,
    private val userGraphQLApi: UserGraphQLApi,
) : SearchRepository {
    override suspend fun searchAll(keySearch: String, pageSize: Int): Resource<SearchAllDomainEntity> =
        searchGraphQLApi.searchAll(keySearch, pageSize).map { it.toDomainEntity() }

    override suspend fun searchPhoneNumbers(
        request: SearchPhoneNumberRequest,
    ): Resource<SearchPhoneNumberDomainEntity> {
        return searchGraphQLApi.searchPhoneNumbers(
            phoneNumber = request.phoneNumber,
            searchType = request.searchType,
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun searchBankAccounts(
        request: SearchBankAccountRequest,
    ): Resource<SearchBankAccountDomainEntity> {
        return searchGraphQLApi.searchBankAccounts(
            accountNumber = request.accountNumber,
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun getSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchGraphQLApi.getMySearchHistories(
            entityType = request.entityType,
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun getProfileSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchGraphQLApi.getMySearchHistories(
            entityType = "PROFILE",
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun getBankAccountSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchGraphQLApi.getMySearchHistories(
            entityType = "BANK",
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun getPersonalTaxSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchGraphQLApi.getMySearchHistories(
            entityType = "TAX_PERSONAL",
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun getBusinessTaxSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchGraphQLApi.getMySearchHistories(
            entityType = "TAX_BUSINESS",
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun getHotlineSearchHistories(
        request: SearchHistoryRequest,
    ): Resource<SearchHistoryResponse> {
        return searchGraphQLApi.getMySearchHistories(
            entityType = "HOTLINE",
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun searchPersonalTax(request: SearchPersonalTaxRequest) =
        searchApi.searchPersonalTax(request.toQueryMap()).map { it.toDomainEntity() }

    override suspend fun searchBusinessTax(request: SearchBusinessTaxRequest) =
        searchApi.searchBusinessTax(request.toQueryMap()).map { it.toDomainEntity() }

    override suspend fun getPersonalTaxById(id: String) =
        searchApi.getPersonalTaxById(id).map { it.data?.toDomainEntity() ?: PersonalTaxInfoDomainEntity() }

    override suspend fun getBusinessTaxById(id: String) =
        searchApi.getBusinessTaxById(id).map { it.data?.toDomainEntity() ?: BusinessTaxInfoDomainEntity() }

    override suspend fun searchHotlines(request: SearchHotlineRequest): Resource<SearchHotlineDomainEntity> {
        return searchGraphQLApi.searchHotlines(
            phoneNumber = request.phoneNumber,
            page = request.page,
            pageSize = request.pageSize
        )
    }

    override suspend fun createSearchHistory(request: CreateSearchHistoryRequest): Resource<Unit> {
        return searchGraphQLApi.createSearchHistory(request)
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

    override suspend fun getProfilesBasicInfo(phoneNumbers: List<String>) = userGraphQLApi.getBasicUserInfos(phoneNumbers)

    override suspend fun deleteAllSearchHistories() = searchGraphQLApi.deleteAllSearchHistories()
}