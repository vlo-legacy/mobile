package com.f19.auth.check_phone

data class OtpVerificationArgs(
    val phoneNumber: String = "",
    val flowId: String = "",
    val authType: AuthType
)

enum class AuthType {
    LOGIN,
    REGISTER
}