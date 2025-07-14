package com.f19.auth.check_otp_screen.ui.state

import com.f19.model.response.SendOtpResponse
import com.f19.model.response.SubmitLoginResponse
import com.f19.model.response.VerifyOtpData

data class OtpCheckScreenState(
    val code: List<Int?> = List(5) { null }, // Danh sách 5 chữ số OTP
    val focusedIndex: Int? = null,           // Vị trí ô đang được focus
    val isContinueEnabled: Boolean = false,  // Trạng thái bật/tắt nút "Xác nhận"
    val isLoading: Boolean = false,         // Trạng thái loading
    val error: String? = null,              // Thông báo lỗi
    val successMessage: String? = null,     // Thông báo thành công
    val verifyOtpData: VerifyOtpData? = null,
    val checkOtpResponse: SendOtpResponse? = null,
    val checkOtpLoginResponse: SubmitLoginResponse? = null
)