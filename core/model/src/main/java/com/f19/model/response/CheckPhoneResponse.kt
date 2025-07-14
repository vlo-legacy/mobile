package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CheckPhoneResponse(
    val data: CheckPhoneData? = null,
    val resultMetadata: Any? = null // Có thể thay bằng kiểu cụ thể nếu cần
)

@Parcelize
data class CheckPhoneData(
    val exists: Boolean
) : Parcelable