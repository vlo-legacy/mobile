package com.f19.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.f19.model.ContactLocal

@Entity(tableName = "favorite_contacts")
data class FavoriteContactEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val phoneNumber: String,
    val photoUri: String?,
    val starred: Int,
    val lookupKey: String?,
    val contactId: Long,
    val lastUpdated: Long = System.currentTimeMillis(),
    val orderIndex: Int = 0
) {
    fun toContact(): ContactLocal {
        return ContactLocal(
            id = id,
            name = name,
            phoneNumbers = phoneNumber,
            photoUri = photoUri,
            starred = starred,
            lookupKey = lookupKey,
            contactId = contactId
        )
    }

    companion object {
        fun fromContact(contactLocal: ContactLocal, orderIndex: Int = 0): FavoriteContactEntity {
            return FavoriteContactEntity(
                id = contactLocal.id,
                name = contactLocal.name,
                phoneNumber = contactLocal.phoneNumbers,
                photoUri = contactLocal.photoUri,
                starred = contactLocal.starred,
                lookupKey = contactLocal.lookupKey,
                contactId = contactLocal.contactId,
                orderIndex = orderIndex
            )
        }
    }
}