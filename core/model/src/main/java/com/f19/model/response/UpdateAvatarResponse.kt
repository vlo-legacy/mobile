package com.f19.model.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

import com.google.gson.annotations.SerializedName

data class UpdateAvatarResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?,
    @SerializedName("data")
    val data: String?
)

data class UpdateAvatarDomainEntity(
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false,
    val data: String = ""
)

fun UpdateAvatarResponse.toDomainEntity(): UpdateAvatarDomainEntity {
    return UpdateAvatarDomainEntity(
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false,
        data = this.data ?: ""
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

data class CheckTokenParam(
    val actionType: Int,
    val appVersion: String,
    val deviceModel: String,
    val osName: String,
    val osVersion: String,
    val language: String? = null,
    val timezone: String? = null,
    val networkType: String? = null,
    val carrier: String? = null
)
data class DeleteAccountParam(
    val userId: String,
)

@Parcelize
data class FCMResponse(
    val code: Int,
    val message: String,
    val success: Boolean
) : Parcelable

data class FCMParam(
    val deviceId: String,
    val deviceName: String,
    val osVersion: String,
    val sessionId: String,
    val deviceType: String,
    val deviceModel: String,
    val appVersion: String,
    val fcmToken: String,
    val platform: String
)
enum class InputAbout {
    PRIVACY_POLICY,
    TOF,
    USER_GUIDE,
}