package com.f19.model.request

import com.google.gson.annotations.SerializedName

data class CreateNotSpamFeedbackRequest(
    @SerializedName("description")
    val description: String,
    @SerializedName("reason")
    val reason: String
)
