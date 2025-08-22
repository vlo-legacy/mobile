package com.f19.common.utils

object OryMessage {
    val SENT_CODE_SUCCESS_LOGIN =1010014.0
    val SENT_CODE_SUCCESS_RESGISTER =1040005.0
    val INVALID_PHONE =4000001.0

    val TO_MANY_OTP =10400010.0

    val OTP_WRONG =4040003.0
    val NAME_VALID =400139.0
    val NAME_OK =400135.0
    val VALID_OTP_LOGIN =4010008.0

    private val errorMessages = mapOf(
        SENT_CODE_SUCCESS_LOGIN to "OTP đã gửi đến số diện thoại của ban.",
        SENT_CODE_SUCCESS_RESGISTER to "OTP đã gửi đến số diện thoại của ban.",
        INVALID_PHONE to "Sai định dạng số điện thoại.",
        OTP_WRONG to "OTP đã sai hoặc đã được dùng.Vui lòng kiểm tra lại.",
        TO_MANY_OTP to "Quá số lần OTP",
        NAME_VALID to "Tên chứa ký tự đặc biệt hoặc không hợp lệ.",
        NAME_OK to "Xác thực thành công",
        VALID_OTP_LOGIN to "OTP đã sai hoặc đã được dùng.Vui lòng kiểm tra lại.",
        // Thêm các cặp ID - thông điệp lỗi khác tại đây
    )

    // Hàm trả về thông điệp lỗi dựa trên ID
    fun getErrorMessage(errorId: Double): String {
        return errorMessages[errorId] ?: "Xảy ra lỗi.vui lòng thử lại sau."
    }
}