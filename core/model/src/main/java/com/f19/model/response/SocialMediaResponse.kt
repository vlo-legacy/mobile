package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SocialMediaResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: SocialMediaData? = null
) : BaseResponse, Parcelable {
    constructor(data: SocialMediaData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class SocialMediaData(
    val content: List<SocialMediaItem>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
) : Parcelable

@Parcelize
data class SocialMediaItem(
    val id: String,
    val name: String,
    val code: String,
    val description: String,
    val iconUrl: String,
    val status: String
) : Parcelable