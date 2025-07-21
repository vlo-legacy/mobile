package com.f19.local.repository

import com.f19.model.response.BlockedContact
import kotlinx.coroutines.flow.Flow

interface ContactVloBlockRepository {
    // Query operations
    suspend fun getAllContacts(): Flow<List<BlockedContact>?>
    suspend fun getBlockedContacts(): Flow<List<BlockedContact>?>
    suspend fun getFavoriteContacts(): Flow<List<BlockedContact>?>
    suspend fun getContactById(id: String): BlockedContact?
    suspend fun getContactByPhone(phone: String): BlockedContact?
    suspend fun isPhoneBlocked(phone: String): Boolean
    
    // Insert operations
    suspend fun insertContact(contact: BlockedContact)
    suspend fun insertAllContacts(contacts: List<BlockedContact>)
    
    // Update operations
    suspend fun updateContact(contact: BlockedContact)
    suspend fun updateBlockedStatus(id: String, blocked: Boolean)
    suspend fun updateFavoriteStatus(id: String, favorite: Boolean)
    
    // Delete operations
    suspend fun deleteContact(contact: BlockedContact)
    suspend fun deleteContactById(id: String)
    suspend fun deleteContactByPhone(phone: String)
    suspend fun deleteAllContacts()
    
    // Utility operations
    suspend fun getContactCount(): Int
    suspend fun getBlockedCount(): Int
    suspend fun getFavoriteCount(): Int
    
    // Cache operations
    suspend fun clearCache()
} 