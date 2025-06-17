package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SendOtpResponse(
    val id: Double? = null, // ID của response, có thể null
    val message: String? = null // Message liên quan đến việc gửi OTP, có thể null
) : Parcelable