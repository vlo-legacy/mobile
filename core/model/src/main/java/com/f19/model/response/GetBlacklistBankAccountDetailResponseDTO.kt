package com.f19.model.response


import com.google.gson.annotations.SerializedName

data class GetBlacklistBankAccountDetailResponseDTO(
    @SerializedName("data")
    val nestedData: Data?,
) {
    data class Data(
        @SerializedName("content")
        val content: ReportedBankAccountDTO?,
    )
}

fun GetBlacklistBankAccountDetailResponseDTO.toDomainEntity(): ReportedBankAccountDomainEntity =
    this.nestedData?.content?.toDomainEntity() ?: ReportedBankAccountDomainEntity(
        accountName = "",
        accountNumber = "",
        bankCode = "",
        bankId = "",
        bankImageUrl = "",
        bankName = "",
        createdAt = "",
        id = "",
        classification = ReportedBankAccountDomainEntity.Classification.NORMAL,
        countryCode = "vn",
        isReported = false,
        verified = false,
    )