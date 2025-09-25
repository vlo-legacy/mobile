package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetCountryResponse(
    @SerializedName("data")
    val data: GetCountryData?
)

data class GetCountryData(
    @SerializedName("content")
    val content: List<Country>?,
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class Country(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("code")
    val code: String?,
    @SerializedName("phoneCode")
    val phoneCode: String?,
    @SerializedName("imageUrl")
    val imageUrl: String?,
    @SerializedName("status")
    val status: String?
)

data class GetCountryDomainEntity(
    val data: GetCountryDomainData = GetCountryDomainData()
)

data class GetCountryDomainData(
    val content: List<CountryDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class CountryDomainEntity(
    val id: String = "",
    val name: String = "",
    val code: String = "",
    val phoneCode: String = "",
    val imageUrl: String = "",
    val status: String = ""
)

fun GetCountryResponse.toDomainEntity(): GetCountryDomainEntity {
    return GetCountryDomainEntity(
        data = this.data?.toDomainEntity() ?: GetCountryDomainData()
    )
}

fun GetCountryData.toDomainEntity(): GetCountryDomainData {
    return GetCountryDomainData(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun Country.toDomainEntity(): CountryDomainEntity {
    return CountryDomainEntity(
        id = this.id ?: "",
        name = this.name ?: "",
        code = this.code ?: "",
        phoneCode = this.phoneCode ?: "",
        imageUrl = this.imageUrl ?: "",
        status = this.status ?: ""
    )
}

data class CountryData(
    val imageUrl: String,
    val name: String,
    val code: String,
    val regionCode: String,
)