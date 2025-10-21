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
        code = 200, // GraphQL successful response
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
        avatarUrl = this.avatarURL ?: "", // Note: GraphQL uses avatarURL, domain uses avatarUrl
        position = this.position ?: "",
        companyAddress = this.companyAddress ?: "",
        companyWebsite = this.companyWebsite ?: "",
        voteCount = 0, // Note: not in GraphQL schema, default to 0
        lastVotedAt = "", // Note: not in GraphQL schema, default to empty
        relationships = this.relationships?.mapNotNull { it.toDomainEntity() } ?: emptyList(),
        socialNetworks = this.socialNetworks?.mapNotNull { it.toDomainEntity() } ?: emptyList(),
        privateView = this.isPrivate // Note: GraphQL uses isPrivate, domain uses privateView
    )
}

/**
 * Maps Relationship GraphQL type to RelationshipDomainEntity
 */
fun GetMyProfileQuery.Relationship.toDomainEntity(): RelationshipDomainEntity {
    return RelationshipDomainEntity(
        id = this.id,
        name = this.name,
        phone = this.phoneNumber, // Note: GraphQL uses phoneNumber, domain uses phone
        familyRelationshipCode = this.familyRelationshipId, // Using familyRelationshipId as code
        familyRelationshipName = this.familyRelationship?.name ?: ""
    )
}

/**
 * Maps SocialNetwork GraphQL type to SocialNetworkDomainEntity
 */
fun GetMyProfileQuery.SocialNetwork.toDomainEntity(): SocialNetworkDomainEntity {
    return SocialNetworkDomainEntity(
        id = this.id,
        link = this.link,
        socialMediaLinkCode = this.socialMediaLink?.code ?: "", // Using socialMediaLink.code as code
        socialMediaLinkName = this.socialMediaLink?.name ?: ""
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
        relationships = this.relationships?.mapNotNull { it.toDomainEntity() } ?: emptyList(),
        socialNetworks = this.socialNetworks?.mapNotNull { it.toDomainEntity() } ?: emptyList(),
        privateView = this.isPrivate
    )
}

fun UpdateMyProfileMutation.Relationship.toDomainEntity(): RelationshipDomainEntity {
    return RelationshipDomainEntity(
        id = this.id,
        name = this.name,
        phone = this.phoneNumber,
        familyRelationshipCode = this.familyRelationshipId,
        familyRelationshipName = this.familyRelationship?.name ?: ""
    )
}

fun UpdateMyProfileMutation.SocialNetwork.toDomainEntity(): SocialNetworkDomainEntity {
    return SocialNetworkDomainEntity(
        id = this.id,
        link = this.link,
        socialMediaLinkCode = this.socialMediaLink?.code ?: "",
        socialMediaLinkName = this.socialMediaLink?.name ?: ""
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
        relationships = this.relationships?.mapNotNull { it.toDomainEntity() } ?: emptyList(),
        socialNetworks = this.socialNetworks?.mapNotNull { it.toDomainEntity() } ?: emptyList(),
        privateView = this.isPrivate
    )
}

fun UpdatePrivateModeMutation.Relationship.toDomainEntity(): RelationshipDomainEntity {
    return RelationshipDomainEntity(
        id = this.id,
        name = this.name,
        phone = this.phoneNumber,
        familyRelationshipCode = this.familyRelationshipId,
        familyRelationshipName = this.familyRelationship?.name ?: ""
    )
}

fun UpdatePrivateModeMutation.SocialNetwork.toDomainEntity(): SocialNetworkDomainEntity {
    return SocialNetworkDomainEntity(
        id = this.id,
        link = this.link,
        socialMediaLinkCode = this.socialMediaLink?.code ?: "",
        socialMediaLinkName = this.socialMediaLink?.name ?: ""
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