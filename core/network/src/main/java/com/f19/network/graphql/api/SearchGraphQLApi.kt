package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.response.SearchAllResponse
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPersonalTaxDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.model.response.ViewerDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.search.toBankAccountDomainEntity
import com.f19.network.graphql.mappers.search.toBusinessTaxDomainEntity
import com.f19.network.graphql.mappers.search.toDomainEntity
import com.f19.network.graphql.mappers.search.toHotlineDomainEntity
import com.f19.network.graphql.mappers.search.toPersonalTaxDomainEntity
import com.f19.network.graphql.mappers.search.toPhoneNumberDomainEntity
import com.f19.network.graphql.mappers.search.toResponse
import com.f19.network.graphql.mappers.search.toSearchHistoryResponse
import com.f19.network.info.graphql.CreateSearchHistoryMutation
import com.f19.network.info.graphql.DeleteMySearchHistoriesMutation
import com.f19.network.info.graphql.MySearchHistoriesQuery
import com.f19.network.info.graphql.MySearchersQuery
import com.f19.network.info.graphql.SearchAllQuery
import com.f19.network.info.graphql.type.CreateSearchHistoryInput
import javax.inject.Inject
import javax.inject.Singleton
import com.f19.network.BuildConfig as NetworkBuildConfig

/**
 * GraphQL API for Search-related operations
 *
 * This class handles all search GraphQL queries and mutations.
 * Uses Apollo Client to execute operations and wraps results in Resource<T>.
 *
 * Replaces REST API calls from SearchApi.kt with GraphQL equivalents.
 *
 * **IMPORTANT:** Backend has merged search service into info service.
 * This API now points to /info/graphql endpoint and uses info schema definitions.
 * All search queries now use the unified searchAll query with type parameter:
 * - type="phone" for phone searches
 * - type="bank" for bank account searches
 * - type="hotline" for hotline searches
 * - type="tax" for tax searches (both personal and business)
 * - no type = search all categories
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
     * **Backend Update:** Now uses searchAll query with type="phone"
     * Individual search queries have been deprecated by backend.
     *
     * @param phoneNumber Phone number to search (optional)
     * @param searchType Type of search (optional) - DEPRECATED, no longer used
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchPhoneNumberDomainEntity> containing search results
     */
    suspend fun searchPhoneNumbers(
        phoneNumber: String?,
        searchType: String?,
        page: Int,
        pageSize: Int,
    ): Resource<SearchPhoneNumberDomainEntity> {
        return apolloClient
            .query(
                SearchAllQuery(
                    keySearch = phoneNumber ?: "",
                    type = Optional.present("phone"),
                    pageSize = Optional.presentIfNotNull(pageSize),
                    page = Optional.presentIfNotNull(page)
                )
            )
            .executeAsResource()
            .map { it.toPhoneNumberDomainEntity() }
    }

    /**
     * Search for bank accounts
     *
     * **GraphQL equivalent of:** `SearchApi.searchBankAccounts()`
     *
     * **Backend Update:** Now uses searchAll query with type="bank"
     * Individual search queries have been deprecated by backend.
     *
     * @param accountNumber Bank account number to search
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchBankAccountDomainEntity> containing search results
     */
    suspend fun searchBankAccounts(
        accountNumber: String,
        page: Int,
        pageSize: Int,
    ): Resource<SearchBankAccountDomainEntity> {
        return apolloClient
            .query(
                SearchAllQuery(
                    keySearch = accountNumber,
                    type = Optional.present("bank"),
                    pageSize = Optional.presentIfNotNull(pageSize),
                    page = Optional.presentIfNotNull(page)
                )
            )
            .executeAsResource()
            .map { it.toBankAccountDomainEntity() }
    }

    /**
     * Search for hotlines
     *
     * **GraphQL equivalent of:** `SearchApi.searchHotlines()`
     *
     * **Backend Update:** Now uses searchAll query with type="hotline"
     * Individual search queries have been deprecated by backend.
     *
     * @param phoneNumber Phone number to search (optional)
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchHotlineDomainEntity> containing search results
     */
    suspend fun searchHotlines(
        phoneNumber: String?,
        page: Int,
        pageSize: Int,
    ): Resource<SearchHotlineDomainEntity> {
        return apolloClient
            .query(
                SearchAllQuery(
                    keySearch = phoneNumber ?: "",
                    type = Optional.present("hotline"),
                    pageSize = Optional.presentIfNotNull(pageSize),
                    page = Optional.presentIfNotNull(page)
                )
            )
            .executeAsResource()
            .map { it.toHotlineDomainEntity() }
    }

    /**
     * Search for personal tax information
     *
     * **GraphQL equivalent of:** `SearchApi.searchPersonalTax()`
     *
     * **Backend Update:** Now uses searchAll query with type="tax"
     * Returns personal tax results from the unified tax search.
     *
     * @param taxCode Tax code to search
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchPersonalTaxDomainEntity> containing personal tax results
     */
    suspend fun searchPersonalTax(
        taxCode: String,
        page: Int,
        pageSize: Int,
    ): Resource<SearchPersonalTaxDomainEntity> {
        return apolloClient
            .query(
                SearchAllQuery(
                    keySearch = taxCode,
                    type = Optional.present("tax"),
                    pageSize = Optional.presentIfNotNull(pageSize),
                    page = Optional.presentIfNotNull(page)
                )
            )
            .executeAsResource()
            .map { it.toPersonalTaxDomainEntity() }
    }

    /**
     * Search for business tax information
     *
     * **GraphQL equivalent of:** `SearchApi.searchBusinessTax()`
     *
     * **Backend Update:** Now uses searchAll query with type="tax"
     * Returns business tax results from the unified tax search.
     *
     * @param taxCode Tax code to search
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<SearchBusinessTaxDomainEntity> containing business tax results
     */
    suspend fun searchBusinessTax(
        taxCode: String,
        page: Int,
        pageSize: Int,
    ): Resource<SearchBusinessTaxDomainEntity> {
        return apolloClient
            .query(
                SearchAllQuery(
                    keySearch = taxCode,
                    type = Optional.present("tax"),
                    pageSize = Optional.presentIfNotNull(pageSize),
                    page = Optional.presentIfNotNull(page)
                )
            )
            .executeAsResource()
            .map { it.toBusinessTaxDomainEntity() }
    }

    /**
     * Universal search across phones, banks, hotlines, and tax
     *
     * **GraphQL equivalent of:** `SearchApi.searchAll()`
     *
     * Searches all categories without type filter. Backend will return results
     * from all available categories (phones, banks, hotlines, tax).
     *
     * @param keySearch Search keyword
     * @param pageSize Number of items per page
     * @param page Page number (0-indexed)
     * @return Resource<SearchAllResponse> containing all search results
     */
    suspend fun searchAll(
        keySearch: String,
        pageSize: Int,
        page: Int? = null,
    ): Resource<SearchAllResponse> {
        return apolloClient
            .query(
                SearchAllQuery(
                    keySearch = keySearch,
                    type = Optional.absent(), // No type filter = search all categories
                    pageSize = Optional.presentIfNotNull(pageSize),
                    page = Optional.presentIfNotNull(page)
                )
            )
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
        pageSize: Int,
    ): Resource<SearchHistoryResponse> {
        return apolloClient
            .query(
                MySearchHistoriesQuery(
                    entityType = Optional.presentIfNotNull(entityType),
                    page = Optional.presentIfNotNull(page),
                    pageSize = Optional.presentIfNotNull(pageSize)
                )
            )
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
            .query(
                MySearchersQuery(
                    page = Optional.presentIfNotNull(page),
                    pageSize = Optional.presentIfNotNull(pageSize)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}
