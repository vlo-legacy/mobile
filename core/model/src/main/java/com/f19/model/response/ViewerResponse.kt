package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ViewerResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: ViewerData? = null
) : BaseResponse, Parcelable {
    constructor(data: ViewerData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class ViewerData(
    val content: List<Viewer> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val size: Int = 0,
    val totalPages: Int = 0
) : Parcelable

@Parcelize
data class Viewer(
    val userId: String,
    val phone: String? = null,
    val name: String? = null,
    val viewedAt: String?,
    val timestamp: String
) : Parcelable