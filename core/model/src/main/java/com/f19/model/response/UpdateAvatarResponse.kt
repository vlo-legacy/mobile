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

data class CheckTokenParam(
    val actionType: Int,              // Bắt buộc
    val appVersion: String,           // Bắt buộc
    val deviceModel: String,          // Bắt buộc
    val osName: String,               // Bắt buộc
    val osVersion: String,            // Bắt buộc
    val language: String? = null,     // Không bắt buộc, ví dụ: "en-US"
    val timezone: String? = null,     // Không bắt buộc, ví dụ: "Asia/Ho_Chi_Minh"
    val networkType: String? = null,  // Không bắt buộc, ví dụ: "wifi"
    val carrier: String? = null       // Không bắt buộc, ví dụ: "Viettel"
)
data class DeleteAccountParam(
    val userId: String,              // Bắt buộc
)

@Parcelize
data class FCMResponse(
    val code: Int,
    val message: String,
    val success: Boolean
) : Parcelable

data class FCMParam(
    val deviceId: String,         // Bắt buộc: ID duy nhất của thiết bị
    val deviceName: String,       // Tên hiển thị của thiết bị (ví dụ: "iPhone 15 Pro")
    val osVersion: String,        // Phiên bản hệ điều hành (ví dụ: "iOS 17.0")
    val sessionId: String,        // Phiên làm việc hiện tại của người dùng
    val deviceType: String,       // Loại thiết bị (phone, tablet, etc.)
    val deviceModel: String,      // Model thiết bị cụ thể (ví dụ: "iPhone 15 Pro")
    val appVersion: String,       // Phiên bản ứng dụng đang chạy (ví dụ: "1.0.0")
    val fcmToken: String,         // FCM token dùng để gửi thông báo
    val platform: String          // Nền tảng thiết bị (ví dụ: "ios", "android")
)
enum class InputAbout {
    PRIVACY_POLICY,
    TOF,
    USER_GUIDE,
}