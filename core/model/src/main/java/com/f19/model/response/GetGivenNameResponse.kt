package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetGivenNameResponse(
    @SerializedName("data")
    val data: String?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class GetGivenNameDomainEntity(
    val data: String = "",
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

fun GetGivenNameResponse.toDomainEntity(): GetGivenNameDomainEntity {
    return GetGivenNameDomainEntity(
        data = this.data ?: "",
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}