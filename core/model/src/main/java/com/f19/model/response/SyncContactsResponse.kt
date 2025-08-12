package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class SyncContactsResponse(
    @SerializedName("data")
    val data: Int,
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)
