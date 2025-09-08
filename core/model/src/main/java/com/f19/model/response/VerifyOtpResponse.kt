package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
data class VerifyOtpResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: VerifyOtpData? = null
) : BaseResponse {
    constructor(data: VerifyOtpData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}
@Parcelize
data class VerifyOtpData(
    val userId: String,
    val sessionToken: String,
    val message: String,
    val step: String,
    val transactionId: String?,
    val token: String?,
    val expires: String?
) : Parcelable


data class VerifyOtpResponseDomainEntity(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: VerifyOtpData? = null
) : BaseResponse {
    constructor(data: VerifyOtpData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}