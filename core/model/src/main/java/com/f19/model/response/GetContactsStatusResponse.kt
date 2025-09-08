package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class GetContactsStatusResponse(
    @SerializedName("data")
    val data: ContactsStatusData?,
    @SerializedName("code")
    val code: Int?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("success")
    val success: Boolean?
)

data class ContactsStatusData(
    @SerializedName("skipUpdateIds")
    val skipUpdateIds: List<String>?
)

data class GetContactsStatusDomainEntity(
    val data: ContactsStatusDataDomainEntity = ContactsStatusDataDomainEntity(),
    val code: Int = 0,
    val message: String = "",
    val success: Boolean = false
)

data class ContactsStatusDataDomainEntity(
    val skipUpdateIds: List<String> = emptyList()
)

fun GetContactsStatusResponse.toDomainEntity(): GetContactsStatusDomainEntity {
    return GetContactsStatusDomainEntity(
        data = this.data?.toDomainEntity() ?: ContactsStatusDataDomainEntity(),
        code = this.code ?: 0,
        message = this.message ?: "",
        success = this.success ?: false
    )
}

fun ContactsStatusData.toDomainEntity(): ContactsStatusDataDomainEntity {
    return ContactsStatusDataDomainEntity(
        skipUpdateIds = this.skipUpdateIds ?: emptyList()
    )
}

