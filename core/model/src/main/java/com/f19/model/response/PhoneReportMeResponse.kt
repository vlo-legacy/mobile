package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class PhoneReportMeResponse(
    val data: PhoneReportMeData?,
    val code: Int?,
    val message: String?,
    val success: Boolean?
)

data class PhoneReportMeData(
    val content: PhoneReportItem?
)

data class PhoneReportMeDomainEntity(
    val data: PhoneReportMeDataDomainEntity = PhoneReportMeDataDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class PhoneReportMeDataDomainEntity(
    val content: PhoneReportItemDomainEntity = PhoneReportItemDomainEntity()
)

fun PhoneReportMeResponse.toDomainEntity(): PhoneReportMeDomainEntity {
    return PhoneReportMeDomainEntity(
        data = this.data?.toDomainEntity() ?: PhoneReportMeDataDomainEntity() ,
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun PhoneReportMeData.toDomainEntity(): PhoneReportMeDataDomainEntity {
    return PhoneReportMeDataDomainEntity(
        content = this.content?.toDomainEntity() ?: PhoneReportItemDomainEntity()
    )
}