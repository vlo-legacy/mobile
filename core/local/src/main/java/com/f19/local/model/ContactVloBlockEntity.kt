package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contactVloBlocks")
data class ContactVloBlockEntity(
    @PrimaryKey
    val id: String,
    val name: String?,
    val givenName: String?,
    val phone: String?,
    val email: String?,
    val address: String?,
    val company: String?,
    val birthday: String?,
    val note: String?,
    val blocked: Boolean,
    val favorite: Boolean,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) 