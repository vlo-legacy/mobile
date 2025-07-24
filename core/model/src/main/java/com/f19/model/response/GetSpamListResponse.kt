package com.f19.model.response

data class GetSpamListResponse(
    val data: DataGetSpamList,
    val code: Long,
    val message: String,
    val success: Boolean,
)

data class DataGetSpamList(
    val data: List<Daum>,
    val totalCount: Long,
    val page: Long,
    val size: Long,
    val totalPages: Long,
    val version: String,
    val timestamp: String,
    val userId: String,
    val hasEncryptionKey: Boolean,
    val keyId: String,
)

data class Daum(
    val encryptedData: String,
)