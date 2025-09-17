package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetBlockedCountriesResponse(
    @SerializedName("data")
    val data: BlockedCountriesData?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class BlockedCountriesData(
    @SerializedName("content")
    val content: List<BlockedCountryItem>?,
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class BlockedCountryItem(
    @SerializedName("id")
    val id: String?,
    @SerializedName("countryCode")
    val countryCode: String?,
    @SerializedName("phoneCode")
    val phoneCode: String?,
    @SerializedName("countryName")
    val countryName: String?,
    @SerializedName("createdAt")
    val createdAt: String?,
    @SerializedName("updatedAt")
    val updatedAt: String?
)

data class GetBlockedCountriesDomainEntity(
    val data: BlockedCountriesDataDomainEntity = BlockedCountriesDataDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class BlockedCountriesDataDomainEntity(
    val content: List<BlockedCountryItemDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class BlockedCountryItemDomainEntity(
    val id: String = "",
    val countryCode: String = "",
    val phoneCode: String = "",
    val countryName: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
)

fun GetBlockedCountriesResponse.toDomainEntity(): GetBlockedCountriesDomainEntity {
    return GetBlockedCountriesDomainEntity(
        data = this.data?.toDomainEntity() ?: BlockedCountriesDataDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun BlockedCountriesData.toDomainEntity(): BlockedCountriesDataDomainEntity {
    return BlockedCountriesDataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun BlockedCountryItem.toDomainEntity(): BlockedCountryItemDomainEntity {
    return BlockedCountryItemDomainEntity(
        id = this.id ?: "",
        countryCode = this.countryCode ?: "",
        phoneCode = this.phoneCode ?: "",
        countryName = this.countryName ?: "",
        createdAt = this.createdAt ?: "",
        updatedAt = this.updatedAt ?: ""
    )
}
