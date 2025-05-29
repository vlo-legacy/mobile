package com.f19.model.response

data class VerifyOtpResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: VerifyOtpData? = null
) : BaseResponse {
//     Constructor phụ
    constructor(data: VerifyOtpData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

data class VerifyOtpData(
    val userId: String,
    val otpMethod: String,
    val otpStep: String
)