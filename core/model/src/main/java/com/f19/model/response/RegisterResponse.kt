package com.f19.model.response

data class RegisterResponse(
    val code: Int,
    val msg: String,
    val data: RegisterData?
)

data class RegisterData(
    val userId: String,
    val otpMethod: String,
    val otpStep: String
)