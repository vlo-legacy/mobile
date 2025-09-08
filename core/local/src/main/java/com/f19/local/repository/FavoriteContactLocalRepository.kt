package com.f19.local.repository

import com.f19.model.ContactLocal
import kotlinx.coroutines.flow.Flow

interface FavoriteContactLocalRepository {
    // Query operations
//    suspend fun getAllFavoriteContacts(): Flow<List<ContactLocal>>
    suspend fun getStarredFavoriteContacts(): Flow<List<ContactLocal>>
    suspend fun getFavoriteContactById(id: String): ContactLocal?
    suspend fun getFavoriteContactByPhone(phoneNumber: String): ContactLocal?
    suspend fun isPhoneNumberInFavorites(phoneNumber: String): Boolean
    suspend fun getFavoriteContactCount(): Int
//    suspend fun getStarredFavoriteContactCount(): Int
    suspend fun getLastUpdatedTime(): Long?
    
    // Insert operations
    suspend fun insertFavoriteContact(contactLocal: ContactLocal)
    suspend fun insertAllFavoriteContacts(contactLocals: List<ContactLocal>)
    
    // Update operations
    suspend fun updateFavoriteContact(contactLocal: ContactLocal)
//    suspend fun updateStarredStatus(id: String, starred: Int)
//    suspend fun updateOrderIndex(id: String, orderIndex: Int)
    suspend fun reorderFavoriteContacts(contactIds: List<String>)
    
    // Delete operations
    suspend fun deleteFavoriteContact(contactLocal: ContactLocal)
    suspend fun deleteFavoriteContactById(id: String)
    suspend fun deleteFavoriteContactByPhone(phoneNumber: String)
    suspend fun removeFavoriteContactByPhone(phoneNumber: String): Boolean
    suspend fun deleteAllFavoriteContacts()
    
    // Utility operations
    suspend fun isFirstTimeSetup(): Boolean
    suspend fun markFirstTimeSetupComplete()
} 