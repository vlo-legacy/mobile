package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class NotificationResponse(
    @SerializedName("data")
    val data: String,
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)

data class NotificationDomainEntity(
    val data: String = "",
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

fun NotificationResponse.toDomainEntity(): NotificationDomainEntity {
    return NotificationDomainEntity(
        data = this.data,
        code = this.code,
        message = this.message,
        success = this.success
    )
}
