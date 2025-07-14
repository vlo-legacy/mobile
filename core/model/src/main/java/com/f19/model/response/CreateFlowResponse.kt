package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CreateFlowResponse(
    val id: String
) : Parcelable