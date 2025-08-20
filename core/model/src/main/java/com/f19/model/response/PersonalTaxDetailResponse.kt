package com.f19.model.response



data class PersonalTaxDetailResponse(
    val data: PersonalTaxDetailData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class PersonalTaxDetailData(
    val registeredAddress: String?,
    val contactEmail: String?,
    val contactPhone: String?,
    val taxOffice: String?,
    val status: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val id: String?,
    val fullName: String?,
    val taxNumber: String?,
    val identityNumber: String?,
    val birthDate: String?,
    val gender: Int?,
    val address: String?,
)
