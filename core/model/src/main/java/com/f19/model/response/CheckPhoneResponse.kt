package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class CheckPhoneResponse(
    @SerializedName("data")
    val data: CheckPhoneData? ,
)

data class CheckPhoneData(
    @SerializedName("exists")
    val exists: Boolean
)

data class CheckPhoneDomainEntity(
    val data: CheckPhoneDataDomainEntity = CheckPhoneDataDomainEntity() ,
)

data class CheckPhoneDataDomainEntity(
    val exists: Boolean = false
)


fun CheckPhoneResponse.toDomainEntity(): CheckPhoneDomainEntity {
    return CheckPhoneDomainEntity(
        data = this.data?.toDomainEntity() ?: CheckPhoneDataDomainEntity()
    )
}

fun CheckPhoneData.toDomainEntity(): CheckPhoneDataDomainEntity {
    return CheckPhoneDataDomainEntity(
        exists = this.exists
    )
}

