package com.f19.auth.check_otp_screen.ui.event

sealed class OtpCheckScreenEvent {
    data class OtpDigitChanged(val digit: Int?, val index: Int) : OtpCheckScreenEvent()
    data class FocusChanged(val index: Int) : OtpCheckScreenEvent()
    object KeyboardBackPressed : OtpCheckScreenEvent()
    object ConfirmClicked : OtpCheckScreenEvent()
    object ResendOtpClicked : OtpCheckScreenEvent()
}