package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
@Parcelize
data class UserProfileResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: UserProfileData? = null
) : BaseResponse, Parcelable {
    constructor(data: UserProfileData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class UserProfileData(
    val id: String? = null,
    val phoneNumber: String? = null,
    val name: String? = null,
    val userId: String? = null,
    val verified: Boolean? = null,
    val description: String? = null,
    val address: String? = null,
    val birthDate: String? = null,
    val website: String? = null,
    val email: String? = null,
    val companyName: String? = null,
    val avatarUrl: String? = null,
    val position: String? = null,
    val companyAddress: String? = null,
    val companyWebsite: String? = null,
    val voteCount: Int? = null,
    val lastVotedAt: String? = null,
    val relationships: List<Relationship>? = null,
    val socialNetworks: List<SocialNetwork>? = null,
    val privateView: Boolean? = null
) : Parcelable

@Parcelize
data class Relationship(
    val id: String? = null,
    val name: String? = null,
    val phone: String? = null,
    val familyRelationshipCode: String? = null,
    val familyRelationshipName: String? = null
) : Parcelable

@Parcelize
data class SocialNetwork(
    val id: String? = null,
    val link: String? = null,
    val socialMediaLinkCode: String? = null,
    val socialMediaLinkName: String? = null
) : Parcelable