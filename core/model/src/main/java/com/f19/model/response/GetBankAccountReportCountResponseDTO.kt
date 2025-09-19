package com.f19.model.response


import com.google.gson.annotations.SerializedName

data class GetBankAccountReportCountResponseDTO(
    @SerializedName("data")
    val nestedData: Data?,
) {
    data class Data(
        @SerializedName("content")
        val content: Int?
    )
}

data class CountBankAccountReportDomainEntity(
    val count: Int
)

fun GetBankAccountReportCountResponseDTO.toDomainEntity(): CountBankAccountReportDomainEntity {
    return CountBankAccountReportDomainEntity(
        count = this.nestedData?.content ?: 0
    )
}