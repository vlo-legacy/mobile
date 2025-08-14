package com.f19.model.response

import com.google.gson.annotations.SerializedName
import com.f19.model.response.SearchPhoneNumberData
import com.f19.model.response.SearchBankAccountData
import com.f19.model.response.SearchPersonalTaxData
import com.f19.model.response.SearchHotlineData
import com.f19.model.response.PhoneNumberInfo
import com.google.gson.annotations.JsonAdapter
import com.google.gson.Gson

data class SearchHistoryResponse(
    val data: SearchHistoryData?,
    val code: Int,
    val message: String,
    val success: Boolean
)

data class SearchHistoryData(
    val content: List<SearchHistoryItem>,
    val total: Int,
    val page: Int,
    val size: Int,
    val totalPages: Int
)

sealed class SearchHistoryMetadata {
    data class PhoneNumberMetadata(val data: PhoneNumberInfo?) : SearchHistoryMetadata()
    data class BankAccountMetadata(val data: BankAccountInfo?) : SearchHistoryMetadata()
    data class PersonalTaxMetadata(val data: TaxInfo?) : SearchHistoryMetadata()
    data class BusinessTaxMetadata(val data: BusinessTaxInfo?) : SearchHistoryMetadata()
    data class HotlineMetadata(val data: HotlineInfo?) : SearchHistoryMetadata()
    data class RawMetadata(val data: Map<String, Any>?) : SearchHistoryMetadata()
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
            val jsonObject = gson.fromJson(jsonString, com.google.gson.JsonObject::class.java)
            val additionalProp1 = jsonObject.getAsJsonObject("additionalProp1")
            val data = gson.fromJson(additionalProp1, PhoneNumberInfo::class.java)
            SearchHistoryMetadata.PhoneNumberMetadata(data)
        } catch (e: Exception) {
            null
        }
    }
}

fun SearchHistoryItem.getBankAccountMetadata(): SearchHistoryMetadata.BankAccountMetadata? {
    return metadata?.let { map ->
        try {
            val gson = Gson()
            val jsonString = gson.toJson(map)
            val jsonObject = gson.fromJson(jsonString, com.google.gson.JsonObject::class.java)
            val additionalProp1 = jsonObject.getAsJsonObject("additionalProp1")
            val data = gson.fromJson(additionalProp1, BankAccountInfo::class.java)
            SearchHistoryMetadata.BankAccountMetadata(data)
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
            val data = gson.fromJson(additionalProp1, TaxInfo::class.java)
            SearchHistoryMetadata.PersonalTaxMetadata(data)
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
            SearchHistoryMetadata.BusinessTaxMetadata(data)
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
            val jsonObject = gson.fromJson(jsonString, com.google.gson.JsonObject::class.java)
            val additionalProp1 = jsonObject.getAsJsonObject("additionalProp1")
            val data = gson.fromJson(additionalProp1, HotlineInfo::class.java)
            SearchHistoryMetadata.HotlineMetadata(data)
        } catch (e: Exception) {
            null
        }
    }
}

fun SearchHistoryItem.getRawMetadata(): SearchHistoryMetadata.RawMetadata? {
    return metadata?.let { map ->
        SearchHistoryMetadata.RawMetadata(map)
    }
}