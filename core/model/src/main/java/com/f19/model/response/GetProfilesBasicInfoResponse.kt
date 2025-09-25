package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetProfilesBasicInfoResponse(
    @SerializedName("data")
    val data: List<ProfileBasicInfo>,
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)

data class ProfileBasicInfo(
    @SerializedName("id")
    val id: String?,
    @SerializedName("userId")
    val userId: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("phoneNumber")
    val phoneNumber: String,
    @SerializedName("verified")
    val verified: Boolean,
    @SerializedName("type")
    val type: String,
    @SerializedName("classification")
    val classification: String,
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
    @SerializedName("requestStatus")
    val requestStatus: String?,
    @SerializedName("givenName")
    val givenName: String?
)
