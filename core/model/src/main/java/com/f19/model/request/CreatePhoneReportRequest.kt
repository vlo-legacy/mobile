package com.f19.model.request

import com.google.gson.annotations.SerializedName

data class CreatePhoneReportRequest(
    @SerializedName("annoyance_code")
    val annoyanceCode: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("report_type")
    val reportType: String,
    @SerializedName("suggest_name")
    val suggestName: String
) 