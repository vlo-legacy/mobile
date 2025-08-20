package com.f19.report_phone.ui.state

data class ReportPhoneState(
    val phoneNumber: String = "",
    val selectedEmotion: Int = 0,
    val selectedDisturbanceType: Int = 0,
    val suggestedName: String = "Quân ăn cướp",
    val comment: String = "Đừng nghe máy",
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val isSuccess: Boolean = false
) 