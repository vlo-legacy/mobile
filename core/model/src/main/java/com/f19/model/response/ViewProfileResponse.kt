package com.f19.model.response

data class ViewProfileResponse(
    val data: DataViewProfile,
    val code: Long,
    val message: String,
    val success: Boolean,
)

data class DataViewProfile(
    val id: String,
    val userId: String,
    val name: String,
    val phoneNumber: String,
    val verified: Boolean,
    val type: String,
    val classification: String,
    val description: String,
    val address: String,
    val birthDate: String,
    val website: String,
    val email: String,
    val companyName: String,
    val avatarUrl: String,
    val position: String,
    val companyAddress: String,
    val companyWebsite: String,
)