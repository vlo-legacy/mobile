package com.f19.message.domain.entity

data class MessageDetailEntity(
    val id: Long,
    val threadId: Long,
    val address: String,
    val body: String,
    val date: Long,
    val direction: Direction,
    val read: Boolean,
    val status: Status,
    val subscriptionId: Int,
    val isStarred: Boolean = false,
) {
    enum class Direction {
        INCOMING, OUTGOING
    }

    enum class Status {
        PENDING, FAILED, SENT
    }
}