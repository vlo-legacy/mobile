package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "blockContacts")
data class BlockContactEntity(
    @PrimaryKey
    val phone: String,
    val name: String?,
    val spamType: String,
    val countryCode: String
)