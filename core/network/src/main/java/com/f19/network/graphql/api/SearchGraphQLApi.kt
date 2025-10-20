package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.ViewerDataDomainEntity
import com.f19.model.response.ViewerDomainEntity
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.search.toDomainEntity
import com.f19.network.search.graphql.GetMySearchersQuery
import com.f19.network.BuildConfig as NetworkBuildConfig
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GraphQL API for Search-related operations
 *
 * This class handles all search GraphQL queries and mutations.
 * Uses Apollo Client to execute operations.
 *
 * @property apolloClient Apollo GraphQL client instance
 */
@Singleton
class SearchGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}/search/graphql")
        .build()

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
