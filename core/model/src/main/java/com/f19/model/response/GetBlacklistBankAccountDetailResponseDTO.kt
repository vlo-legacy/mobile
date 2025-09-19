package com.f19.model.response


import com.google.gson.annotations.SerializedName

data class GetBlacklistBankAccountDetailResponseDTO(
    @SerializedName("data")
    val nestedData: Data?,
) {
    data class Data(
        @SerializedName("content")
        val content: Content?
    ) {
        data class Content(
            @SerializedName("account_number")
            val accountNumber: String?,
            @SerializedName("classification")
            val classification: String?,
            @SerializedName("description")
            val description: String?,
            @SerializedName("id")
            val id: String?
        )
    }
}

data class BlacklistBankAccountDetailDomainEntity(
    val accountNumber: String,
    val classification: Classification,
    val description: String,
    val id: String,
) {
    enum class Classification(val value: Int) {
        NORMAL(0),
        SPAM(1),
        SCAM(2),
        SUSPICIOUS(3),
        UNKNOW(4);

        companion object Companion {
            fun fromInt(value: Int): Classification {
                return entries.firstOrNull { it.value == value } ?: NORMAL
            }
        }

    }
}

fun GetBlacklistBankAccountDetailResponseDTO.toDomainEntity() =
    BlacklistBankAccountDetailDomainEntity(
        accountNumber = this.nestedData?.content?.accountNumber.orEmpty(),
        classification = BlacklistBankAccountDetailDomainEntity.Classification.fromInt(this.nestedData?.content?.classification?.toIntOrNull() ?: 0),
        description = this.nestedData?.content?.description.orEmpty(),
        id = this.nestedData?.content?.id.orEmpty(),
    )