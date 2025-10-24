package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.DefaultUpload
import com.apollographql.apollo.api.toUpload
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.UploadAvatarResponseDomainEntity
import com.f19.network.BuildConfig as NetworkBuildConfig
import com.f19.network.file.graphql.UploadAvatarMutation
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.file.toDomainEntity
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GraphQL API for File Service
 *
 * This class handles all file-related GraphQL operations including avatar uploads.
 * Uses Apollo Client's Upload scalar type to handle multipart file uploads.
 *
 * Backend endpoint: /file/graphql
 *
 * @property apolloClient Apollo GraphQL client instance configured for file service
 */
@Singleton
class FileGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}file/graphql")
        .build()

    /**
     * Uploads an avatar image file to the file service
     *
     * **GraphQL equivalent of:** `UserApi.changeAvatar()` (REST multipart upload)
     *
     * This method handles the file upload using Apollo's Upload scalar type,
     * which automatically converts the File to multipart/form-data format.
     *
     * The uploaded file is stored on the server and a public URL is returned.
     * This URL should be used to update the user's profile avatar via updateMyProfile mutation.
     *
     * Requires authentication via X-Identity-Id and Authorization headers
     * (handled by existing AuthInterceptor).
     *
     * @param imageFile The image file to upload (JPEG, PNG, etc.)
     * @return Resource<UploadAvatarResponseDomainEntity> containing upload result
     *         - Resource.Success with file URL if successful
     *         - Resource.Error with CustomException if failed
     *
     * Example usage:
     * ```kotlin
     * // In repository:
     * val uploadResult = fileGraphQLApi.uploadAvatar(imageFile)
     * when (uploadResult) {
     *     is Resource.Success -> {
     *         val avatarUrl = uploadResult.data.file?.url
     *         // Use avatarUrl to update profile
     *     }
     *     is Resource.Error -> {
     *         // Handle error
     *     }
     * }
     * ```
     */
    suspend fun uploadAvatar(imageFile: File): Resource<UploadAvatarResponseDomainEntity> {
        val upload = imageFile.toUpload("application/json")

        return apolloClient
            .mutation(UploadAvatarMutation(upload))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}
