package com.f19.model.request

import com.google.gson.annotations.SerializedName

data class CreateNameRequest(
    @SerializedName("phoneNumber")
    val phoneNumber: String,
    @SerializedName("fullName")
    val fullName: String,
    val idCreate: String // Dùng cho URL, không gửi trong body
)