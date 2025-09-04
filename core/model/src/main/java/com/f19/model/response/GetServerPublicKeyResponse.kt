package com.f19.model.response

data class GetServerPublicKeyResponse(
    val data: DataGetServerPublicKey?,
    val code: Long?,
    val message: String?,
    val success: Boolean?,
)

data class DataGetServerPublicKey(
    val sessionId: String?,
    val serverPublicKey: String?,
    val nonce: String?,
    val sessionKey: String?,
    val expiresIn: Long?,
    val userId: String?,
    val message: String?,
    val nextStep: String?,
)

data class ServerPublicKeyDomainEntity(
    val sessionId: String = "",
    val serverPublicKey: String = "",
    val nonce: String = "",
    val sessionKey: String = "",
    val expiresIn: Long = 0,
    val userId: String = "",
    val message: String = "",
    val nextStep: String = "",
)

fun GetServerPublicKeyResponse.toDomainEntity(): ServerPublicKeyDomainEntity {
    return ServerPublicKeyDomainEntity(
        sessionId = this.data?.sessionId.orEmpty(),
        serverPublicKey = this.data?.serverPublicKey.orEmpty(),
        nonce = this.data?.nonce.orEmpty(),
        sessionKey = this.data?.sessionKey.orEmpty(),
        expiresIn = this.data?.expiresIn ?: 0,
        userId = this.data?.userId.orEmpty(),
        message = this.data?.message.orEmpty(),
        nextStep = this.data?.nextStep.orEmpty(),
    )
}