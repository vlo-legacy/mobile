package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class SearchBusinessTaxResponse(
    val data: SearchBusinessTaxData?,
    val code: Int?,
    val message: String?,
    val success: Boolean?
)

data class SearchBusinessTaxData(
    val content: List<BusinessTaxInfo>?,
    val total: Int?,
    val page: Int?,
    val size: Int?,
    val totalPages: Int?
)
@Parcelize
data class BusinessTaxInfo(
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
    val establishmentDate: String?
) : Parcelable

data class SearchBusinessTaxDomainEntity(
    val content: List<BusinessTaxInfoDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
) {
    @Parcelize
    data class BusinessTaxInfoDomainEntity(
        val registeredAddress: String = "",
        val contactEmail: String = "",
        val contactPhone: String = "",
        val taxOffice: String = "",
        val status: String = "",
        val createdAt: String = "",
        val updatedAt: String = "",
        val id: String = "",
        val businessName: String = "",
        val taxNumber: String = "",
        val businessType: String = "",
        val legalRepresentative: String = "",
        val establishmentDate: String = ""
    ): Parcelable
}

fun SearchBusinessTaxResponse.toDomainEntity(): SearchBusinessTaxDomainEntity {
    return SearchBusinessTaxDomainEntity(
        content = this.data?.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.data?.total ?: 0,
        page = this.data?.page ?: 0,
        size = this.data?.size ?: 0,
        totalPages = this.data?.totalPages ?: 0
    )
}

fun BusinessTaxInfo.toDomainEntity(): SearchBusinessTaxDomainEntity.BusinessTaxInfoDomainEntity {
    return SearchBusinessTaxDomainEntity.BusinessTaxInfoDomainEntity(
        registeredAddress = this.registeredAddress.orEmpty(),
        contactEmail = this.contactEmail.orEmpty(),
        contactPhone = this.contactPhone.orEmpty(),
        taxOffice = this.taxOffice.orEmpty(),
        status = this.status.orEmpty(),
        createdAt = this.createdAt.orEmpty(),
        updatedAt = this.updatedAt.orEmpty(),
        id = this.id.orEmpty(),
        businessName = this.businessName.orEmpty(),
        taxNumber = this.taxNumber.orEmpty(),
        businessType = this.businessType.orEmpty(),
        legalRepresentative = this.legalRepresentative.orEmpty(),
        establishmentDate = this.establishmentDate.orEmpty()
    )
}