package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CreateFavoriteContactResponse(
    @SerializedName("code")
    val code: Int,
    @SerializedName("data")
    val `data`: FavoriteContact,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)

data class FavoriteContact(
    @SerializedName("avatar")
    val avatar: String?,
    @SerializedName("birthday")
    val birthday: String?,
    @SerializedName("blocked")
    val blocked: Boolean?,
    @SerializedName("company")
    val company: String?,
    @SerializedName("contactId")
    val contactId: String?,
    @SerializedName("department")
    val department: String?,
    @SerializedName("favorite")
    val favorite: Boolean?,
    @SerializedName("favoriteRating")
    val favoriteRating: String?,
    @SerializedName("fileAs")
    val fileAs: String?,
    @SerializedName("givenName")
    val givenName: String?,
    @SerializedName("id")
    val id: String,
    @SerializedName("photo")
    val photo: String?,
    @SerializedName("primaryPhone")
    val primaryPhone: String?,
    @SerializedName("title")
    val title: String?,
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
    val photo: String = "",
    val blocked: Boolean = false,
    val favorite: Boolean = false
)

fun CreateFavoriteContactResponse.toDomainEntity(): CreateFavoriteContactDomainEntity {
    return CreateFavoriteContactDomainEntity(
        data = this.data.toDomainEntity(),
        code = this.code,
        message = this.message,
        success = this.success
    )
}

fun FavoriteContact.toDomainEntity(): FavoriteContactDomainEntity {
    return FavoriteContactDomainEntity(
        id = this.id,
        name = this.fileAs?: "",
        givenName = this.givenName?:"",
        phone = this.primaryPhone?: "",
        email = "",
        address = "",
        company = this.company?: "",
        birthday = this.birthday?: "",
        note = "",
        photo=this.photo?: "",
        blocked = this.blocked?: false,
        favorite = this.favorite?: false,
    )
}
