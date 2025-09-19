package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class ListReportOfBankAccountResponseDTO(
    @SerializedName("data")
    val nestedData: ListReportOfBankAccountData?,
) {
    data class ListReportOfBankAccountData(
        @SerializedName("content")
        val content: List<Report>?,
    ) {
        data class Report(
            @SerializedName("avatar")
            val avatar: String?,
            @SerializedName("created_at")
            val createdAt: String?,
            @SerializedName("description")
            val description: String?,
            @SerializedName("full_name")
            val fullName: String?,
            @SerializedName("status")
            val status: Int?,
            @SerializedName("user_id_reported")
            val userIdReported: String?,
        )
    }
}

data class ListReportOfBankAccountDomainEntity(
    val content: List<ReportOfBankAccountDomainEntity>,
)

data class ReportOfBankAccountDomainEntity(
    val avatar: String,
    val createdAt: String,
    val description: String,
    val fullName: String,
    val status: Status,
    val userIdReported: String,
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

fun ListReportOfBankAccountResponseDTO.toDomainEntity() =
    ListReportOfBankAccountDomainEntity(
        content = this.nestedData?.content?.map { it.toDomainEntity() } ?: emptyList()
    )

fun ListReportOfBankAccountResponseDTO.ListReportOfBankAccountData.Report.toDomainEntity() =
    ReportOfBankAccountDomainEntity(
        avatar = avatar.orEmpty(),
        createdAt = createdAt.orEmpty(),
        description = description.orEmpty(),
        fullName = fullName.orEmpty(),
        status = ReportOfBankAccountDomainEntity.Status.fromInt(status ?: 0),
        userIdReported = userIdReported.orEmpty(),
    )