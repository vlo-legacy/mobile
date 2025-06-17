package com.f19.model.request

data class SubmitLoginRequest(
    val csrf_token: String,
    val method: String,
    val identifier: String,
    val transient_payload: Map<String, Any>,
    val flow: String
)

// Data class cho body, không chứa flow
data class SubmitLoginBody(
    val csrf_token: String,
    val method: String,
    val identifier: String,
    val transient_payload: Map<String, Any>
)

// Extension để chuyển từ SubmitLoginRequest sang SubmitLoginBody
fun SubmitLoginRequest.toBody() = SubmitLoginBody(
    csrf_token = csrf_token,
    method = method,
    identifier = identifier,
    transient_payload = transient_payload
)