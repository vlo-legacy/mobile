package com.f19.model.response
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CheckPhoneResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: CheckPhoneData? = null
) : BaseResponse {

    constructor(data: CheckPhoneData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class CheckPhoneData(
    val userId: String,
    val sessionToken: String?,
    val message: String?,
    val step: String,
    val transactionId: String
) : Parcelable
