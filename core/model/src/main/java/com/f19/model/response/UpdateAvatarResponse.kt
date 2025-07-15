package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UpdateAvatarResponse(
    override val code: Int,
    override val message: String,
    override val success: Boolean,
    val data: String? = null // Đường dẫn file ảnh, ví dụ: "/v1/file?filePath=avatar/8f2a784a-2b10-48c5-9d46-0b8f61ee0539.svg"
) : BaseResponse, Parcelable {
    constructor(data: String? = null) : this(
        code = 0,
        message = "",
        success = false,
        data = data
    )
}
data class AddItemListBankParam(
    val accountNumber: String? = null,
    val bankCode: String? = null, // Ví dụ: "TCB, VIB, ACB"
    val accountName: String? = null
)
data class EditItemListBankParam(
    val id: String,
    val bankCode: String,
    val accountNumber: String,
    val accountName: String
) {
    fun toBody() = EditItemListBankRequest(
        bankCode = bankCode,
        accountNumber = accountNumber,
        accountName = accountName
    )
}
data class EditItemListBankRequest(
    val accountNumber: String? = null,
    val bankCode: String? = null, // Ví dụ: "TCB, VIB, ACB"
    val accountName: String? = null
)