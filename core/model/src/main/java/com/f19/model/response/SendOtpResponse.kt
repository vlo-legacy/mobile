package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SendOtpResponse(
    val code:Int? = null,
    val id: Double? = null,
    val message: String? = null,
    val sessionToken: String? = null
) : Parcelable