package com.f19.local.mapper

import com.f19.local.model.BlockContactEntity
import com.f19.model.BlockContact

fun BlockContactEntity.toModel() = BlockContact(
    phone = phone,
    name = name,
    spamType = spamType,
    countryCode = countryCode,
    score = score,
    type = type,
    userId = null,
    avatar = ""
)

fun BlockContact.toEntity() = BlockContactEntity(
    phone = phone,
    name = name,
    spamType = spamType,
    countryCode = countryCode,
    type = type,
    score = score
)

fun List<BlockContact>.toEntityList(): List<BlockContactEntity> {
    return this.map { it.toEntity() }
}