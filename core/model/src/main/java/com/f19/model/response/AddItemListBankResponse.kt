package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class AddItemListBankResponse(
    @SerializedName("code")
    val code: Int? ,

    @SerializedName("message")
    val message: String?,

    @SerializedName("success")
    val success: Boolean?,

//    @SerializedName("data")
//    val data: String?
)

data class AddItemListBankEntity(
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false,
)

fun AddItemListBankResponse.toDomainEntity(): AddItemListBankEntity {
    return AddItemListBankEntity(
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false,
    )
}