package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class SubmitLoginResponse(
    val code: Int?,
    val id: Int?,
    val message: String?,
    val idCreate: String?,
    @SerializedName("session_token")
    val sessionToken: String?,
    @SerializedName("session")
    val session: Session?
)

data class Session(
    @SerializedName("identity")
    val identity: Identity?
)

data class Identity(
    val id: String?
)

data class SubmitLoginDomainEntity(
    val code: Int = 0,
    val id: Int = 0,
    val message: String = "",
    val idCreate: String = "",
    val sessionToken: String = "",
    val session: SessionDomainEntity = SessionDomainEntity()
)

data class SessionDomainEntity(
    val identity: IdentityDomainEntity = IdentityDomainEntity()
)

data class IdentityDomainEntity(
    val id: String = ""
)

fun SubmitLoginResponse.toDomainEntity(): SubmitLoginDomainEntity {
    return SubmitLoginDomainEntity(
        code = this.code ?: 0,
        id = this.id ?: 0,
        message = this.message ?: "",
        idCreate = this.idCreate ?: "",
        sessionToken = this.sessionToken ?: "",
        session = this.session?.toDomainEntity() ?: SessionDomainEntity()
    )
}

fun Session.toDomainEntity(): SessionDomainEntity {
    return SessionDomainEntity(
        identity = this.identity?.toDomainEntity() ?: IdentityDomainEntity()
    )
}

fun Identity.toDomainEntity(): IdentityDomainEntity {
    return IdentityDomainEntity(
        id = this.id ?: ""
    )
}

