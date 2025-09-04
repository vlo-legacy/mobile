package com.f19.model.response

data class GetContactRequestResponse(
    val data: ContactRequestData?,
    val code: Long?,
    val message: String?,
    val success: Boolean?,
)

data class ContactRequestData(
    val content: List<ContactRequestItem>?,
    val total: Long?,
    val page: Long?,
    val size: Long?,
    val totalPages: Long?
)

data class ContactRequestItem(
    val id: String?,
    val requesterName: String?,
    val requesterPhone: String?,
    val status: String?,
    val requesterImg: String?,
    val updatedAt: String?,
)

data class GetContactHistoryRequestResponse(
    val data: ContactHistoryRequestData?,
    val code: Long?,
    val message: String?,
    val success: Boolean?,
)

data class ContactHistoryRequestData(
    val content: List<ContactHistoryRequestItem>?,
    val total: Long?,
    val page: Long?,
    val size: Long?,
    val totalPages: Long?,
)

data class ContactHistoryRequestItem(
    val id: String?,
    val requesterId: String?,
    val requesterName: String?,
    val requesterPhone: String?,
    val requesterImg: String?, // Cho phép null vì API trả về null
    val targetId: String?,
    val targetName: String?,
    val targetPhone: String?,
    val targetImg: String?, // Thêm targetImg, cho phép null
    val updatedAt: String?,
    val status: String?,
    val direction: String?,
)

// Domain Entities with non-nullable fields and default values
data class GetContactRequestDomainEntity(
    val content: List<ContactRequestItemDomainEntity> = emptyList(),
    val total: Long = 0,
    val page: Long = 0,
    val size: Long = 0,
    val totalPages: Long = 0
) {
    data class ContactRequestItemDomainEntity(
        val id: String = "",
        val requesterName: String = "",
        val requesterPhone: String = "",
        val status: String = "",
        val requesterImg: String = "",
        val updatedAt: String = "",
    )
}

data class GetContactHistoryRequestDomainEntity(
    val content: List<ContactHistoryRequestItemDomainEntity> = emptyList(),
    val total: Long = 0,
    val page: Long = 0,
    val size: Long = 0,
    val totalPages: Long = 0,
) {
    data class ContactHistoryRequestItemDomainEntity(
        val id: String = "",
        val requesterId: String = "",
        val requesterName: String = "",
        val requesterPhone: String = "",
        val requesterImg: String = "",
        val targetId: String = "",
        val targetName: String = "",
        val targetPhone: String = "",
        val targetImg: String = "",
        val updatedAt: String = "",
        val status: String = "",
        val direction: String = "",
    )
}

// Mapping functions from DTO to Domain Entity
fun GetContactRequestResponse.toDomainEntity(): GetContactRequestDomainEntity {
    return GetContactRequestDomainEntity(
        content = this.data?.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.data?.total ?: 0,
        page = this.data?.page ?: 0,
        size = this.data?.size ?: 0,
        totalPages = this.data?.totalPages ?: 0
    )
}

fun ContactRequestItem.toDomainEntity(): GetContactRequestDomainEntity.ContactRequestItemDomainEntity {
    return GetContactRequestDomainEntity.ContactRequestItemDomainEntity(
        id = this.id.orEmpty(),
        requesterName = this.requesterName.orEmpty(),
        requesterPhone = this.requesterPhone.orEmpty(),
        status = this.status.orEmpty(),
        requesterImg = this.requesterImg.orEmpty(),
        updatedAt = this.updatedAt.orEmpty(),
    )
}

fun GetContactHistoryRequestResponse.toDomainEntity(): GetContactHistoryRequestDomainEntity {
    return GetContactHistoryRequestDomainEntity(
        content = this.data?.content?.map { it.toDomainEntity() } ?: emptyList(),
        total = this.data?.total ?: 0,
        page = this.data?.page ?: 0,
        size = this.data?.size ?: 0,
        totalPages = this.data?.totalPages ?: 0,
    )
}

fun ContactHistoryRequestItem.toDomainEntity(): GetContactHistoryRequestDomainEntity.ContactHistoryRequestItemDomainEntity {
    return GetContactHistoryRequestDomainEntity.ContactHistoryRequestItemDomainEntity(
        id = this.id.orEmpty(),
        requesterId = this.requesterId.orEmpty(),
        requesterName = this.requesterName.orEmpty(),
        requesterPhone = this.requesterPhone.orEmpty(),
        requesterImg = this.requesterImg.orEmpty(),
        targetId = this.targetId.orEmpty(),
        targetName = this.targetName.orEmpty(),
        targetPhone = this.targetPhone.orEmpty(),
        targetImg = this.targetImg.orEmpty(),
        updatedAt = this.updatedAt.orEmpty(),
        status = this.status.orEmpty(),
        direction = this.direction.orEmpty(),
    )
}
