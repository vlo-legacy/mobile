package com.f19.model.request

import kotlin.String

data class SubmitLoginRequest(
    val csrf_token: String,
    val method: String,
    val identifier: String,
    val code: String,
    val transient_payload: Map<String, Any>,
    val flow: String
)

// Data class cho body, không chứa flow
data class SubmitLoginBody(
    val csrf_token: String,
    val method: String,
    val identifier: String,
    val code: String,
    val transient_payload: Map<String, Any>
)

// Extension để chuyển từ SubmitLoginRequest sang SubmitLoginBody
fun SubmitLoginRequest.toBody() = SubmitLoginBody(
    csrf_token = csrf_token,
    method = method,
    identifier = identifier,
    code =code,
    transient_payload = transient_payload
)