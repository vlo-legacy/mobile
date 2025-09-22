package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "api_phone_cache")
data class ApiPhoneCacheEntity(
    @PrimaryKey
    val number: String,
    val avatar: String,
    val classification: String,
    val name: String,
    val phone_id: String,
    val phone_type: String,
    val type: Int,
    val user_id: String,
    val spam_score: Double = 0.0,
    val created_at: Long = System.currentTimeMillis(),
    val updated_at: Long = System.currentTimeMillis()
)
