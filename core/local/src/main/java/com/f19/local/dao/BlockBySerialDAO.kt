package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.BlockBySerialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockBySerialDAO {
    
    // Query operations
    @Query("SELECT * FROM blockBySerial ORDER BY createdAt DESC")
    fun getAll(): Flow<List<BlockBySerialEntity>?>
    
    @Query("SELECT * FROM blockBySerial WHERE id = :id")
    suspend fun getById(id: String): BlockBySerialEntity?
    
    @Query("SELECT * FROM blockBySerial WHERE blockValue = :blockValue")
    suspend fun getByBlockValue(blockValue: String): BlockBySerialEntity?
    
    @Query("SELECT EXISTS(SELECT * FROM blockBySerial WHERE blockValue = :blockValue)")
    suspend fun isBlockValueExists(blockValue: String): Boolean
    
    @Query("SELECT EXISTS(SELECT * FROM blockBySerial WHERE :phoneNumber LIKE '%' || blockValue || '%')")
    suspend fun isPhoneContainsBlockValue(phoneNumber: String): Boolean

    @Query("""
        SELECT COUNT(*) FROM blockBySerial 
        WHERE (
            (serialType = 'STARTS_WITH' AND :phoneNumber LIKE blockValue || '%') OR
            (serialType = 'ENDS_WITH' AND :phoneNumber LIKE '%' || blockValue) OR
            (serialType = 'CONTAINS' AND :phoneNumber LIKE '%' || blockValue || '%')
        )
    """)
    suspend fun isPhoneNumberBlocked(phoneNumber: String): Int

    // Insert operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(blockBySerial: BlockBySerialEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(blockBySerialList: List<BlockBySerialEntity>)
    
    // Update operations
    @Update
    suspend fun update(blockBySerial: BlockBySerialEntity)
    
    // Delete operations
    @Delete
    suspend fun delete(blockBySerial: BlockBySerialEntity)
    
    @Query("DELETE FROM blockBySerial WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("DELETE FROM blockBySerial WHERE blockValue = :blockValue")
    suspend fun deleteByBlockValue(blockValue: String)
    
    @Query("DELETE FROM blockBySerial")
    suspend fun deleteAll()
    
    // Utility operations
    @Query("SELECT COUNT(*) FROM blockBySerial")
    suspend fun getCount(): Int

    @Query("DELETE FROM blockBySerial WHERE idToDelete = :idToDelete")
    suspend fun deleteByIdToDeleteValue(idToDelete: String)
} 