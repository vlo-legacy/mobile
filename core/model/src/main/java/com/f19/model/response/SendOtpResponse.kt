package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class SendOtpResponse(
    @SerializedName("code")
    val code: Int?,
    @SerializedName("id")
    val id: String?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("idCreate")
    val idCreate: String?,
    @SerializedName("session_token")
    val sessionToken: String?,
    @SerializedName("session")
    val session: Session?,
    @SerializedName("ui")
    val ui: Ui?
){
    data class Session(
        @SerializedName("identity")
        val identity: Identity?
    ){
        data class Identity(
            val id: String?
        )
    }
    data class Ui(
        @SerializedName("action")
        val action: String?,
        @SerializedName("messages")
        val messages: List<Message>?,
        @SerializedName("method")
        val method: String?,
        @SerializedName("nodes")
        val nodes: List<Node?>?
    ) {

        data class Message(
            @SerializedName("id")
            val id: Int?,
            @SerializedName("text")
            val text: String?,
            @SerializedName("type")
            val type: String?,
            @SerializedName("context")
            val context: Context?
        ){
            data class Context(
                @SerializedName("expired_at")
                val expiredAt: String?
            )
        }

        data class Node(
            @SerializedName("group")
            val group: String?,
            @SerializedName("messages")
            val messages: List<Message?>?,
            @SerializedName("type")
            val type: String?
        )
    }
}

data class SendOtpDomainEntity(
    val code: Int = 0,
    val id: String = "",
    val message: String = "",
    val idCreate: String = "",
    val sessionToken: String = "",
    val session: SessionDomainEntity = SessionDomainEntity(),
    val ui: UiDomainEntity = UiDomainEntity()
)

data class UiDomainEntity(
    val action: String = "",
    val messages: List<MessageDomainEntity> = emptyList(),
    val method: String = "",
    val nodes: List<NodeDomainEntity> = emptyList()
)

data class MessageDomainEntity(
    val id: Int = 0,
    val text: String = "",
    val type: String = "",
    val context: ContextDomainEntity = ContextDomainEntity()
)

data class ContextDomainEntity(
    val expiredAt: String = ""
)

data class NodeDomainEntity(
    val group: String = "",
    val type: String = "",
    val messages: List<MessageDomainEntity> = emptyList(),
)

data class SessionDomainEntity(
    val identity: IdentityDomainEntity = IdentityDomainEntity()
)

data class IdentityDomainEntity(
    val id: String = ""
)

fun SendOtpResponse.toDomainEntity(): SendOtpDomainEntity {
    return SendOtpDomainEntity(
        code = this.code ?: 0,
        id = this.id ?: "",
        message = this.message ?: "",
        idCreate = this.idCreate ?: "",
        sessionToken = this.sessionToken ?: "",
        session = this.session?.toDomainEntity() ?: SessionDomainEntity(),
        ui = this.ui?.toDomainEntity() ?: UiDomainEntity()
    )
}

fun SendOtpResponse.Ui.toDomainEntity(): UiDomainEntity {
    return UiDomainEntity(
        action = this.action ?: "",
        messages = this.messages?.map { it.toDomainEntity() } ?: emptyList(),
        method = this.method ?: "",
        nodes = this.nodes?.mapNotNull { it?.toDomainEntity() } ?: emptyList()
    )
}

fun SendOtpResponse.Ui.Message.toDomainEntity(): MessageDomainEntity {
    return MessageDomainEntity(
        id = this.id ?: 0,
        text = this.text ?: "",
        type = this.type ?: "",
        context = this.context?.toDomainEntity() ?: ContextDomainEntity()
    )
}

fun SendOtpResponse.Ui.Message.Context.toDomainEntity(): ContextDomainEntity {
    return ContextDomainEntity(
        expiredAt = this.expiredAt ?: ""
    )
}

fun SendOtpResponse.Ui.Node.toDomainEntity(): NodeDomainEntity {
    return NodeDomainEntity(
        group = this.group ?: "",
        type = this.type ?: "",
        messages = this.messages?.mapNotNull { it?.toDomainEntity() } ?: emptyList(),
    )
}

fun SendOtpResponse.Session.toDomainEntity(): SessionDomainEntity {
    return SessionDomainEntity(
        identity = this.identity?.toDomainEntity() ?: IdentityDomainEntity()
    )
}

fun SendOtpResponse.Session.Identity.toDomainEntity(): IdentityDomainEntity {
    return IdentityDomainEntity(
        id = this.id ?: ""
    )
}