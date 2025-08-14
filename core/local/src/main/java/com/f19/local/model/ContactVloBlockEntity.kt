package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contactVloBlocks")
data class ContactVloBlockEntity(
    @PrimaryKey
    val id: String,
    val fileAs: String?,
    val primaryPhone: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val blockCount: Int = 0
) 