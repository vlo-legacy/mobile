package com.f19.model.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SendOtpResponse(
    val code: Int? = null,
    val id: Double? = null,
    val message: String? = null,
    val idCreate: String? = null,
    @SerializedName("session_token")
    val sessionToken: String? = null,
    @SerializedName("session")
    val session: Session? = null
) : Parcelable