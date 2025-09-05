package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CheckTokenResponse(
    @SerializedName("data")
    val data: Any?,
    @SerializedName("resultMetadata")
    val resultMetadata: String?
)

data class DeleteTokenResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("data")
    val data: Any?,
    @SerializedName("resultMetadata")
    val resultMetadata: String?
)