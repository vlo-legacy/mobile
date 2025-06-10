package com.f19.local.model

data class CallLogEntry(
    val id: String,
    val name: String,
    val number: String,
    val photoUri: String?,
    val type: CallType,
    val count: Int,
    val time: String,
    val isFraud: Boolean,
    val isFavorite: Boolean,
    val isBlocked: Boolean,
    val isVloAcc: Boolean
)

enum class CallType { INCOMING, OUTGOING, MISSED, BLOCKED }