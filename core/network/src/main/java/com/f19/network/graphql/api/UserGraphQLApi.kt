package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.response.SettingBlockResponse
import com.f19.model.response.UserProfileDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.toDomainEntity
import com.f19.network.user.graphql.GetMyBlockSettingsQuery
import com.f19.network.user.graphql.GetMyProfileQuery
import com.f19.network.user.graphql.UpdateMyBlockSettingsMutation
import com.f19.network.user.graphql.type.BlockSettingInput
import javax.inject.Inject
import javax.inject.Singleton
import com.f19.network.BuildConfig as NetworkBuildConfig

/**
 * GraphQL API for User-related operations
 *
 * This class handles all user and profile GraphQL queries and mutations.
 * Uses Apollo Client to execute operations and wraps results in Resource<T>.
 *
 * Replaces REST API calls from UserApi.kt with GraphQL equivalents.
 *
 * @property apolloClient Apollo GraphQL client instance
 */
@Singleton
class UserGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}/user/graphql")
        .build()

    /**
     * Retrieves the current authenticated user's profile
     *
     * **GraphQL equivalent of:** `UserApi.getProfile()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @return Resource<UserProfileDomainEntity> containing the profile data with wrapper
     *         - Resource.Success with UserProfileDomainEntity if successful
     *         - Resource.Error with CustomException if failed
     *
     * Example usage:
     * ```kotlin
     * // In repository:
     * override suspend fun getProfile(): Resource<UserProfileDomainEntity> =
     *     userGraphQLApi.getMyProfile()
     * ```
     */
    suspend fun getMyProfile(): Resource<UserProfileDomainEntity> {
        return apolloClient
            .query(GetMyProfileQuery())
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Retrieves the current authenticated user's block settings
     *
     * **GraphQL equivalent of:** `UserApi.getBlockSetting()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @return Resource<SettingBlockResponse> containing the block settings data
     *         - Resource.Success with SettingBlockResponse if successful
     *         - Resource.Error with CustomException if failed
     *
     * Example usage:
     * ```kotlin
     * // In repository:
     * override suspend fun getBlockSetting(): Resource<SettingBlockResponse> =
     *     userGraphQLApi.getMyBlockSettings()
     * ```
     */
    suspend fun getMyBlockSettings(): Resource<SettingBlockResponse> {
        return apolloClient
            .query(GetMyBlockSettingsQuery())
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Updates the current authenticated user's block settings
     *
     * **GraphQL equivalent of:** `UserApi.updateBlockSetting()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @param request UpdateBlockSettingRequest containing the settings to update
     * @return Resource<SettingBlockResponse> containing the updated block settings data
     *         - Resource.Success with SettingBlockResponse if successful
     *         - Resource.Error with CustomException if failed
     *
     * Example usage:
     * ```kotlin
     * // In repository:
     * override suspend fun updateBlockSetting(body: UpdateBlockSettingRequest): Resource<SettingBlockResponse> =
     *     userGraphQLApi.updateMyBlockSettings(body)
     * ```
     */
    suspend fun updateMyBlockSettings(request: UpdateBlockSettingRequest): Resource<SettingBlockResponse> {
        val input = BlockSettingInput(
            protectionLevel = request.protectionLevel ?: "",
            blockNonContacts = request.blockNonContacts ?: false,
            blockForeignNumbers = request.blockForeignNumbers ?: false,
            blockUnknownNumbers = request.blockUnknownNumbers ?: false
        )

        return apolloClient
            .mutation(UpdateMyBlockSettingsMutation(input))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}