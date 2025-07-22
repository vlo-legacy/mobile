package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.ContactVloBlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactVloBlockDAO {
    
    // Query operations
    @Query("SELECT * FROM contactVloBlocks ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<ContactVloBlockEntity>?>
    
    @Query("SELECT * FROM contactVloBlocks WHERE blocked = 1 ORDER BY updatedAt DESC")
    fun getBlockedContacts(): Flow<List<ContactVloBlockEntity>?>
    
    @Query("SELECT * FROM contactVloBlocks WHERE favorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteContacts(): Flow<List<ContactVloBlockEntity>?>
    
    @Query("SELECT * FROM contactVloBlocks WHERE id = :id")
    suspend fun getById(id: String): ContactVloBlockEntity?
    
    @Query("SELECT * FROM contactVloBlocks WHERE phone = :phone")
    suspend fun getByPhone(phone: String): ContactVloBlockEntity?
    
    @Query("SELECT EXISTS(SELECT * FROM contactVloBlocks WHERE phone = :phone)")
    suspend fun isPhoneBlocked(phone: String): Boolean
    
    // Insert operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: ContactVloBlockEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contacts: List<ContactVloBlockEntity>)
    
    // Update operations
    @Update
    suspend fun update(contact: ContactVloBlockEntity)
    
    @Query("UPDATE contactVloBlocks SET blocked = :blocked, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateBlockedStatus(id: String, blocked: Boolean, updatedAt: Long = System.currentTimeMillis())
    
    @Query("UPDATE contactVloBlocks SET favorite = :favorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, favorite: Boolean, updatedAt: Long = System.currentTimeMillis())
    
    // Delete operations
    @Delete
    suspend fun delete(contact: ContactVloBlockEntity)
    
    @Query("DELETE FROM contactVloBlocks WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("DELETE FROM contactVloBlocks WHERE phone = :phone")
    suspend fun deleteByPhone(phone: String)
    
    @Query("DELETE FROM contactVloBlocks")
    suspend fun deleteAll()
    
    // Utility operations
    @Query("SELECT COUNT(*) FROM contactVloBlocks")
    suspend fun getCount(): Int
    
    @Query("SELECT COUNT(*) FROM contactVloBlocks WHERE blocked = 1")
    suspend fun getBlockedCount(): Int
    
    @Query("SELECT COUNT(*) FROM contactVloBlocks WHERE favorite = 1")
    suspend fun getFavoriteCount(): Int
} 