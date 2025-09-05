package com.f19.model.response

data class SettingBlockResponse(
    val code: Int?,
    val message: String?,
    val success: Boolean?,
    val data: SettingBlockData?
)

data class SettingBlockData(
    val id: String?,
    val userId: String?,
    val protectionLevel: String?,
    val blockNonContacts: Boolean?,
    val blockForeignNumbers: Boolean?,
    val blockUnknownNumbers: Boolean?
)

data class SettingBlockEntity(
    val id: String = "",
    val userId: String = "",
    val protectionLevel: String = "",
    val blockNonContacts: Boolean = false,
    val blockForeignNumbers: Boolean = false,
    val blockUnknownNumbers: Boolean = false
)

fun SettingBlockData?.toDomainEntity(): SettingBlockEntity {
    return SettingBlockEntity(
        id = this?.id ?: "",
        userId = this?.userId ?: "",
        protectionLevel = this?.protectionLevel ?: "",
        blockNonContacts = this?.blockNonContacts ?: false,
        blockForeignNumbers = this?.blockForeignNumbers ?: false,
        blockUnknownNumbers = this?.blockUnknownNumbers ?: false
    )
}

fun SettingBlockResponse.toDomainEntity(): SettingBlockEntity {
    return this.data.toDomainEntity()
}