package com.f19.model.response
import com.google.gson.annotations.SerializedName

data class RegisterResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("msg")
    val msg: String?,
    @SerializedName("data")
    val data: RegisterData?
) {
    data class RegisterData(
        @SerializedName("userId")
        val userId: String?,
        @SerializedName("otpMethod")
        val otpMethod: String?,
        @SerializedName("otpStep")
        val otpStep: String?
    )
}




