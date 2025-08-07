package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class RemoveFavoriteContactResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: String? = null
) : BaseResponse, Parcelable {
    constructor(data: String? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
} 