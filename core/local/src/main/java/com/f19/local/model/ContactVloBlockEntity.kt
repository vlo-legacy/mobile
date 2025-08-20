package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contactVloBlocks")
data class ContactVloBlockEntity(
    @PrimaryKey
    val primaryPhone: String,
    val id: String?,
    val fileAs: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val blockCount: Int = 0
) 