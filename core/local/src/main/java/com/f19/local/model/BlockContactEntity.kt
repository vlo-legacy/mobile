package com.f19.local.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "blockContacts",
    indices = [Index(value = ["phone"])]
)
data class BlockContactEntity(
    @PrimaryKey
    val phone: String,
    val name: String?,
    val spamType: String,
    val type: String,
    val countryCode: String,
    val score: Double
)