package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CreateNameResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("data")
    val data: String?,
    @SerializedName("result_metadata")
    val resultMetadata: String?,
    @SerializedName("message")
    val message: String?
)

data class CreateNameDomainEntity(
    val code: Int = 0,
    val data: String = "",
    val resultMetadata: String = "",
    val message: String = ""
)

fun CreateNameResponse.toDomainEntity(): CreateNameDomainEntity {
    return CreateNameDomainEntity(
        code = this.code ?: 0,
        data = this.data ?: "",
        resultMetadata = this.resultMetadata ?: "",
        message = this.message ?: ""
    )
}
