package com.f19.model.response

data class PhoneReportCountResponse(
    val data: PhoneReportCountData? = null,
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class PhoneReportCountData(
    val content: Int = 0
)