package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class GetFavoriteContactsResponse(
    val data: Data,
    val code: Long,
    val message: String,
    val success: Boolean,
)

data class Data(
    val content: List<Content>,
    val total: Long,
    val page: Long,
    val size: Long,
    val totalPages: Long,
)

data class Content(
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val address: String,
    val company: String,
    val birthday: String,
    val note: String,
    val blocked: Boolean,
    val favorite: Boolean,
)