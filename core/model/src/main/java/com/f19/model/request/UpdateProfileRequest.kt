package com.f19.model.request

data class UpdateProfileRequest(
    val name: String,
    val phoneNumber: String,
    val description: String? = null,
    val address: String? = null,
    val birthDate: String? = null,
    val website: String? = null,
    val email: String? = null,
    val companyName: String? = null,
    val avatarURL: String? = null,
    val position: String? = null,
    val companyAddress: String? = null,
    val companyWebsite: String? = null,
    val relationships: List<RelationshipRequest>? = null,
    val socialNetworks: List<SocialNetworkRequest>? = null
)

data class RelationshipRequest(
    val name: String? = null,
    val phone: String? = null,
    val familyRelationshipCode: String? = null
)

data class SocialNetworkRequest(
    val code: String? = null,
    val name: String? = null,
    val iconURL: String? = null,
    val link: String? = null
)