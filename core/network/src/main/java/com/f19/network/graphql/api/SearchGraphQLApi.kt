package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.response.SearchAllResponse
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.model.response.ViewerDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.search.toDomainEntity
import com.f19.network.graphql.mappers.search.toResponse
import com.f19.network.graphql.mappers.search.toSearchHistoryResponse
import com.f19.network.search.graphql.CreateSearchHistoryMutation
import com.f19.network.search.graphql.DeleteMySearchHistoriesMutation
import com.f19.network.search.graphql.GetMySearchHistoriesQuery
import com.f19.network.search.graphql.GetMySearchersQuery
import com.f19.network.search.graphql.SearchAllQuery
import com.f19.network.search.graphql.SearchBankAccountsQuery
import com.f19.network.search.graphql.SearchHotlinesQuery
import com.f19.network.search.graphql.SearchPhoneNumbersQuery
import com.f19.network.search.graphql.type.CreateSearchHistoryInput
import com.f19.network.BuildConfig as NetworkBuildConfig
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GraphQL API for Search-related operations
 *
 * This class handles all search GraphQL queries and mutations.
 * Uses Apollo Client to execute operations and wraps results in Resource<T>.
 *
 * Replaces REST API calls from SearchApi.kt with GraphQL equivalents.
 *
 * **NOTE:** Backend has merged search service into info service.
 * This API now points to /info/graphql endpoint but uses search schema definitions.
 *
 * @property apolloClient Apollo GraphQL client instance
 */
@Singleton
class SearchGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}/info/graphql") // Backend merged search into info service
        .build()

    /**
     * Search for phone numbers
     *
     * **GraphQL equivalent of:** `SearchApi.searchPhoneNumbers()`
     *
     * @param phoneNumber Phone number to search (optional)
     * @param searchType Type of search (optional)
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchPhoneNumberDomainEntity> containing search results
     */
    suspend fun searchPhoneNumbers(
        phoneNumber: String?,
        searchType: String?,
        page: Int,
        pageSize: Int
    ): Resource<SearchPhoneNumberDomainEntity> {
        return apolloClient
            .query(SearchPhoneNumbersQuery(
                phoneNumber = Optional.presentIfNotNull(phoneNumber),
                searchType = Optional.presentIfNotNull(searchType),
                page = Optional.presentIfNotNull(page),
                pageSize = Optional.presentIfNotNull(pageSize)
            ))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Search for bank accounts
     *
     * **GraphQL equivalent of:** `SearchApi.searchBankAccounts()`
     *
     * @param accountNumber Bank account number to search
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchBankAccountDomainEntity> containing search results
     */
    suspend fun searchBankAccounts(
        accountNumber: String,
        page: Int,
        pageSize: Int
    ): Resource<SearchBankAccountDomainEntity> {
        return apolloClient
            .query(SearchBankAccountsQuery(
                accountNumber = accountNumber,
                page = Optional.presentIfNotNull(page),
                pageSize = Optional.presentIfNotNull(pageSize)
            ))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Search for hotlines
     *
     * **GraphQL equivalent of:** `SearchApi.searchHotlines()`
     *
     * @param phoneNumber Phone number to search (optional)
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchHotlineDomainEntity> containing search results
     */
    suspend fun searchHotlines(
        phoneNumber: String?,
        page: Int,
        pageSize: Int
    ): Resource<SearchHotlineDomainEntity> {
        return apolloClient
            .query(SearchHotlinesQuery(
                phoneNumber = Optional.presentIfNotNull(phoneNumber),
                page = Optional.presentIfNotNull(page),
                pageSize = Optional.presentIfNotNull(pageSize)
            ))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Universal search across phones, banks, hotlines, and tax
     *
     * **GraphQL equivalent of:** `SearchApi.searchAll()`
     *
     * @param keySearch Search keyword
     * @param pageSize Number of items per page
     * @param page Page number (0-indexed)
     * @return Resource<SearchAllResponse> containing all search results
     */
    suspend fun searchAll(
        keySearch: String,
        pageSize: Int,
        page: Int? = null
    ): Resource<SearchAllResponse> {
        return apolloClient
            .query(SearchAllQuery(
                keySearch = keySearch,
                pageSize = Optional.presentIfNotNull(pageSize),
                page = Optional.presentIfNotNull(page)
            ))
            .executeAsResource()
            .map { it.toResponse() }
    }

    /**
     * Get user's search history
     *
     * **GraphQL equivalent of:** `SearchApi.getSearchHistories()`,
     * `getProfileSearchHistories()`, `getBankAccountSearchHistories()`, etc.
     *
     * @param entityType Type of entity to filter by (optional)
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchHistoryResponse> containing search history
     */
    suspend fun getMySearchHistories(
        entityType: String?,
        page: Int,
        pageSize: Int
    ): Resource<SearchHistoryResponse> {
        return apolloClient
            .query(GetMySearchHistoriesQuery(
                entityType = Optional.presentIfNotNull(entityType),
                page = Optional.presentIfNotNull(page),
                pageSize = Optional.presentIfNotNull(pageSize)
            ))
            .executeAsResource()
            .map { it.toSearchHistoryResponse() }
    }

    /**
     * Create a search history entry
     *
     * **GraphQL equivalent of:** `SearchApi.createSearchHistory()`
     *
     * @param request CreateSearchHistoryRequest containing search details
     * @return Resource<Unit> indicating success/failure
     */
    suspend fun createSearchHistory(request: CreateSearchHistoryRequest): Resource<Unit> {
        // Convert metadata Map to JSON string if present
        val metadataJson = request.metadata?.let {
            com.google.gson.Gson().toJson(it)
        }

        // Extract and validate required fields (need local vars to avoid smart cast issues)
        val entityType = request.entityType
        val name = request.name
        val number = request.number

        if (entityType == null || name == null || number == null) {
            return Resource.Error(
                com.f19.model.common.BadRequestException(
                    error = null,
                    requestUrl = "${NetworkBuildConfig.BASE_URL}/search/graphql"
                )
            )
        }

        val input = CreateSearchHistoryInput(
            entityType = entityType,
            name = name,
            number = number,
            entityId = Optional.presentIfNotNull(request.entityId),
            avatar = Optional.presentIfNotNull(request.avatar),
            metadata = Optional.presentIfNotNull(metadataJson)
        )
        return apolloClient
            .mutation(CreateSearchHistoryMutation(input))
            .executeAsResource()
            .map { }
    }

    /**
     * Delete all user's search histories
     *
     * **GraphQL equivalent of:** `SearchApi.deleteAllSearchHistories()`
     *
     * @return Resource<Unit> indicating success/failure
     */
    suspend fun deleteAllSearchHistories(): Resource<Unit> {
        return apolloClient
            .mutation(DeleteMySearchHistoriesMutation())
            .executeAsResource()
            .map { }
    }

    /**
     * Retrieves users who searched for the current authenticated user's profile
     *
     * **GraphQL equivalent of:** `UserApi.getSearchedUser()`
     *
     * Note: The GraphQL response only contains user IDs without profile details.
     * Consider enriching with profile info if needed in the future.
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<ViewerDomainEntity> containing users who searched the profile
     */
    suspend fun getMySearchers(page: Int, pageSize: Int): Resource<ViewerDomainEntity> {
        return apolloClient
            .query(GetMySearchersQuery(
                page = Optional.presentIfNotNull(page),
                pageSize = Optional.presentIfNotNull(pageSize)
            ))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}
