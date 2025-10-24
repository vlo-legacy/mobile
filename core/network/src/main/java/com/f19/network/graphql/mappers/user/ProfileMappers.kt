package com.f19.network.graphql.mappers.user

import com.f19.model.response.ProfileByUserIdDomainEntity
import com.f19.model.response.RelationshipDomainEntity
import com.f19.model.response.SocialNetworkDomainEntity
import com.f19.model.response.UserProfileDataDomainEntity
import com.f19.model.response.UserProfileDomainEntity
import com.f19.model.response.ViewProfileDomainEntity
import com.f19.network.user.graphql.GetMyProfileQuery
import com.f19.network.user.graphql.GetProfileByPhoneQuery
import com.f19.network.user.graphql.GetProfileByUserIdQuery
import com.f19.network.user.graphql.UpdateMyProfileMutation
import com.f19.network.user.graphql.UpdatePrivateModeMutation

/**
 * Maps GetMyProfile GraphQL query response to UserProfileDomainEntity
 *
 * This mapper converts the GraphQL response from the myProfile query
 * to the domain entity used throughout the app, matching the existing REST API structure.
 *
 * Note: GraphQL doesn't return the wrapper fields (code, message, success) in the response.
 * These are provided as defaults since GraphQL handles errors through its errors field.
 */
fun GetMyProfileQuery.Data.toDomainEntity(): UserProfileDomainEntity {
    val profileData = this.myProfile?.toDomainEntity()
    return UserProfileDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = profileData
    )
}

/**
 * Maps MyProfile GraphQL type to UserProfileDataDomainEntity
 */
fun GetMyProfileQuery.MyProfile.toDomainEntity(): UserProfileDataDomainEntity {
    return UserProfileDataDomainEntity(
        id = this.id,
        phoneNumber = this.phoneNumber,
        name = this.name,
        userId = this.userId,
        verified = false, // Note: not in GraphQL schema, default to false
        description = this.description ?: "",
        address = this.address ?: "",
        birthDate = this.birthDate?.toString() ?: "",
        website = this.website ?: "",
        email = this.email ?: "",
        companyName = this.companyName ?: "",
        avatarUrl = this.avatarURL ?: "",
        position = this.position ?: "",
        companyAddress = this.companyAddress ?: "",
        companyWebsite = this.companyWebsite ?: "",
        voteCount = 0, // Note: not in GraphQL schema, default to 0
        lastVotedAt = "", // Note: not in GraphQL schema, default to empty
        relationships = emptyList(), // Relationships removed from GraphQL schema
        socialNetworks = this.socialNetworks?.map { it.toDomainEntity() } ?: emptyList(),
        privateView = this.isPrivate
    )
}

/**
 * Maps Social GraphQL type (simplified structure) to SocialNetworkDomainEntity
 * Note: The new GraphQL schema uses a simplified Social type without IDs or metadata
 */
fun GetMyProfileQuery.SocialNetwork.toDomainEntity(): SocialNetworkDomainEntity {
    return SocialNetworkDomainEntity(
        id = "", // No longer provided in GraphQL schema
        code = this.code,
        name = this.name,
        iconURL = this.iconURL,
        link = this.link
    )
}

/**
 * Maps UpdateMyProfile mutation response to UserProfileDomainEntity
 */
fun UpdateMyProfileMutation.Data.toDomainEntity(): UserProfileDomainEntity {
    val profileData = this.updateMyProfile.toDomainEntity()
    return UserProfileDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = profileData
    )
}

fun UpdateMyProfileMutation.UpdateMyProfile.toDomainEntity(): UserProfileDataDomainEntity {
    return UserProfileDataDomainEntity(
        id = this.id,
        phoneNumber = this.phoneNumber,
        name = this.name,
        userId = this.userId,
        verified = false,
        description = this.description ?: "",
        address = this.address ?: "",
        birthDate = this.birthDate?.toString() ?: "",
        website = this.website ?: "",
        email = this.email ?: "",
        companyName = this.companyName ?: "",
        avatarUrl = this.avatarURL ?: "",
        position = this.position ?: "",
        companyAddress = this.companyAddress ?: "",
        companyWebsite = this.companyWebsite ?: "",
        voteCount = 0,
        lastVotedAt = "",
        relationships = emptyList(), // Relationships removed from GraphQL schema
        socialNetworks = this.socialNetworks?.map { it.toDomainEntity() } ?: emptyList(),
        privateView = this.isPrivate
    )
}

/**
 * Maps Social GraphQL type (simplified structure) to SocialNetworkDomainEntity
 * Note: The new GraphQL schema uses a simplified Social type without IDs or metadata
 */
fun UpdateMyProfileMutation.SocialNetwork.toDomainEntity(): SocialNetworkDomainEntity {
    return SocialNetworkDomainEntity(
        id = "", // No longer provided in GraphQL schema
        code = this.code,
        name = this.name,
        iconURL = this.iconURL,
        link = this.link
    )
}

/**
 * Maps UpdatePrivateMode mutation response to UserProfileDomainEntity
 */
fun UpdatePrivateModeMutation.Data.toDomainEntity(): UserProfileDomainEntity {
    val profileData = this.updatePrivateMode.toDomainEntity()
    return UserProfileDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = profileData
    )
}

fun UpdatePrivateModeMutation.UpdatePrivateMode.toDomainEntity(): UserProfileDataDomainEntity {
    return UserProfileDataDomainEntity(
        id = this.id,
        name = this.name,
        privateView = this.isPrivate
    )
}

/**
 * Maps GraphQL Profile (from profileByPhone) to ViewProfileDomainEntity
 */
fun GetProfileByPhoneQuery.ProfileByPhone.toDomainEntity(): ViewProfileDomainEntity {
    return ViewProfileDomainEntity(
        id = this.id,
        userId = this.userId,
        name = this.name,
        phoneNumber = this.phoneNumber,
        verified = false, // Not available in GraphQL
        type = "", // Not available in GraphQL
        classification = "", // Not available in GraphQL
        description = this.description.orEmpty(),
        address = this.address.orEmpty(),
        birthDate = this.birthDate?.toString().orEmpty(),
        website = this.website.orEmpty(),
        email = this.email.orEmpty(),
        companyName = this.companyName.orEmpty(),
        avatarUrl = this.avatarURL.orEmpty(),
        position = this.position.orEmpty(),
        companyAddress = this.companyAddress.orEmpty(),
        companyWebsite = this.companyWebsite.orEmpty(),
        givenName = "" // Not available in GraphQL
    )
}

/**
 * Maps GraphQL Profile (from profileByUserId) to ProfileByUserIdDomainEntity
 */
fun GetProfileByUserIdQuery.ProfileByUserId.toDomainEntity(): ProfileByUserIdDomainEntity {
    return ProfileByUserIdDomainEntity(
        id = this.id,
        userId = this.userId,
        name = this.name,
        phoneNumber = this.phoneNumber,
        verified = false, // Not available in GraphQL
        type = "", // Not available in GraphQL
        classification = "", // Not available in GraphQL
        description = this.description.orEmpty(),
        address = this.address.orEmpty(),
        birthDate = this.birthDate?.toString().orEmpty(),
        website = this.website.orEmpty(),
        email = this.email.orEmpty(),
        companyName = this.companyName.orEmpty(),
        avatarUrl = this.avatarURL.orEmpty(),
        position = this.position.orEmpty(),
        companyAddress = this.companyAddress.orEmpty(),
        companyWebsite = this.companyWebsite.orEmpty(),
        requestStatus = "" // Not available in GraphQL
    )
}