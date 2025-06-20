package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
data class SettingBlockResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: SettingBlockData? = null
) : BaseResponse {
    constructor(data: SettingBlockData? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}

@Parcelize
data class SettingBlockData(
    val id: String? = null,
    val userId: String? = null,
    val protectionLevel: String? = null,
    val blockNonContacts: Boolean? = null,
    val blockForeignNumbers: Boolean? = null,
    val blockUnknownNumbers: Boolean? = null
) : Parcelable