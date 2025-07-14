package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class GetCountryResponse(
    val data: GetCountryData? = null
)

@Parcelize
data class GetCountryData(
    val content: List<Country> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
) : Parcelable

@Parcelize
data class Country(
    val id: String,
    val name: String,
    val code: String,
    val phoneCode: String,
    val imageUrl: String,
    val status: String
) : Parcelable