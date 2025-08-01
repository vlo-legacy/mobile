package com.f19.local.model

data class CallLogEntry(
    val id: String,
    val name: String,
    val number: String,
    val photoUri: String?,
    val type: CallType,
    val count: Int,
    val time: String,
    val timestamp: Long = 0L, // Timestamp gốc để sắp xếp
    val duration: Int = 0, // Thời lượng cuộc gọi tính bằng giây
    val simSlot: Int = 1, // SIM slot được sử dụng (1 hoặc 2)
    val isFraud: Boolean,
    val isFavorite: Boolean,
    val isBlocked: Boolean,
    val isVloAcc: Boolean
)

enum class CallType { INCOMING, OUTGOING, MISSED, BLOCKED, REJECTED }