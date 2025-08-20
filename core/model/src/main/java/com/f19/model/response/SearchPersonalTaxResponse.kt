package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class SearchPersonalTaxResponse(
    val data: SearchPersonalTaxData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class SearchPersonalTaxData(
    val content: List<TaxInfo>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)
@Parcelize
data class TaxInfo(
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
    val address: String?
) : Parcelable