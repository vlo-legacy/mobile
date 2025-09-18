package com.f19.model.response


import com.google.gson.annotations.SerializedName

data class ListReportedBankAccountResponseDTO(
    @SerializedName("data")
    val nestedData: ListReportedBankAccountData?,
) {
    data class ListReportedBankAccountData(
        @SerializedName("content")
        val content: List<ReportedBankAccountDTO>?,
    ) {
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
            @SerializedName("status")
            val status: Int?,
        )
    }
}

data class ListReportedBankAccountDomainEntity(
    val content: List<ReportedBankAccountDomainEntity>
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
    val status: Status,
) {
    enum class Status(val value: Int?) {
        PENDING(0),
        RESOLVED(1);

        companion object {
            fun fromInt(value: Int): Status {
                return entries.firstOrNull { it.value == value } ?: PENDING
            }
        }
    }
}

fun ListReportedBankAccountResponseDTO.toDomainEntity() = ListReportedBankAccountDomainEntity(
    content = this.nestedData?.content?.map { it.toDomainEntity() } ?: emptyList()
)

fun ListReportedBankAccountResponseDTO.ListReportedBankAccountData.ReportedBankAccountDTO.toDomainEntity() = ReportedBankAccountDomainEntity(
    accountName = this.accountName.orEmpty(),
    accountNumber = this.accountNumber.orEmpty(),
    bankCode = this.bankCode.orEmpty(),
    bankId = this.bankId.orEmpty(),
    bankImageUrl = this.bankImageUrl.orEmpty(),
    bankName = this.bankName.orEmpty(),
    createdAt = this.createdAt.orEmpty(),
    id = this.id.orEmpty(),
    status = ReportedBankAccountDomainEntity.Status.fromInt(this.status ?: 0),
)