package com.f19.auth.login_screen.check_otp_screen.ui.state

import com.f19.model.response.VerifyOtpData

data class  OtpCheckScreenState (
    val code: List<Int?> = (1..5).map { null },
    val focusedIndex: Int? = null,
    val isValid: Boolean? = null,
    val isLoading: Boolean = false, // Thêm trạng thái loading
    val error: String? = null,     // Thêm trạng thái lỗi
    val status: String? = null,
    val successMessage: String? = null, //
    val verifyOtpData: VerifyOtpData? =null

)