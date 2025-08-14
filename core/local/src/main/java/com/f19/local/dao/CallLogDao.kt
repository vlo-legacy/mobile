package com.f19.local.dao

import androidx.room.*
import com.f19.local.entity.CallLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CallLogDao {
    
    @Query("SELECT * FROM call_logs ORDER BY start_ts DESC")
    fun getAllCallLogs(): Flow<List<CallLogEntity>>
    
    @Query("SELECT * FROM call_logs WHERE phone_number = :phoneNumber ORDER BY start_ts DESC")
    fun getCallLogsByPhoneNumber(phoneNumber: String): Flow<List<CallLogEntity>>
    
    @Query("SELECT * FROM call_logs ORDER BY start_ts DESC LIMIT :limit")
    fun getRecentCallLogs(limit: Int): Flow<List<CallLogEntity>>
    
    @Query("SELECT * FROM call_logs WHERE start_ts >= :startTime ORDER BY start_ts DESC")
    fun getCallLogsFromTime(startTime: Long): Flow<List<CallLogEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLogEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLogs(callLogs: List<CallLogEntity>)
    
    @Update
    suspend fun updateCallLog(callLog: CallLogEntity)
    
    @Update
    suspend fun updateCallLogs(callLogs: List<CallLogEntity>)
    
    @Delete
    suspend fun deleteCallLog(callLog: CallLogEntity)
    
    @Query("DELETE FROM call_logs WHERE phone_number = :phoneNumber")
    suspend fun deleteCallLogsByPhoneNumber(phoneNumber: String)
    
    @Query("DELETE FROM call_logs")
    suspend fun deleteAllCallLogs()
    
    @Query("SELECT COUNT(*) FROM call_logs")
    suspend fun getCallLogsCount(): Int
    
    @Query("SELECT * FROM call_logs WHERE start_ts = :startTime AND phone_number = :phoneNumber LIMIT 1")
    suspend fun getCallLogByStartTimeAndPhone(startTime: Long, phoneNumber: String): CallLogEntity?
    
    @Query("SELECT * FROM call_logs WHERE phone_number = :phoneNumber AND start_ts >= :startOfDay AND start_ts < :endOfDay ORDER BY start_ts DESC LIMIT 1")
    suspend fun getCallLogByPhoneAndDate(phoneNumber: String, startOfDay: Long, endOfDay: Long): CallLogEntity?
} 