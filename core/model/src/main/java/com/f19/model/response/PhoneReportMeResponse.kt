package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class PhoneReportMeResponse(
    val data: PhoneReportMeData? = null,
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class PhoneReportMeData(
    val content: PhoneReportItem? = null
)