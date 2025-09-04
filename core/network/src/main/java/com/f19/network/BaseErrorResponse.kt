package com.f19.network

import com.google.gson.annotations.SerializedName

data class BaseErrorResponse(
    @SerializedName("code")
    val statusCode: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("error")
    val error: String?
)