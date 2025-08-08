package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CreatePhoneReportResponse(
    @SerializedName("data")
    val data: PhoneReportData,
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)

data class PhoneReportData(
    @SerializedName("content")
    val content: PhoneReportContent
)

data class PhoneReportContent(
    @SerializedName("id")
    val id: String,
    @SerializedName("phone")
    val phone: String,
    @SerializedName("suggest_name")
    val suggestName: String,
    @SerializedName("report_type")
    val reportType: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("reporter_user_id")
    val reporterUserId: String,
    @SerializedName("created_at")
    val createdAt: String
) 