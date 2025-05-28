package com.f19.model.response

interface BaseResponse {
    val code: Int
    val message: String
    val success: Boolean
}