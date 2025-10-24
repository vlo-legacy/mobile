package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class UserProfileResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("data")
    val data: UserProfileData?
)

data class UserProfileData(
    @SerializedName("id")
    val id: String?,
    @SerializedName("phoneNumber")
    val phoneNumber: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("userId")
    val userId: String?,
    @SerializedName("verified")
    val verified: Boolean?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("address")
    val address: String?,
    @SerializedName("birthDate")
    val birthDate: String?,
    @SerializedName("website")
    val website: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("companyName")
    val companyName: String?,
    @SerializedName("avatarUrl")
    val avatarUrl: String?,
    @SerializedName("position")
    val position: String?,
    @SerializedName("companyAddress")
    val companyAddress: String?,
    @SerializedName("companyWebsite")
    val companyWebsite: String?,
    @SerializedName("voteCount")
    val voteCount: Int?,
    @SerializedName("lastVotedAt")
    val lastVotedAt: String?,
    @SerializedName("relationships")
    val relationships: List<Relationship>?,
    @SerializedName("socialNetworks")
    val socialNetworks: List<SocialNetwork>?,
    @SerializedName("privateView")
    val privateView: Boolean?
)

data class Relationship(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("familyRelationshipCode")
    val familyRelationshipCode: String?,
    @SerializedName("familyRelationshipName")
    val familyRelationshipName: String?
)

data class SocialNetwork(
    @SerializedName("id")
    val id: String?,
    @SerializedName("link")
    val link: String?,
    @SerializedName("socialMediaLinkCode")
    val socialMediaLinkCode: String?,
    @SerializedName("socialMediaLinkName")
    val socialMediaLinkName: String?
)

data class UserProfileDomainEntity(
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false,
    val data: UserProfileDataDomainEntity? = UserProfileDataDomainEntity()
)

data class UserProfileDataDomainEntity(
    val id: String = "",
    val phoneNumber: String = "",
    val name: String = "",
    val userId: String = "",
    val verified: Boolean = false,
    val description: String = "",
    val address: String = "",
    val birthDate: String = "",
    val website: String = "",
    val email: String = "",
    val companyName: String = "",
    val avatarUrl: String = "",
    val position: String = "",
    val companyAddress: String = "",
    val companyWebsite: String = "",
    val voteCount: Int = 0,
    val lastVotedAt: String = "",
    val relationships: List<RelationshipDomainEntity> = emptyList(),
    val socialNetworks: List<SocialNetworkDomainEntity> = emptyList(),
    val privateView: Boolean = false
)

data class RelationshipDomainEntity(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val familyRelationshipCode: String = "",
    val familyRelationshipName: String = ""
)

data class SocialNetworkDomainEntity(
    val id: String = "",
    val code: String = "",
    val name: String = "",
    val iconURL: String = "",
    val link: String = "",
    // Legacy fields for backward compatibility
    val socialMediaLinkCode: String = code.ifEmpty { "" },
    val socialMediaLinkName: String = name.ifEmpty { "" }
)

fun UserProfileResponse.toDomainEntity(): UserProfileDomainEntity {
    return UserProfileDomainEntity(
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false,
        data = this.data?.toDomainEntity()
    )
}

fun UserProfileData.toDomainEntity(): UserProfileDataDomainEntity {
    return UserProfileDataDomainEntity(
        id = this.id ?: "",
        phoneNumber = this.phoneNumber ?: "",
        name = this.name ?: "",
        userId = this.userId ?: "",
        verified = this.verified ?: false,
        description = this.description ?: "",
        address = this.address ?: "",
        birthDate = this.birthDate ?: "",
        website = this.website ?: "",
        email = this.email ?: "",
        companyName = this.companyName ?: "",
        avatarUrl = this.avatarUrl ?: "",
        position = this.position ?: "",
        companyAddress = this.companyAddress ?: "",
        companyWebsite = this.companyWebsite ?: "",
        voteCount = this.voteCount ?: 0,
        lastVotedAt = this.lastVotedAt ?: "",
        relationships = this.relationships?.map { it.toDomainEntity() } ?: emptyList(),
        socialNetworks = this.socialNetworks?.map { it.toDomainEntity() } ?: emptyList(),
        privateView = this.privateView ?: false
    )
}

fun Relationship.toDomainEntity(): RelationshipDomainEntity {
    return RelationshipDomainEntity(
        id = this.id ?: "",
        name = this.name ?: "",
        phone = this.phone ?: "",
        familyRelationshipCode = this.familyRelationshipCode ?: "",
        familyRelationshipName = this.familyRelationshipName ?: ""
    )
}

fun SocialNetwork.toDomainEntity(): SocialNetworkDomainEntity {
    return SocialNetworkDomainEntity(
        id = this.id ?: "",
        link = this.link ?: "",
        socialMediaLinkCode = this.socialMediaLinkCode ?: "",
        socialMediaLinkName = this.socialMediaLinkName ?: ""
    )
}