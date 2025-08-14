package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class PhoneReportsResponse(
    val data: PhoneReportsData? = null,
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class PhoneReportsData(
    val content: List<PhoneReportItem> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 10,
    val totalPages: Int = 0
)

data class PhoneReportItem(
    val id: String,
    val phone: String,
    @SerializedName("suggest_name") val suggestName: String?,
    @SerializedName("report_type") val reportType: String?,
    val description: String?,
    @SerializedName("reporter_user_id") val reporterUserId: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("annoyance_code") val annoyanceCode: String?,
    @SerializedName("annoyance_severity") val annoyanceSeverity: Int?
)