package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "viewProfileCache")
data class ViewProfileCacheEntity(
    @PrimaryKey
    val phoneNumber: String,
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val verified: Boolean = false,
    val type: String = "",
    val classification: String = "",
    val description: String = "",
    val address: String = "",
    val birthDate: String = "",
    val website: String = "",
    val email: String = "",
    val companyName: String = "",
    val avatarUrl: String = "",
    val position: String = "",
    val companyAddress: String = "",
    val companyWebsite: String = "",
    val userHaveReported: Boolean? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
