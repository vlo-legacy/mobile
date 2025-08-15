package com.f19.model.response

data class BusinessTaxDetailResponse(
    val data: BusinessTaxDetailData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class BusinessTaxDetailData(
    val registeredAddress: String?,
    val contactEmail: String?,
    val contactPhone: String?,
    val taxOffice: String?,
    val status: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val id: String?,
    val businessName: String?,
    val taxNumber: String?,
    val businessType: String?,
    val legalRepresentative: String?,
    val establishmentDate: String?,
)