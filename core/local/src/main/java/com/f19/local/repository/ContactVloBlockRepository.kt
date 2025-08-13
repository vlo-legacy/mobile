package com.f19.local.repository

import com.f19.model.response.BlockedContactToDB
import kotlinx.coroutines.flow.Flow

interface ContactVloBlockRepository {
    // Query operations
    suspend fun getAllContacts(): Flow<List<BlockedContactToDB>?>
    suspend fun getBlockedContacts(): Flow<List<BlockedContactToDB>?>
    suspend fun getBlockedContactsByBlockCount(): Flow<List<BlockedContactToDB>?>
    suspend fun getBlockedContactsByCreatedAt(): Flow<List<BlockedContactToDB>?>
    suspend fun getContactById(id: String): BlockedContactToDB?
    suspend fun getContactByPhone(phone: String): BlockedContactToDB?
    suspend fun isPhoneBlocked(phone: String): Boolean
    
    // Insert operations
    suspend fun insertContact(contact: BlockedContactToDB)
    suspend fun insertAllContacts(contacts: List<BlockedContactToDB>)
    
    // Update operations
    suspend fun updateContact(contact: BlockedContactToDB)
    suspend fun incrementBlockCount(id: String)
    suspend fun updateTimestamp(id: String)
    
    // Delete operations
    suspend fun deleteContact(contact: BlockedContactToDB)
    suspend fun deleteContactById(id: String)
    suspend fun deleteContactByPhone(phone: String)
    suspend fun deleteAllContacts()
    
    // Utility operations
    suspend fun getContactCount(): Int
    suspend fun getTotalBlockCount(): Int?
    suspend fun getAverageBlockCount(): Double?
    suspend fun getMaxBlockCount(): Int?
    
    // Cache operations
    suspend fun clearCache()
} 