package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.FavoriteContactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteContactDAO {
    
//    @Query("SELECT * FROM favorite_contacts ORDER BY orderIndex ASC, name ASC")
//    fun getAllFavoriteContacts(): Flow<List<FavoriteContactEntity>>
//
    @Query("SELECT * FROM favorite_contacts WHERE starred = 1 ORDER BY orderIndex ASC, name ASC")
    fun getStarredFavoriteContacts(): Flow<List<FavoriteContactEntity>>
    
    @Query("SELECT * FROM favorite_contacts WHERE id = :id")
    suspend fun getFavoriteContactById(id: String): FavoriteContactEntity?
    
    @Query("SELECT * FROM favorite_contacts WHERE phoneNumber = :phoneNumber")
    suspend fun getFavoriteContactByPhone(phoneNumber: String): FavoriteContactEntity?
    
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_contacts WHERE phoneNumber = :phoneNumber)")
    suspend fun isPhoneNumberInFavorites(phoneNumber: String): Boolean
    
    @Query("SELECT COUNT(*) FROM favorite_contacts")
    suspend fun getFavoriteContactCount(): Int
    
//    @Query("SELECT COUNT(*) FROM favorite_contacts WHERE starred = 1")
//    suspend fun getStarredFavoriteContactCount(): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteContact(favoriteContact: FavoriteContactEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFavoriteContacts(favoriteContacts: List<FavoriteContactEntity>)
    
    @Update
    suspend fun updateFavoriteContact(favoriteContact: FavoriteContactEntity)
    
//    @Query("UPDATE favorite_contacts SET starred = :starred WHERE id = :id")
//    suspend fun updateStarredStatus(id: String, starred: Int)
//
    @Query("UPDATE favorite_contacts SET orderIndex = :orderIndex WHERE id = :id")
    suspend fun updateOrderIndex(id: String, orderIndex: Int)
    
//    @Query("UPDATE favorite_contacts SET orderIndex = CASE " +
//           "WHEN id = :movedId THEN :newIndex " +
//           "WHEN orderIndex >= :newIndex AND orderIndex < :oldIndex THEN orderIndex + 1 " +
//           "WHEN orderIndex <= :newIndex AND orderIndex > :oldIndex THEN orderIndex - 1 " +
//           "ELSE orderIndex END " +
//           "WHERE orderIndex BETWEEN :minIndex AND :maxIndex")
//    suspend fun reorderContacts(movedId: String, oldIndex: Int, newIndex: Int, minIndex: Int, maxIndex: Int)
    
    @Delete
    suspend fun deleteFavoriteContact(favoriteContact: FavoriteContactEntity)
    
    @Query("DELETE FROM favorite_contacts WHERE id = :id")
    suspend fun deleteFavoriteContactById(id: String)
    
    @Query("DELETE FROM favorite_contacts WHERE phoneNumber = :phoneNumber")
    suspend fun deleteFavoriteContactByPhone(phoneNumber: String)
    
    @Query("DELETE FROM favorite_contacts")
    suspend fun deleteAllFavoriteContacts()
    
    @Query("SELECT lastUpdated FROM favorite_contacts ORDER BY lastUpdated DESC LIMIT 1")
    suspend fun getLastUpdatedTime(): Long?
} 