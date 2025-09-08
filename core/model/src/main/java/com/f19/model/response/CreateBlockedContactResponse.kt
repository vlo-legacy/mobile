package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CreateBlockedContactResponse(
    @SerializedName("data")
    val data: BlockedContact?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class CreateBlockedContactDomainEntity(
    val data: BlockedContactDomainEntity = BlockedContactDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

fun CreateBlockedContactResponse.toDomainEntity(): CreateBlockedContactDomainEntity {
    return CreateBlockedContactDomainEntity(
        data = this.data?.toDomainEntity() ?: BlockedContactDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}