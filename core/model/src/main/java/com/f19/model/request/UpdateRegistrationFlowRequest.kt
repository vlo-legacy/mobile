package com.f19.model.request

import com.google.gson.annotations.SerializedName

data class UpdateRegistrationFlowRequest(
    val csrf_token: String,
    val method: String,
    val phoneNumber: String, // Đại diện cho traits.phoneNumber
    val code: String,
    val resend: String? = null,
    val transient_payload: Map<String, Any> = emptyMap(),
    val flow: String
) {
    init {
        require(phoneNumber.isNotBlank()) { "Phone number must not be blank" }
        require(flow.isNotBlank()) { "Flow must not be blank" }
        require(method.isNotBlank()) { "Method must not be blank" }
    }
}

data class UpdateRegistrationBody(
    val csrf_token: String,
    val method: String,
    @SerializedName("traits.phoneNumber")
    val phoneNumber: String,
    val code: String,
    @SerializedName("resend")
    val resend: String? = null,
    val transient_payload: Map<String, Any> = emptyMap()
)

fun UpdateRegistrationFlowRequest.toBody() = UpdateRegistrationBody(
    csrf_token = csrf_token,
    method = method,
    phoneNumber = phoneNumber,
    code = code,
    resend = resend,
    transient_payload = transient_payload
)