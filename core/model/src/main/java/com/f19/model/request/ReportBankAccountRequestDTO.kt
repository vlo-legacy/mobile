package com.f19.model.request


import com.google.gson.annotations.SerializedName

data class ReportBankAccountRequestDTO(
    @SerializedName("account_name")
    val accountName: String,
    @SerializedName("account_number")
    val accountNumber: String,
    @SerializedName("account_type")
    val accountType: String? = null,
    @SerializedName("bank_id")
    val bankId: String,
    @SerializedName("country_code")
    val countryCode: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("reason")
    val reason: String? = null
)