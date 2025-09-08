package com.f19.local.mapper

import com.f19.local.model.FavoriteContactEntity
import com.f19.model.ContactLocal

fun FavoriteContactEntity.toContact(): ContactLocal {
    return ContactLocal(
        id = this.id,
        name = this.name,
        phoneNumbers = this.phoneNumber,
        photoUri = this.photoUri,
        starred = this.starred,
//        lookupKey = this.lookupKey,
//        contactId = this.contactId
    )
}

fun ContactLocal.toEntity(): FavoriteContactEntity {
    return FavoriteContactEntity(
        id = this.id,
        name = this.name,
        phoneNumber = this.phoneNumbers,
        photoUri = this.photoUri,
        starred = this.starred,
//        lookupKey = this.lookupKey,
//        contactId = this.contactId
    )
}

fun ContactLocal.toEntity(orderIndex: Int): FavoriteContactEntity {
    return FavoriteContactEntity(
        id = this.id,
        name = this.name,
        phoneNumber = this.phoneNumbers,
        photoUri = this.photoUri,
        starred = this.starred,
//        lookupKey = this.lookupKey,
//        contactId = this.contactId,
        orderIndex = orderIndex
    )
}

fun List<ContactLocal>.toEntityList(): List<FavoriteContactEntity> {
    return this.mapIndexed { index, contactLocal ->
        contactLocal.toEntity(index)
    }
}

fun List<FavoriteContactEntity>.toContactList(): List<ContactLocal> {
    return this.map { it.toContact() }
} 