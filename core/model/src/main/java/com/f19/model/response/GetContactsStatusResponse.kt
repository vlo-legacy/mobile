package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetContactsStatusResponse(
    @SerializedName("data")
    val data: ContactsStatusData,
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)

data class ContactsStatusData(
    @SerializedName("skipUpdateIds")
    val skipUpdateIds: List<String>
)
