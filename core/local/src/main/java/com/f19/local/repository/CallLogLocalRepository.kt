package com.f19.local.repository

import com.f19.local.dao.CallLogDao
import com.f19.local.entity.CallLogEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface CallLogLocalRepository {
    fun getAllCallLogs(): Flow<List<CallLogEntity>>
    fun getCallLogsByPhoneNumber(phoneNumber: String): Flow<List<CallLogEntity>>
    fun getRecentCallLogs(limit: Int): Flow<List<CallLogEntity>>
    fun getCallLogsFromTime(startTime: Long): Flow<List<CallLogEntity>>
    suspend fun insertCallLog(callLog: CallLogEntity)
    suspend fun insertCallLogs(callLogs: List<CallLogEntity>)
    suspend fun updateCallLog(callLog: CallLogEntity)
    suspend fun updateCallLogs(callLogs: List<CallLogEntity>)
    suspend fun deleteCallLog(callLog: CallLogEntity)
    suspend fun deleteCallLogsByPhoneNumber(phoneNumber: String)
    suspend fun deleteAllCallLogs()
    suspend fun getCallLogsCount(): Int
    suspend fun getCallLogByStartTimeAndPhone(startTime: Long, phoneNumber: String): CallLogEntity?
    suspend fun getCallLogByPhoneAndDate(phoneNumber: String, startOfDay: Long, endOfDay: Long): CallLogEntity?
    fun getCallLogsByType(type: Int): Flow<List<CallLogEntity>>
    suspend fun getCallLogById(id: Long): CallLogEntity?
    suspend fun getCallLogsByRecentCallId(recentCallId: String): List<CallLogEntity>
    suspend fun deleteCallLogs(callLogEntities: List<CallLogEntity>)
    suspend fun deleteCallLogById(id: Long)
    suspend fun updateNameByPhoneNumber(phoneNumber: String, name: String): Int
}