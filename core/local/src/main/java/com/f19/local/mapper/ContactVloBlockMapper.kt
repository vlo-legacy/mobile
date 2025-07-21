package com.f19.local.mapper

import com.f19.local.model.ContactVloBlockEntity
import com.f19.model.response.BlockedContact

fun ContactVloBlockEntity.toModel() = BlockedContact(
    id = id,
    name = name,
    givenName = givenName,
    phone = phone,
    email = email,
    address = address,
    company = company,
    birthday = birthday,
    note = note,
    blocked = blocked,
    favorite = favorite
)

fun BlockedContact.toEntity() = ContactVloBlockEntity(
    id = id,
    name = name,
    givenName = givenName,
    phone = phone,
    email = email,
    address = address,
    company = company,
    birthday = birthday,
    note = note,
    blocked = blocked,
    favorite = favorite
)

fun List<BlockedContact>.toEntityList(): List<ContactVloBlockEntity> {
    return this.map { it.toEntity() }
}

fun List<ContactVloBlockEntity>.toModelList(): List<BlockedContact> {
    return this.map { it.toModel() }
} 