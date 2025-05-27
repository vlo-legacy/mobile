package com.f19.auth.login_screen.check_otp_screen.ui

data class  OtpCheckScreenState (
    val code: List<Int?> = (1..6).map { null },
    val focusedIndex: Int? = null,
    val isValid: Boolean? = null
)

