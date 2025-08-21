package com.f19.local.mapper

import com.f19.local.model.ContactVloBlockEntity
import com.f19.model.response.BlockedContact
import com.f19.model.response.BlockedContactToDB

fun ContactVloBlockEntity.toModel() = BlockedContactToDB(
    id = id.toString(),
    fileAs = fileAs,
    primaryPhone = primaryPhone,
    createdAt = createdAt,
    updatedAt = updatedAt,
    blockCount = blockCount
)

fun BlockedContactToDB.toEntity() = ContactVloBlockEntity(
    id = id,
    fileAs = fileAs,
    primaryPhone = primaryPhone.toString(),
    createdAt = createdAt,
    updatedAt = updatedAt,
    blockCount = blockCount
)

fun List<BlockedContactToDB>.toEntityList(): List<ContactVloBlockEntity> {
    return this.map { it.toEntity() }
}

fun List<ContactVloBlockEntity>.toModelList(): List<BlockedContactToDB> {
    return this.map { it.toModel() }
} 