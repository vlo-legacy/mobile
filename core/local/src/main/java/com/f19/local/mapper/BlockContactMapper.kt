package com.f19.local.mapper

import com.f19.local.model.BlockContactEntity
import com.f19.local.model.QuoteEntity
import com.f19.model.BlockContact
import com.f19.model.Quote

fun BlockContactEntity.toModel() = BlockContact(
    phone = phone,
    name = name,
    spamType = spamType
)

fun BlockContact.toEntity() = BlockContactEntity(
    phone = phone,
    name = name,
    spamType = spamType
)

fun List<BlockContact>.toEntityList(): List<BlockContactEntity> {
    return this.map { it.toEntity() }
}