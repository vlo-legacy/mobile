package com.f19.auth.create_name_screen

data class RegisterArgs(
    val phoneNumber: String = "",
    val otp: String = "",
    val flowId: String = ""
)