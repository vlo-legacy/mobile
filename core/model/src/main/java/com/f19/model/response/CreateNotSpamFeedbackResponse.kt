package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CreateNotSpamFeedbackResponse(
    @SerializedName("data")
    val data: NotSpamFeedbackData,
    @SerializedName("code")
    val code: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("success")
    val success: Boolean
)

data class NotSpamFeedbackData(
    @SerializedName("content")
    val content: NotSpamFeedbackContent
)

data class NotSpamFeedbackContent(
    @SerializedName("id")
    val id: String,
    @SerializedName("phone")
    val phone: String,
    @SerializedName("reason")
    val reason: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("created_at")
    val createdAt: String
)
