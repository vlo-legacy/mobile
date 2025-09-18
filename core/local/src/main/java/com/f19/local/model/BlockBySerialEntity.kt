package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blockBySerial")
data class BlockBySerialEntity(
    @PrimaryKey
    val id: String,
    val blockValue: String,
    val serialType: String,
    val createdAt: Long = System.currentTimeMillis()
)
