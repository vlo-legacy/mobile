package com.f19.report_phone_log.ui.state

import com.f19.model.response.PhoneReportItem

enum class Seg { ALL_REPORT, MY_REPORT }

data class ReportPhoneLogScreenState(
    val segFilter: Seg = Seg.ALL_REPORT,
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val phone: String = "",
    val myReport: PhoneReportItem? = null,
    val reports: List<PhoneReportItem> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 10,
    val totalPages: Int = 0,
) 