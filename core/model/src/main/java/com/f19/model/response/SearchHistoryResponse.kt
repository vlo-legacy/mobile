package com.f19.model.response

import com.google.gson.annotations.SerializedName
import com.f19.model.response.SearchPhoneNumberData
import com.f19.model.response.SearchBankAccountData
import com.f19.model.response.SearchPersonalTaxData
import com.f19.model.response.SearchHotlineData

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
    data class PhoneNumberMetadata(val data: SearchPhoneNumberData?) : SearchHistoryMetadata()
    data class BankAccountMetadata(val data: SearchBankAccountData?) : SearchHistoryMetadata()
    data class PersonalTaxMetadata(val data: SearchPersonalTaxData?) : SearchHistoryMetadata()
    data class HotlineMetadata(val data: SearchHotlineData?) : SearchHistoryMetadata()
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
    val metadata: SearchHistoryMetadata?
) {
    /**
     * Lấy loại metadata dựa trên entityType
     */
    fun getMetadataType(): Class<out SearchHistoryMetadata>? {
        return when (entityType) {
            "profile" -> SearchHistoryMetadata.PhoneNumberMetadata::class.java
            "bankAccount" -> SearchHistoryMetadata.BankAccountMetadata::class.java
            "personalTaxProfile" -> SearchHistoryMetadata.PersonalTaxMetadata::class.java
            "businessTaxProfile" -> SearchHistoryMetadata.PersonalTaxMetadata::class.java
            "hotline" -> SearchHistoryMetadata.HotlineMetadata::class.java
            else -> null
        }
    }
}

/**
 * Extension functions để cast metadata về đúng loại
 */
fun SearchHistoryItem.getPhoneNumberMetadata(): SearchHistoryMetadata.PhoneNumberMetadata? {
    return metadata as? SearchHistoryMetadata.PhoneNumberMetadata
}

fun SearchHistoryItem.getBankAccountMetadata(): SearchHistoryMetadata.BankAccountMetadata? {
    return metadata as? SearchHistoryMetadata.BankAccountMetadata
}

fun SearchHistoryItem.getPersonalTaxMetadata(): SearchHistoryMetadata.PersonalTaxMetadata? {
    return metadata as? SearchHistoryMetadata.PersonalTaxMetadata
}

fun SearchHistoryItem.getHotlineMetadata(): SearchHistoryMetadata.HotlineMetadata? {
    return metadata as? SearchHistoryMetadata.HotlineMetadata
}

fun SearchHistoryItem.getRawMetadata(): SearchHistoryMetadata.RawMetadata? {
    return metadata as? SearchHistoryMetadata.RawMetadata
} 