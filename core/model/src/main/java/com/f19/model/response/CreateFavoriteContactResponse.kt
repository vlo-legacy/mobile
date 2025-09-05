package com.f19.model.response

import com.google.gson.annotations.SerializedName


data class CreateFavoriteContactResponse(
    @SerializedName("data")
    val data: FavoriteContact?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class FavoriteContact(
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

data class CreateFavoriteContactDomainEntity(
    val data: FavoriteContactDomainEntity = FavoriteContactDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class FavoriteContactDomainEntity(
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

fun CreateFavoriteContactResponse.toDomainEntity(): CreateFavoriteContactDomainEntity {
    return CreateFavoriteContactDomainEntity(
        data = this.data?.toDomainEntity() ?: FavoriteContactDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun FavoriteContact.toDomainEntity(): FavoriteContactDomainEntity {
    return FavoriteContactDomainEntity(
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