package com.f19.network.graphql.mappers.file

import com.f19.model.response.UploadAvatarResponseDomainEntity
import com.f19.model.response.UploadedFileDomainEntity
import com.f19.network.file.graphql.UploadAvatarMutation

/**
 * Mappers for File GraphQL operations
 *
 * Maps file service GraphQL query and mutation responses to domain entities
 */

/**
 * Maps UploadAvatar mutation response to UploadAvatarResponseDomainEntity
 *
 * Converts the GraphQL upload response to domain model used throughout the app.
 * On success, the file URL can be used to update the user's profile avatar.
 *
 * @return UploadAvatarResponseDomainEntity with upload result and file URL
 */
fun UploadAvatarMutation.Data.toDomainEntity(): UploadAvatarResponseDomainEntity {
    val uploadResult = this.uploadAvatar
    return UploadAvatarResponseDomainEntity(
        success = uploadResult.success,
        file = uploadResult.file?.let { file ->
            UploadedFileDomainEntity(
                id = file.id,
                url = file.url
            )
        },
        error = uploadResult.error
    )
}
