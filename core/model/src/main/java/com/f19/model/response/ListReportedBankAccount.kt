package com.f19.model.response


import com.google.gson.annotations.SerializedName

data class ListReportedBankAccountResponseDTO(
    @SerializedName("data")
    val nestedData: ListReportedBankAccountData?,
) {
    data class ListReportedBankAccountData(
        @SerializedName("content")
        val content: List<ReportedBankAccountDTO>?,
    )
}

data class ReportedBankAccountDTO(
    @SerializedName("account_name")
    val accountName: String?,
    @SerializedName("account_number")
    val accountNumber: String?,
    @SerializedName("bank_code")
    val bankCode: String?,
    @SerializedName("bank_id")
    val bankId: String?,
    @SerializedName("bank_image_url")
    val bankImageUrl: String?,
    @SerializedName("bank_name")
    val bankName: String?,
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("id")
    val id: String?,
    @SerializedName("classification")
    val classification: String?,
    @SerializedName("country_code")
    val countryCode: String?,
    @SerializedName("is_reported")
    val isReported: Boolean?,
    @SerializedName("verified")
    val verified: Boolean?,
)

data class ListReportedBankAccountDomainEntity(
    val content: List<ReportedBankAccountDomainEntity>,
)

data class ReportedBankAccountDomainEntity(
    val accountName: String,
    val accountNumber: String,
    val bankCode: String,
    val bankId: String,
    val bankImageUrl: String,
    val bankName: String,
    val createdAt: String,
    val id: String,
    val classification: Classification,
    val countryCode: String = "vn",
    val isReported: Boolean,
    val verified: Boolean,
) {
    enum class Classification(val value: Int) {
        NORMAL(0),
        SPAM(1),
        SCAM(2),
        SUSPICIOUS(3),
        UNKNOW(4);

        companion object Companion {
            fun fromInt(value: Int): Classification {
                return entries.firstOrNull { it.value == value } ?: NORMAL
            }
        }
    }
}

fun ListReportedBankAccountResponseDTO.toDomainEntity() = ListReportedBankAccountDomainEntity(
    content = this.nestedData?.content?.map { it.toDomainEntity() } ?: emptyList()
)

fun ReportedBankAccountDTO.toDomainEntity() = ReportedBankAccountDomainEntity(
    accountName = this.accountName.orEmpty(),
    accountNumber = this.accountNumber.orEmpty(),
    bankCode = this.bankCode.orEmpty(),
    bankId = this.bankId.orEmpty(),
    bankImageUrl = this.bankImageUrl.orEmpty(),
    bankName = this.bankName.orEmpty(),
    createdAt = this.createdAt.orEmpty(),
    id = this.id.orEmpty(),
    classification = ReportedBankAccountDomainEntity.Classification.fromInt(this.classification?.toIntOrNull() ?: 0),
    countryCode = this.countryCode.orEmpty(),
    isReported = this.isReported ?: false,
    verified = this.verified ?: false,
)
