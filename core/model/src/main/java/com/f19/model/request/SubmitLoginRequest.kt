package com.f19.model.request

import com.google.gson.annotations.SerializedName
import kotlin.String

data class SubmitLoginRequest(
    val csrf_token: String,
    val method: String,
    val identifier: String,
    val code: String,
    val resend: String? = null,
    val transient_payload: Map<String, Any>,
    val flow: String
){
    init {
        require(identifier.isNotBlank()) { "Identifier must not be blank" }
        require(method.isNotBlank()) { "Method must not be blank" }
        require(flow.isNotBlank()) { "Flow must not be blank" }
    }
}

// Data class cho body, không chứa flow
data class SubmitLoginBody(
    val csrf_token: String,
    val method: String,
    val identifier: String,
    val code: String,
    @SerializedName("resend")
    val resend: String? = null,
    val transient_payload: Map<String, Any>
)

// Extension để chuyển từ SubmitLoginRequest sang SubmitLoginBody
fun SubmitLoginRequest.toBody() = SubmitLoginBody(
    csrf_token = csrf_token,
    method = method,
    identifier = identifier,
    code =code,
    resend = resend,
    transient_payload = transient_payload
)