package com.f19.model.response

data class CreateFavoriteContactResponse(
    val data: FavoriteContact,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class FavoriteContact(
    val id: String,
    val name: String?,
    val givenName: String?,
    val phone: String?,
    val email: String?,
    val address: String?,
    val company: String?,
    val birthday: String?,
    val note: String?,
    val blocked: Boolean,
    val favorite: Boolean
) 