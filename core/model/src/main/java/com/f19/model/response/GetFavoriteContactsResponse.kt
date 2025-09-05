package com.f19.model.response

import com.google.gson.annotations.SerializedName


data class GetFavoriteContactsResponse(
    @SerializedName("data")
    val data: Data?,
    @SerializedName("code")
    val code: Long?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class Data(
    @SerializedName("content")
    val content: List<Content>?,
    @SerializedName("total")
    val total: Long?,
    @SerializedName("page")
    val page: Long?,
    @SerializedName("size")
    val size: Long?,
    @SerializedName("totalPages")
    val totalPages: Long?
)

data class Content(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("givenName")
    val givenName: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("address")
    val address: String?,
    @SerializedName("company")
    val company: String?,
    @SerializedName("birthday")
    val birthday: String?,
    @SerializedName("note")
    val note: String?,
    @SerializedName("blocked")
    val blocked: Boolean?,
    @SerializedName("favorite")
    val favorite: Boolean?
)

data class GetFavoriteContactsDomainEntity(
    val data: DataDomainEntity = DataDomainEntity(),
    val code: Long = 0L,
    val message: String = "",
    val success: Boolean = false
)

data class DataDomainEntity(
    val content: List<ContentDomainEntity> = emptyList(),
    val total: Long = 0L,
    val page: Long = 0L,
    val size: Long = 0L,
    val totalPages: Long = 0L
)

data class ContentDomainEntity(
    val id: String = "",
    val name: String = "",
    val givenName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val company: String = "",
    val birthday: String = "",
    val note: String = "",
    val blocked: Boolean = false,
    val favorite: Boolean = false
)

fun GetFavoriteContactsResponse.toDomainEntity(): GetFavoriteContactsDomainEntity {
    return GetFavoriteContactsDomainEntity(
        data = this.data?.toDomainEntity() ?: DataDomainEntity(),
        code = this.code ?: 0L,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun Data.toDomainEntity(): DataDomainEntity {
    return DataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0L,
        page = this.page ?: 0L,
        size = this.size ?: 0L,
        totalPages = this.totalPages ?: 0L
    )
}

fun Content.toDomainEntity(): ContentDomainEntity {
    return ContentDomainEntity(
        id = this.id ?: "",
        name = this.name ?: "",
        givenName = this.givenName ?: "",
        phone = this.phone ?: "",
        email = this.email ?: "",
        address = this.address ?: "",
        company = this.company ?: "",
        birthday = this.birthday ?: "",
        note = this.note ?: "",
        blocked = this.blocked ?: false,
        favorite = this.favorite ?: false
    )
}