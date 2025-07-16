package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CheckTokenResponse(
    val data: Any? = null,
    val resultMetadata: String? = null
)

data class DeleteTokenResponse(
    val code: Int? = null,
    val data: Any? = null,
    val resultMetadata: String? = null
)