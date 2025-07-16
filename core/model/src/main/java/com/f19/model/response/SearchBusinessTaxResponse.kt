package com.f19.model.response

data class SearchBusinessTaxResponse(
    val data: SearchBusinessTaxData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class SearchBusinessTaxData(
    val content: List<TaxInfo>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)

//data class BusinessTaxInfo(
//    val registeredAddress: String?,
//    val contactEmail: String?,
//    val contactPhone: String?,
//    val taxOffice: String?,
//    val status: String?,
//    val createdAt: String?,
//    val updatedAt: String?,
//    val id: String?,
//    val businessName: String?,
//    val taxNumber: String?,
//    val businessType: String?,
//    val legalRepresentative: String?,
//    val establishmentDate: String?
//)