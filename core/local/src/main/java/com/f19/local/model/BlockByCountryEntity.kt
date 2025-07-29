package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blockByCountry")
data class BlockByCountryEntity(
    @PrimaryKey
    val id: String,
    val phoneCode: String,
    val countryName: String,
    val countryCode: String,
    val createdAt: Long = System.currentTimeMillis()
) 