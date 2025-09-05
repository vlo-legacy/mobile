package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class PhoneReportCountResponse(
    @SerializedName("data")
    val data: PhoneReportCountData?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class PhoneReportCountData(
    @SerializedName("content")
    val content: Int?
)

data class PhoneReportCountDomainEntity(
    val data: PhoneReportCountDataDomainEntity = PhoneReportCountDataDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class PhoneReportCountDataDomainEntity(
    val content: Int = 0
)

fun PhoneReportCountResponse.toDomainEntity(): PhoneReportCountDomainEntity {
    return PhoneReportCountDomainEntity(
        data = this.data?.toDomainEntity() ?: PhoneReportCountDataDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun PhoneReportCountData.toDomainEntity(): PhoneReportCountDataDomainEntity {
    return PhoneReportCountDataDomainEntity(
        content = this.content ?: 0
    )
}
