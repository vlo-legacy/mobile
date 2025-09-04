package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class SearchPersonalTaxResponse(
    val data: SearchPersonalTaxData?,
    val code: Int,
    val message: String,
    val success: Boolean,
)

data class SearchPersonalTaxData(
    val content: List<TaxInfo>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int,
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
    val address: String?,
) : Parcelable

data class SearchPersonalTaxDomainEntity(
    val content: List<TaxInfoDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0,
) {
    @Parcelize
    data class TaxInfoDomainEntity(
        val registeredAddress: String = "",
        val contactEmail: String = "",
        val contactPhone: String = "",
        val taxOffice: String = "",
        val status: String = "",
        val createdAt: String = "",
        val updatedAt: String = "",
        val id: String = "",
        val fullName: String = "",
        val taxNumber: String = "",
        val identityNumber: String = "",
        val birthDate: String = "",
        val gender: Int = 0,
        val address: String = "",
    ): Parcelable
}

fun SearchPersonalTaxResponse.toDomainEntity(): SearchPersonalTaxDomainEntity {
    return SearchPersonalTaxDomainEntity(
        content = this.data?.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.data?.total ?: 0,
        page = this.data?.page ?: 0,
        size = this.data?.size ?: 0,
        totalPages = this.data?.totalPages ?: 0
    )
}

fun TaxInfo.toDomainEntity(): SearchPersonalTaxDomainEntity.TaxInfoDomainEntity {
    return SearchPersonalTaxDomainEntity.TaxInfoDomainEntity(
        registeredAddress = this.registeredAddress.orEmpty(),
        contactEmail = this.contactEmail.orEmpty(),
        contactPhone = this.contactPhone.orEmpty(),
        taxOffice = this.taxOffice.orEmpty(),
        status = this.status.orEmpty(),
        createdAt = this.createdAt.orEmpty(),
        updatedAt = this.updatedAt.orEmpty(),
        id = this.id.orEmpty(),
        fullName = this.fullName.orEmpty(),
        taxNumber = this.taxNumber.orEmpty(),
        identityNumber = this.identityNumber.orEmpty(),
        birthDate = this.birthDate.orEmpty(),
        gender = this.gender ?: 0,
        address = this.address.orEmpty()
    )
}