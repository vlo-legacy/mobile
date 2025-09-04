package com.f19.model.response

data class GetSpamListResponse(
    val data: DataGetSpamList?,
    val code: Long?,
    val message: String?,
    val success: Boolean?,
)

data class DataGetSpamList(
    val data: List<Daum>?,
    val totalCount: Long?,
    val page: Long?,
    val size: Long?,
    val totalPages: Long?,
    val version: String?,
    val timestamp: String?,
    val userId: String?,
    val hasEncryptionKey: Boolean?,
    val keyId: String?,
)

data class Daum(
    val encryptedData: String?,
)

data class SpamListDomainEntity(
    val data: List<SpamItemDomainEntity> = emptyList(),
    val totalCount: Long = 0,
    val page: Long = 0,
    val size: Long = 0,
    val totalPages: Long = 0,
    val version: String = "",
    val timestamp: String = "",
    val userId: String = "",
    val hasEncryptionKey: Boolean = false,
    val keyId: String = "",
)

data class SpamItemDomainEntity(
    val encryptedData: String = "",
)

fun GetSpamListResponse.toDomainEntity(): SpamListDomainEntity {
    return SpamListDomainEntity(
        data = data?.data?.map { it.toDomainEntity() } ?: emptyList(),
        totalCount = data?.totalCount ?: 0,
        page = data?.page ?: 0,
        size = data?.size ?: 0,
        totalPages = data?.totalPages ?: 0,
        version = data?.version ?: "",
        timestamp = data?.timestamp ?: "",
        userId = data?.userId ?: "",
        hasEncryptionKey = data?.hasEncryptionKey ?: false,
        keyId = data?.keyId ?: "",
    )
}

fun Daum.toDomainEntity(): SpamItemDomainEntity {
    return SpamItemDomainEntity(
        encryptedData = encryptedData ?: "",
    )
}