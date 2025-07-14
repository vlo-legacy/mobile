package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CreateNameResponse(
    var code: Int? = null,
    val data: String? = null,
    val resultMetadata: String? = null,
    val message: String? = null
) : Parcelable
