package com.f19.model.response

import com.google.gson.annotations.SerializedName
import com.google.gson.Gson

data class SearchHistoryResponse(
    val data: SearchHistoryData?,
    val code: Int?,
    val message: String?,
    val success: Boolean?
)

data class SearchHistoryData(
    val content: List<SearchHistoryItem>?,
    val total: Int?,
    val page: Int?,
    val size: Int?,
    val totalPages: Int?
)

sealed class SearchHistoryMetadata {
    data class PhoneNumberMetadata(val data: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity) : SearchHistoryMetadata()
    data class BankAccountMetadata(val data: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity) : SearchHistoryMetadata()
    data class PersonalTaxMetadata(val data: PersonalTaxInfoDomainEntity) : SearchHistoryMetadata()
    data class BusinessTaxMetadata(val data: BusinessTaxInfoDomainEntity) : SearchHistoryMetadata()
    data class HotlineMetadata(val data: SearchHotlineDomainEntity.HotlineInfoDomainEntity) : SearchHistoryMetadata()
}

data class SearchHistoryItem(
    val id: String?,
    @SerializedName("user_id")
    val userId: String?,
    @SerializedName("entity_type")
    val entityType: String?,
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("entity_id")
    val entityId: String?,
    val name: String?,
    val number: String?,
    val avatar: String?,
    val metadata: Map<String, Any>?
) {

    fun getMetadataType(): Class<out SearchHistoryMetadata>? {
        return when (entityType) {
            "profile" -> SearchHistoryMetadata.PhoneNumberMetadata::class.java
            "bankAccount" -> SearchHistoryMetadata.BankAccountMetadata::class.java
            "personalTaxProfile" -> SearchHistoryMetadata.PersonalTaxMetadata::class.java
            "businessTaxProfile" -> SearchHistoryMetadata.BusinessTaxMetadata::class.java
            "hotline" -> SearchHistoryMetadata.HotlineMetadata::class.java
            else -> null
        }
    }
}

/**
 * Extension functions để convert metadata từ Map<String, Any>? sang các object tương ứng
 */
fun SearchHistoryItem.getPhoneNumberMetadata(): SearchHistoryMetadata.PhoneNumberMetadata? {
    return metadata?.let { map ->
        try {
            val gson = Gson()
            val jsonString = gson.toJson(map)
            val data = gson.fromJson(jsonString, PhoneNumberInfo::class.java)
            SearchHistoryMetadata.PhoneNumberMetadata(data.toDomainEntity().copy(number = this.number ?: "", name = this.name ?: ""))
        } catch (e: Exception) {
            null
        }
    } ?: SearchHistoryMetadata.PhoneNumberMetadata(
        SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity(
            name = this.name ?: "",
            number = this.number ?: "",
            avatar = this.avatar ?: "",
        )
    )
}

fun SearchHistoryItem.getBankAccountMetadata(): SearchHistoryMetadata.BankAccountMetadata? {
    return metadata?.let { map ->
        try {
            val gson = Gson()
            val jsonString = gson.toJson(map)
            val data = gson.fromJson(jsonString, BankAccountInfo::class.java)
            SearchHistoryMetadata.BankAccountMetadata(data.toDomainEntity())
        } catch (e: Exception) {
            null
        }
    }
}

fun SearchHistoryItem.getPersonalTaxMetadata(): SearchHistoryMetadata.PersonalTaxMetadata? {
    return metadata?.let { map ->
        try {
            val gson = Gson()
            val jsonString = gson.toJson(map)
            val jsonObject = gson.fromJson(jsonString, com.google.gson.JsonObject::class.java)
            val additionalProp1 = jsonObject.getAsJsonObject("additionalProp1")
            val data = gson.fromJson(additionalProp1, PersonalTaxInfoRemoteDto::class.java)
            SearchHistoryMetadata.PersonalTaxMetadata(data.toDomainEntity())
        } catch (e: Exception) {
            null
        }
    }
}

fun SearchHistoryItem.getBusinessTaxMetadata(): SearchHistoryMetadata.BusinessTaxMetadata? {
    return metadata?.let { map ->
        try {
            val gson = Gson()
            val jsonString = gson.toJson(map)
            val jsonObject = gson.fromJson(jsonString, com.google.gson.JsonObject::class.java)
            val additionalProp1 = jsonObject.getAsJsonObject("additionalProp1")
            val data = gson.fromJson(additionalProp1, BusinessTaxInfo::class.java)
            SearchHistoryMetadata.BusinessTaxMetadata(data.toDomainEntity())
        } catch (e: Exception) {
            null
        }
    }
}

fun SearchHistoryItem.getHotlineMetadata(): SearchHistoryMetadata.HotlineMetadata? {
    return metadata?.let { map ->
        try {
            val gson = Gson()
            val jsonString = gson.toJson(map)
            val data = gson.fromJson(jsonString, HotlineInfo::class.java)
            SearchHistoryMetadata.HotlineMetadata(data.toDomainEntity())
        } catch (e: Exception) {
            null
        }
    } ?: SearchHistoryMetadata.HotlineMetadata(
        SearchHotlineDomainEntity.HotlineInfoDomainEntity(
            name = this.name ?: "",
            number = this.number ?: "",
        )
    )
}