package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.model.response.ProfileByUserIdDomainEntity
import com.f19.model.response.SettingBlockResponse
import com.f19.model.response.SocialMediaDomainEntity
import com.f19.model.response.UserProfileDomainEntity
import com.f19.model.response.ViewProfileDomainEntity
import com.f19.model.response.ViewerDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.user.getFamilyRelationships
import com.f19.network.graphql.mappers.user.getPreferences
import com.f19.network.graphql.mappers.user.toDomainEntity
import com.f19.network.graphql.mappers.user.toResponse
import com.f19.network.user.graphql.GetBasicUserInfosQuery
import com.f19.network.user.graphql.GetFamilyRelationshipsQuery
import com.f19.network.user.graphql.GetMyBlockSettingsQuery
import com.f19.network.user.graphql.GetMyPreferencesQuery
import com.f19.network.user.graphql.GetMyProfileQuery
import com.f19.network.user.graphql.GetMyViewHistoryQuery
import com.f19.network.user.graphql.GetProfileByPhoneQuery
import com.f19.network.user.graphql.GetProfileByUserIdQuery
import com.f19.network.user.graphql.GetSocialMediaLinksQuery
import com.f19.network.user.graphql.UpdateMyBlockSettingsMutation
import com.f19.network.user.graphql.UpdateMyPreferencesMutation
import com.f19.network.user.graphql.UpdateMyProfileMutation
import com.f19.network.user.graphql.UpdatePrivateModeMutation
import com.f19.network.user.graphql.type.BlockSettingInput
import com.f19.network.user.graphql.type.ProfileInput
import com.f19.network.user.graphql.type.SocialInput
import com.f19.network.user.graphql.type.UserPreferencesInput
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

    /**
     * Updates the current authenticated user's profile
     *
     * **GraphQL equivalent of:** `UserApi.updateProfile()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * Note: GraphQL requires phoneNumber as a required field. This will use the current
     * user's phone number from the existing profile.
     *
     * @param request UpdateProfileRequest containing the profile fields to update
     * @return Resource<UserProfileDomainEntity> containing the updated profile data
     */
    suspend fun updateMyProfile(request: UpdateProfileRequest): Resource<UserProfileDomainEntity> {
        val input = ProfileInput(
            phoneNumber = request.phoneNumber,
            name = request.name,
            gender = Optional.Absent, // Not in request
            description = Optional.presentIfNotNull(request.description?.ifBlank { null }),
            address = Optional.presentIfNotNull(request.address?.ifBlank { null }),
            birthDate = Optional.presentIfNotNull(request.birthDate?.ifBlank { null }),
            website = Optional.presentIfNotNull(request.website?.ifBlank { null }),
            email = Optional.presentIfNotNull(request.email?.ifBlank { null }),
            companyName = Optional.presentIfNotNull(request.companyName?.ifBlank { null }),
            avatarURL = Optional.presentIfNotNull(request.avatarURL?.ifBlank { null }),
            position = Optional.presentIfNotNull(request.position?.ifBlank { null }),
            isPrivate = Optional.Absent, // Managed separately via updatePrivateMode
            socialNetworks = Optional.presentIfNotNull(
                request.socialNetworks?.map { social ->
                    SocialInput(
                        code = social.code ?: "",
                        name = social.name ?: "",
                        iconURL = social.iconURL ?: "",
                        link = social.link ?: ""
                    )
                }
            ),
            companyAddress = Optional.presentIfNotNull(request.companyAddress?.ifBlank { null }),
            companyWebsite = Optional.presentIfNotNull(request.companyWebsite?.ifBlank { null })
        )

        return apolloClient
            .mutation(UpdateMyProfileMutation(input))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Updates the privacy mode for the current user's profile
     *
     * **GraphQL equivalent of:** `UserApi.updatePrivateMode()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @param privateMode String representation of private mode ("TRUE" or "FALSE")
     * @return Resource<UserProfileDomainEntity> containing the updated profile data
     */
    suspend fun updatePrivateMode(privateMode: String): Resource<UserProfileDomainEntity> {
        return apolloClient
            .mutation(UpdatePrivateModeMutation(privateMode))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Retrieves the current authenticated user's preferences
     *
     * **GraphQL equivalent of:** None (new GraphQL-only operation)
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @return The user's preferences directly from GraphQL (no REST equivalent)
     */
    suspend fun getMyPreferences() = apolloClient
        .query(GetMyPreferencesQuery())
        .executeAsResource()
        .map { it.getPreferences() }

    /**
     * Updates the current authenticated user's preferences
     *
     * **GraphQL equivalent of:** None (new GraphQL-only operation)
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @param theme User's preferred theme
     * @param language User's preferred language
     * @return The updated user preferences directly from GraphQL
     */
    suspend fun updateMyPreferences(theme: String, language: String) = apolloClient
        .mutation(UpdateMyPreferencesMutation(UserPreferencesInput(theme = theme, language = language)))
        .executeAsResource()
        .map { it.getPreferences() }

    /**
     * Retrieves all available social media link types
     *
     * **GraphQL equivalent of:** `UserApi.getSocialMedia()`
     *
     * @return Resource<SocialMediaDomainEntity> containing the list of social media platforms
     */
    suspend fun getSocialMediaLinks(): Resource<SocialMediaDomainEntity> {
        return apolloClient
            .query(GetSocialMediaLinksQuery())
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Retrieves all available family relationship types
     *
     * **GraphQL equivalent of:** None (new GraphQL-only operation)
     *
     * @return List of family relationship types directly from GraphQL
     */
    suspend fun getFamilyRelationships() = apolloClient
        .query(GetFamilyRelationshipsQuery())
        .executeAsResource()
        .map { it.getFamilyRelationships() }

    /**
     * Retrieves basic user information for multiple phone numbers
     *
     * **GraphQL equivalent of:** `SearchApi.getProfilesBasicInfo()`
     *
     * @param phones List of phone numbers to look up
     * @return Resource<GetProfilesBasicInfoResponse> containing basic info for the users
     */
    suspend fun getBasicUserInfos(phones: List<String>): Resource<GetProfilesBasicInfoResponse> {
        return apolloClient
            .query(GetBasicUserInfosQuery(phones))
            .executeAsResource()
            .map { it.toResponse() }
    }

    /**
     * Retrieves the current authenticated user's view history (who viewed my profile)
     *
     * **GraphQL equivalent of:** `UserApi.getViewedUser()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @param page Page number (0-indexed)
     * @param size Number of items per page
     * @return Resource<ViewerDomainEntity> containing users who viewed the profile
     *
     * Example usage:
     * ```kotlin
     * // In PagingSource:
     * val response = userGraphQLApi.getMyViewHistory(page, size)
     * when (response) {
     *     is Resource.Success -> response.data.data.content
     *     is Resource.Error -> handle error
     * }
     * ```
     */
    suspend fun getMyViewHistory(page: Int, size: Int): Resource<ViewerDomainEntity> {
        return apolloClient
            .query(GetMyViewHistoryQuery(
                page = Optional.presentIfNotNull(page),
                pageSize = Optional.presentIfNotNull(size)
            ))
            .executeAsResource()
            .map { it.toDomainEntity(page, size) }
    }

    /**
     * Retrieves a user profile by phone number
     *
     * **GraphQL equivalent of:** `CallApi.viewProfile()`
     *
     * @param phoneNumber Phone number to look up
     * @return Resource<ViewProfileDomainEntity> containing the user's profile
     */
    suspend fun getProfileByPhone(phoneNumber: String): Resource<ViewProfileDomainEntity> {
        return apolloClient
            .query(GetProfileByPhoneQuery(phoneNumber))
            .executeAsResource()
            .map { it.profileByPhone?.toDomainEntity() ?: ViewProfileDomainEntity() }
    }

    /**
     * Retrieves a user profile by user ID
     *
     * **GraphQL equivalent of:** `CallApi.getProfileByUserId()`
     *
     * @param userId User ID to look up
     * @return Resource<ProfileByUserIdDomainEntity> containing the user's profile
     */
    suspend fun getProfileByUserId(userId: String): Resource<ProfileByUserIdDomainEntity> {
        return apolloClient
            .query(GetProfileByUserIdQuery(userId))
            .executeAsResource()
            .map { it.profileByUserId?.toDomainEntity() ?: ProfileByUserIdDomainEntity() }
    }
}