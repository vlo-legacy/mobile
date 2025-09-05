package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class PhoneReportsResponse(
    @SerializedName("data")
    val data: PhoneReportsData?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class PhoneReportsData(
    @SerializedName("content")
    val content: List<PhoneReportItem>?,
    @SerializedName("total")
    val total: Int?,
    @SerializedName("page")
    val page: Int?,
    @SerializedName("size")
    val size: Int?,
    @SerializedName("totalPages")
    val totalPages: Int?
)

data class PhoneReportItem(
    @SerializedName("id")
    val id: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("suggest_name")
    val suggestName: String?,
    @SerializedName("report_type")
    val reportType: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("reporter_user_id")
    val reporterUserId: String?,
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("annoyance_code")
    val annoyanceCode: String?,
    @SerializedName("annoyance_severity")
    val annoyanceSeverity: Int?
)

data class PhoneReportsDomainEntity(
    val data: PhoneReportsDataDomainEntity = PhoneReportsDataDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class PhoneReportsDataDomainEntity(
    val content: List<PhoneReportItemDomainEntity> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
)

data class PhoneReportItemDomainEntity(
    val id: String = "",
    val phone: String = "",
    val suggestName: String = "",
    val reportType: String = "",
    val description: String = "",
    val reporterUserId: String = "",
    val createdAt: String = "",
    val annoyanceCode: String = "",
    val annoyanceSeverity: Int = 0
)

fun PhoneReportsResponse.toDomainEntity(): PhoneReportsDomainEntity {
    return PhoneReportsDomainEntity(
        data = this.data?.toDomainEntity() ?: PhoneReportsDataDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun PhoneReportsData.toDomainEntity(): PhoneReportsDataDomainEntity {
    return PhoneReportsDataDomainEntity(
        content = this.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.total ?: 0,
        page = this.page ?: 0,
        size = this.size ?: 0,
        totalPages = this.totalPages ?: 0
    )
}

fun PhoneReportItem.toDomainEntity(): PhoneReportItemDomainEntity {
    return PhoneReportItemDomainEntity(
        id = this.id ?: "",
        phone = this.phone ?: "",
        suggestName = this.suggestName ?: "",
        reportType = this.reportType ?: "",
        description = this.description ?: "",
        reporterUserId = this.reporterUserId ?: "",
        createdAt = this.createdAt ?: "",
        annoyanceCode = this.annoyanceCode ?: "",
        annoyanceSeverity = this.annoyanceSeverity ?: 0
    )
}
