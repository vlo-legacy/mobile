package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.ContactVloBlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactVloBlockDAO {
    
    // Query operations
    @Query("SELECT * FROM contactVloBlocks ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<ContactVloBlockEntity>?>
    
    @Query("SELECT * FROM contactVloBlocks ORDER BY updatedAt DESC")
    fun getBlockedContacts(): Flow<List<ContactVloBlockEntity>?>
    
    @Query("SELECT * FROM contactVloBlocks WHERE id = :id")
    suspend fun getById(id: String): ContactVloBlockEntity?
    
    @Query("SELECT * FROM contactVloBlocks WHERE primaryPhone = :phone")
    suspend fun getByPhone(phone: String): ContactVloBlockEntity?
    
    @Query("SELECT EXISTS(SELECT * FROM contactVloBlocks WHERE primaryPhone = :phone)")
    suspend fun isPhoneBlocked(phone: String): Boolean
    
    @Query("SELECT * FROM contactVloBlocks ORDER BY blockCount DESC")
    fun getBlockedContactsByBlockCount(): Flow<List<ContactVloBlockEntity>?>
    
    @Query("SELECT * FROM contactVloBlocks ORDER BY createdAt DESC")
    fun getBlockedContactsByCreatedAt(): Flow<List<ContactVloBlockEntity>?>
    
    // Insert operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: ContactVloBlockEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contacts: List<ContactVloBlockEntity>)
    
    // Update operations
    @Update
    suspend fun update(contact: ContactVloBlockEntity)
    
    @Query("UPDATE contactVloBlocks SET blockCount = blockCount + 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun incrementBlockCount(id: String, updatedAt: Long = System.currentTimeMillis())
    
    @Query("UPDATE contactVloBlocks SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTimestamp(id: String, updatedAt: Long = System.currentTimeMillis())
    
    // Delete operations
    @Delete
    suspend fun delete(contact: ContactVloBlockEntity)
    
    @Query("DELETE FROM contactVloBlocks WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("DELETE FROM contactVloBlocks WHERE primaryPhone = :phone")
    suspend fun deleteByPhone(phone: String)
    
    @Query("DELETE FROM contactVloBlocks")
    suspend fun deleteAll()
    
    // Utility operations
    @Query("SELECT COUNT(*) FROM contactVloBlocks")
    suspend fun getCount(): Int
    
    @Query("SELECT SUM(blockCount) FROM contactVloBlocks")
    suspend fun getTotalBlockCount(): Int?
    
    @Query("SELECT AVG(blockCount) FROM contactVloBlocks")
    suspend fun getAverageBlockCount(): Double?
    
    @Query("SELECT MAX(blockCount) FROM contactVloBlocks")
    suspend fun getMaxBlockCount(): Int?
} 