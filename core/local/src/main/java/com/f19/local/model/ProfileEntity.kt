package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey
    val phoneNumber: String,  // Sử dụng phoneNumber làm primary key
    
    val id: String?,          // id có thể null từ API
    val userId: String?,
    val name: String?,
    val verified: Boolean?,
    val type: String?,
    val classification: String?,
    val description: String?,
    val address: String?,
    val birthDate: String?,
    val website: String?,
    val email: String?,
    val companyName: String?,
    val avatarUrl: String?,
    val position: String?,
    val companyAddress: String?,
    val companyWebsite: String?,
    val userHaveReported: Boolean? = null,
    val givenName: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)