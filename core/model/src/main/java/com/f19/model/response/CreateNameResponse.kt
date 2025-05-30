package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CreateNameResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: CreateNameData? = null
) : BaseResponse {

    constructor(data: CreateNameData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class CreateNameData(
    val userId: String,
    val token: String,
    val expires: String
) : Parcelable