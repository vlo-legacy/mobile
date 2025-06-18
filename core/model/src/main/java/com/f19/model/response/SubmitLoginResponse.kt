package com.f19.model.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SubmitLoginResponse(
    val code: Int? = null,
    val id: Double? = null,
    val message: String? = null,
    val idCreate: String? = null,
    @SerializedName("session_token")
    val sessionToken: String? = null,
    @SerializedName("identity")
    val identity: Identity? = null,
) : Parcelable