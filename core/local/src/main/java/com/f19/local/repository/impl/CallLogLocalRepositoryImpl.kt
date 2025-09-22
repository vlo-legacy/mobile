import com.f19.local.dao.CallLogDao
import com.f19.local.entity.CallLogEntity
import com.f19.local.repository.CallLogLocalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CallLogLocalRepositoryImpl @Inject constructor(
    private val callLogDao: CallLogDao
) : CallLogLocalRepository {
    
    override fun getAllCallLogs(): Flow<List<CallLogEntity>> = callLogDao.getAllCallLogs()
    
    override fun getCallLogsByPhoneNumber(phoneNumber: String): Flow<List<CallLogEntity>> = 
        callLogDao.getCallLogsByPhoneNumber(phoneNumber)
    
    override fun getRecentCallLogs(limit: Int): Flow<List<CallLogEntity>> = 
        callLogDao.getRecentCallLogs(limit)
    
    override fun getCallLogsFromTime(startTime: Long): Flow<List<CallLogEntity>> = 
        callLogDao.getCallLogsFromTime(startTime)
    
    override suspend fun insertCallLog(callLog: CallLogEntity) = callLogDao.insertCallLog(callLog)
    
    override suspend fun insertCallLogs(callLogs: List<CallLogEntity>) = callLogDao.insertCallLogs(callLogs)
    
    override suspend fun updateCallLog(callLog: CallLogEntity) = callLogDao.updateCallLog(callLog)
    
    override suspend fun updateCallLogs(callLogs: List<CallLogEntity>) = callLogDao.updateCallLogs(callLogs)
    
    override suspend fun deleteCallLog(callLog: CallLogEntity) = callLogDao.deleteCallLog(callLog)
    
    override suspend fun deleteCallLogsByPhoneNumber(phoneNumber: String) = 
        callLogDao.deleteCallLogsByPhoneNumber(phoneNumber)
    
    override suspend fun deleteAllCallLogs() = callLogDao.deleteAllCallLogs()
    
    override suspend fun getCallLogsCount(): Int = callLogDao.getCallLogsCount()
    
    override suspend fun getCallLogByStartTimeAndPhone(startTime: Long, phoneNumber: String): CallLogEntity? = 
        callLogDao.getCallLogByStartTimeAndPhone(startTime, phoneNumber)
        
    override suspend fun getCallLogByPhoneAndDate(phoneNumber: String, startOfDay: Long, endOfDay: Long): CallLogEntity? = 
        callLogDao.getCallLogByPhoneAndDate(phoneNumber, startOfDay, endOfDay)
        
    override fun getCallLogsByType(type: Int): Flow<List<CallLogEntity>> = 
        callLogDao.getCallLogsByType(type)
        
    override suspend fun getCallLogById(id: Long): CallLogEntity? = 
        callLogDao.getCallLogById(id)
        
    override suspend fun getCallLogsByRecentCallId(recentCallId: String): List<CallLogEntity> = 
        callLogDao.getCallLogsByRecentCallId(recentCallId)
        
    override suspend fun deleteCallLogs(callLogEntities: List<CallLogEntity>) {
        callLogDao.deleteCallLogs(callLogEntities)
    }
    
    override suspend fun deleteCallLogById(id: Long) = callLogDao.deleteCallLogById(id)
    
    override suspend fun updateNameByPhoneNumber(phoneNumber: String, name: String): Int = 
        callLogDao.updateNameByPhoneNumber(phoneNumber, name)
} 