package com.f19.model.response

data class GetProfileByUserIdResponse(
    val data: DataProfileByUserId?,
    val code: Long?,
    val message: String?,
    val success: Boolean?,
)

data class DataProfileByUserId(
    val id: String?,
    val userId: String?,
    val name: String?,
    val phoneNumber: String?,
    val verified: Boolean?,
    val type: String?,
    val classification: String?,
    val description: String?,
    val address: String?,
    val birthDate: String?,
    val website: String?,
    val email: String?,
    val companyName: String?,
    val avatarUrl: String?,
    val position: String?,
    val companyAddress: String?,
    val companyWebsite: String?,
    val requestStatus: String?,
)

data class ProfileByUserIdDomainEntity(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val verified: Boolean = false,
    val type: String = "",
    val classification: String = "",
    val description: String = "",
    val address: String = "",
    val birthDate: String = "",
    val website: String = "",
    val email: String = "",
    val companyName: String = "",
    val avatarUrl: String = "",
    val position: String = "",
    val companyAddress: String = "",
    val companyWebsite: String = "",
    val requestStatus: String = "",
)

fun GetProfileByUserIdResponse.toDomainEntity(): ProfileByUserIdDomainEntity {
    return ProfileByUserIdDomainEntity(
        id = data?.id ?: "",
        userId = data?.userId ?: "",
        name = data?.name ?: "",
        phoneNumber = data?.phoneNumber ?: "",
        verified = data?.verified ?: false,
        type = data?.type ?: "",
        classification = data?.classification ?: "",
        description = data?.description ?: "",
        address = data?.address ?: "",
        birthDate = data?.birthDate ?: "",
        website = data?.website ?: "",
        email = data?.email ?: "",
        companyName = data?.companyName ?: "",
        avatarUrl = data?.avatarUrl ?: "",
        position = data?.position ?: "",
        companyAddress = data?.companyAddress ?: "",
        companyWebsite = data?.companyWebsite ?: "",
        requestStatus = data?.requestStatus ?: "",
    )
}
