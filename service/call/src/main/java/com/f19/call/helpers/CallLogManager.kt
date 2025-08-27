package com.f19.call.helpers

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.model.RecentCall
import com.f19.local.repository.CallLogLocalRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class CallLogManager(
    private val context: Context,
    private val callLogLocalRepository: CallLogLocalRepository,
) {
    private val recentsHelper = RecentsHelper(context)
    
    // Thêm mutex để tránh race condition
    private val syncMutex = Mutex()
    
    // Thêm flag để track sync status
    private var isCurrentlySyncing = false

    @RequiresApi(Build.VERSION_CODES.O)
    fun initCallLog(existingRecentCalls: List<RecentCall>, coroutineScope: CoroutineScope) {
        coroutineScope.launch {
            syncMutex.withLock {
                if (isCurrentlySyncing) {
                    Log.d("CallLogDB", "Sync already in progress, skipping")
                    return@launch
                }
                
                val isFirstTime = checkIfFirstTimeSync()
                if (isFirstTime) {
                    isCurrentlySyncing = true
                    try {
                        refreshCallLog(true, existingRecentCalls, coroutineScope)
                    } finally {
                        isCurrentlySyncing = false
                    }
                } else {
                    // Nếu đã sync rồi, chỉ refresh cuộc gọi mới
                    refreshNewCallLogs(coroutineScope, existingRecentCalls)
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun refreshCallLog(
        loadAll: Boolean = true,
        existingRecentCalls: List<RecentCall>,
        coroutineScope: CoroutineScope,
    ) {
        // Sử dụng limit hợp lý thay vì Int.MAX_VALUE
        val queryCount = if (loadAll) 1000 else RecentsHelper.QUERY_LIMIT
        Log.d("CallLogDB", "Starting refreshCallLog with queryCount: $queryCount")

        if (context.config.groupSubsequentCalls) {
            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) { calls ->
                safeCallLogProcessing(calls, coroutineScope, loadAll)
            }
        } else {
            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) { calls ->
                val groupedCalls = groupCallsByDay(calls)
                safeCallLogProcessing(groupedCalls, coroutineScope, loadAll)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun safeCallLogProcessing(calls: List<RecentCall>, coroutineScope: CoroutineScope, isFirstTime: Boolean) {
        coroutineScope.launch {
            try {
                prepareCallLogAndSaveToDatabase(calls, coroutineScope, isFirstTime)
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error in safeCallLogProcessing", e)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun prepareCallLogAndSaveToDatabase(
        calls: List<RecentCall>,
        coroutineScope: CoroutineScope,
        isFirstTime: Boolean
    ) {
        if (calls.isEmpty()) {
            Log.d("CallLogDB", "No calls to process")
            return
        }

        Log.d("CallLogDB", "Processing ${calls.size} calls, isFirstTime: $isFirstTime")

        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            coroutineScope.launch(Dispatchers.Default) {
                try {
                    // Sử dụng parameter isFirstTime thay vì check lại
                    if (isFirstTime) {
                        // Lần đầu: Đồng bộ toàn bộ lịch sử cuộc gọi
                        Log.d("CallLogDB", "Starting first time sync with ${calls.size} calls")
                        val success = syncAllCallHistoryToDatabase(calls)
                        if (success) {
                            markFirstTimeSyncComplete()
                        }
                    } else {
                        // Những lần sau: Chỉ xử lý cuộc gọi mới
                        Log.d("CallLogDB", "Processing new calls: ${calls.size} calls")
                        processNewCallLogs(calls)
                    }

                    Log.d("CallLogDB", "Finished processing calls")
                } catch (e: Exception) {
                    Log.e("CallLogDB", "Error in prepareCallLogAndSaveToDatabase", e)
                }
            }
        }
    }

    /**
     * Luồng 1: Đồng bộ toàn bộ lịch sử cuộc gọi vào database (lần đầu)
     * Calls đã được nhóm theo ngày trước khi gọi function này
     */
    private suspend fun syncAllCallHistoryToDatabase(calls: List<RecentCall>): Boolean {
        return try {
            Log.d(
                "CallLogDB",
                "First time sync: Processing ${calls.size} calls (already grouped by day)"
            )

            val callLogEntities = mutableListOf<com.f19.local.entity.CallLogEntity>()

            for (call in calls) {
                // Tạo entities cho tất cả cuộc gọi (bao gồm cả main call)
                val allCallEntities = call.groupedCalls?.let { groupedCalls ->
                    if (groupedCalls.isNotEmpty()) {
                        // Tạo entity cho main call
                        val mainCallEntity = createCallLogEntity(call)
                        // Tạo entities cho grouped calls
                        val groupedCallEntities = groupedCalls.map { groupedCall ->
                            createCallLogEntity(groupedCall)
                        }
                        // Kết hợp tất cả
                        listOf(mainCallEntity) + groupedCallEntities
                    } else {
                        // Chỉ có main call
                        listOf(createCallLogEntity(call))
                    }
                } ?: listOf(createCallLogEntity(call))

                // Sắp xếp lại theo thời gian giảm dần để đảm bảo main call là mới nhất
                val sortedCallEntities = allCallEntities.sortedByDescending { it.startTS }

                callLogEntities.addAll(sortedCallEntities)
            }

            // Thêm error handling cho database operation
            try {
                callLogLocalRepository.insertCallLogs(callLogEntities)
                Log.d(
                    "CallLogDB",
                    "First time sync: Successfully saved ${callLogEntities.size} call logs to database"
                )
                true
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error inserting call logs to database", e)
                false
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error in first time sync", e)
            false
        }
    }

    /**
     * Luồng 2: Xử lý cuộc gọi mới (những lần sau)
     * Calls đã được nhóm theo ngày, nhưng cần xử lý từng cuộc gọi để thêm vào grouped calls hiện có
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun processNewCallLogs(newCalls: List<RecentCall>) {
        try {
            Log.d("CallLogDB", "Processing ${newCalls.size} new calls (already grouped by day)")

            // Flatten tất cả calls (bao gồm cả grouped calls) để xử lý từng cuộc gọi
            val allCalls = mutableListOf<RecentCall>()
            for (call in newCalls) {
                allCalls.add(call)
            }

            Log.d("CallLogDB", "Processing ${allCalls.size} individual calls")

            for (newCall in allCalls) {
//                // Lấy ngày của cuộc gọi này
//                val callDate = java.time.Instant.ofEpochMilli(newCall.startTS)
//                    .atZone(java.time.ZoneId.systemDefault())
//                    .toLocalDate()
//                val dayStart = callDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
//                    .toEpochMilli()
//                val dayEnd =
//                    callDate.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
//                        .toEpochMilli()
//
//                // Kiểm tra xem đã có cuộc gọi của số này trong ngày này chưa
//                val existingCallToday = callLogLocalRepository.getCallLogByPhoneAndDate(
//                    newCall.phoneNumber, dayStart, dayEnd
//                )

                val groupedCallEntity = createCallLogEntity(newCall)


//                    val callEntityWithGrouped = mainCallEntity.copy(
//                        groupedCalls = listOf(groupedCallEntity)
//                    )

                callLogLocalRepository.insertCallLog(groupedCallEntity)
//                Log.d(
//                    "CallLogDB",
//                    "Added new call for ${newCall.phoneNumber} on ${callDate} at ${newCall.startTS}"
//                )

//                if (existingCallToday == null) {
//                    // Chưa có cuộc gọi nào của số này trong ngày này → thêm row mới
//                    val mainCallEntity = createCallLogEntity(newCall)
//                    val groupedCallEntity = createCallLogEntity(newCall)
//
//
////                    val callEntityWithGrouped = mainCallEntity.copy(
////                        groupedCalls = listOf(groupedCallEntity)
////                    )
//
//                    callLogLocalRepository.insertCallLog(groupedCallEntity)
//                    Log.d(
//                        "CallLogDB",
//                        "Added new call for ${newCall.phoneNumber} on ${callDate} at ${newCall.startTS}"
//                    )
//                } else {
//                    // Đã có cuộc gọi của số này trong ngày này → update grouped calls và sắp xếp lại
//                    val updatedGroupedCalls =
//                        (existingCallToday.groupedCalls ?: emptyList()).toMutableList()
//
//                    // Kiểm tra xem cuộc gọi này đã có trong groupedCalls chưa
//                    val callKey = "${newCall.phoneNumber}_${newCall.startTS}_${newCall.duration}"
//                    val isAlreadyInGrouped = updatedGroupedCalls.any { groupedCall ->
//                        "${groupedCall.phoneNumber}_${groupedCall.startTS}_${groupedCall.duration}" == callKey
//                    }
//
//                    if (!isAlreadyInGrouped) {
//                        // Thêm cuộc gọi mới vào groupedCalls
//                        val newCallEntity = createCallLogEntity(newCall)
//                        updatedGroupedCalls.add(newCallEntity)
//
//                        // Sắp xếp lại theo thời gian giảm dần (mới nhất trước)
//                        val sortedGroupedCalls =
//                            updatedGroupedCalls.sortedByDescending { it.startTS }
//
//                        // Lấy cuộc gọi mới nhất làm main call
//                        val newMainCall = sortedGroupedCalls.first()
//
//                        // Xóa record cũ để thay thế bằng record mới
//                        Log.d(
//                            "CallLogDB",
//                            "Deleting old record with main call: ${existingCallToday.startTS}"
//                        )
//                        callLogLocalRepository.deleteCallLog(existingCallToday)
//
//                        // Tạo record mới với cuộc gọi mới nhất làm main call
//                        val newCallEntityWithGrouped = newMainCall.copy(
//                            groupedCalls = sortedGroupedCalls
//                        )
//
//                        // Thêm record mới (sẽ tự động lên đầu do startTS mới nhất)
//                        Log.d(
//                            "CallLogDB",
//                            "Inserting new record with main call: ${newMainCall.startTS}"
//                        )
//                        callLogLocalRepository.insertCallLog(newCallEntityWithGrouped)
//                        Log.d(
//                            "CallLogDB",
//                            "Replaced old record with new main call for ${newCall.phoneNumber} on ${callDate}, total calls: ${sortedGroupedCalls.size}, new main call: ${newMainCall.startTS}"
//                        )
//                    } else {
//                        Log.d(
//                            "CallLogDB",
//                            "Call already exists in grouped calls: ${newCall.phoneNumber} at ${newCall.startTS}"
//                        )
//                    }
//                }
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error processing new call logs", e)
        }
    }

    /**
     * Sử dụng groupCallsByDay từ RecentsHelper để tránh duplicate code
     */
    private fun groupCallsByDay(calls: List<RecentCall>): List<RecentCall> {
        return recentsHelper.groupCallsByDay(calls)
    }

    /**
     * Tạo CallLogEntity từ RecentCall
     */
    private fun createCallLogEntity(call: RecentCall): com.f19.local.entity.CallLogEntity {
        return com.f19.local.entity.CallLogEntity(
            recentCallId = call.id.toString(),
            phoneNumber = call.phoneNumber,
            name = call.name,
            photoUri = call.photoUri,
            startTS = call.startTS,
            duration = call.duration,
            type = call.type,
            simID = call.simID,
            simColor = call.simColor,
            specificNumber = call.specificNumber,
            specificType = call.specificType,
            isUnknownNumber = call.isUnknownNumber,
            // Không set groupedCalls ở đây để tránh recursive call
//            groupedCalls = null
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun refreshNewCallLogs(coroutineScope: CoroutineScope, existingRecentCalls: List<RecentCall>) {
        coroutineScope.launch {
            try {
                // Lấy danh sách cuộc gọi hiện tại từ database
                val existingCallLogs = callLogLocalRepository.getAllCallLogs().first()

                // Tạo set các cuộc gọi hiện tại để kiểm tra nhanh
                val existingCallKeys = existingCallLogs.map { call ->
                    "${call.phoneNumber}_${call.startTS}_${call.duration}"
                }.toSet()

                Log.d("CallLogDB", "Existing calls in DB: ${existingCallLogs.size}")

                // Lấy cuộc gọi từ device với limit hợp lý
                val queryCount = 100 // Tăng lên 100 để đảm bảo không bỏ sót

                if (context.config.groupSubsequentCalls) {
                    recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) { calls ->
                        safeProcessNewCallsFromDevice(calls, existingCallKeys, coroutineScope)
                    }
                } else {
                    recentsHelper.getRecentCalls(existingRecentCalls, queryCount) { calls ->
                        val groupedCalls = groupCallsByDay(calls)
                        safeProcessNewCallsFromDevice(
                            groupedCalls,
                            existingCallKeys,
                            coroutineScope
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error in refreshNewCallLogs", e)
            }
        }
    }

    /**
     * Helper function để xử lý cuộc gọi mới từ device an toàn
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun safeProcessNewCallsFromDevice(
        deviceCalls: List<RecentCall>,
        existingCallKeys: Set<String>,
        coroutineScope: CoroutineScope
    ) {
        coroutineScope.launch {
            try {
                processNewCallsFromDevice(deviceCalls, existingCallKeys, coroutineScope)
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error in safeProcessNewCallsFromDevice", e)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun processNewCallsFromDevice(
        deviceCalls: List<RecentCall>,
        existingCallKeys: Set<String>,
        coroutineScope: CoroutineScope
    ) {
        try {
            val newCalls = mutableListOf<RecentCall>()

            for (call in deviceCalls) {
                val callKey = "${call.phoneNumber}_${call.startTS}_${call.duration}"

                if (!existingCallKeys.contains(callKey)) {
                    newCalls.add(call)
                    Log.d(
                        "CallLogDB",
                        "New call found: ${call.phoneNumber} at ${call.startTS} duration ${call.duration}"
                    )
                } else {
                    Log.d(
                        "CallLogDB",
                        "Call already exists: ${call.phoneNumber} at ${call.startTS} duration ${call.duration}"
                    )
                }
            }

            Log.d(
                "CallLogDB",
                "Found ${newCalls.size} new calls out of ${deviceCalls.size} total calls from device"
            )

            if (newCalls.isNotEmpty()) {
                prepareCallLogAndSaveToDatabase(newCalls, coroutineScope, false) // Pass false for isFirstTime
            } else {
                Log.d("CallLogDB", "No new calls found")
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error processing new calls from device", e)
        }
    }

    private fun checkIfFirstTimeSync(): Boolean {
        return try {
            !context.baseConfig.hasSyncedCallLogBefore
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error checking first time sync", e)
            true // Nếu có lỗi, coi như lần đầu
        }
    }

    /**
     * Đánh dấu đã đồng bộ lần đầu xong
     */
    private suspend fun markFirstTimeSyncComplete() {
        try {
            context.baseConfig.hasSyncedCallLogBefore = true
            Log.d("CallLogDB", "First time sync marked as complete")
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error marking first time sync complete", e)
        }
    }

    /**
     * Reset sync status (dùng cho testing hoặc khi cần sync lại từ đầu)
     */
    fun resetSyncStatus() {
        try {
            context.baseConfig.hasSyncedCallLogBefore = false
            Log.d("CallLogDB", "Sync status reset successfully")
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error resetting sync status", e)
        }
    }

    /**
     * Kiểm tra trạng thái sync hiện tại
     */
    fun getSyncStatus(): Boolean {
        return try {
            context.baseConfig.hasSyncedCallLogBefore
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error getting sync status", e)
            false
        }
    }
    
    /**
     * Lấy danh sách cuộc gọi được lọc theo type
     */
    suspend fun getFilteredCallLogs(callType: Int): List<RecentCall> {
        return try {
            Log.d("CallLogDB", "Getting filtered call logs for type: $callType")
            
            // Lấy tất cả cuộc gọi từ database
            val allCallLogEntities = callLogLocalRepository.getAllCallLogs().first()
            
            // Lọc theo type
            val filteredEntities = allCallLogEntities.filter { it.type == callType }
            
            Log.d("CallLogDB", "Found ${filteredEntities.size} calls for type $callType out of ${allCallLogEntities.size} total calls")
            
            // Chuyển đổi CallLogEntity thành RecentCall
            convertCallLogEntitiesToRecentCalls(filteredEntities)
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error getting filtered call logs for type $callType", e)
            emptyList()
        }
    }
    
    /**
     * Chuyển đổi CallLogEntity thành RecentCall
     */
    private fun convertCallLogEntitiesToRecentCalls(callLogEntities: List<com.f19.local.entity.CallLogEntity>): List<RecentCall> {
        if (callLogEntities.isEmpty()) return emptyList()
        
        return callLogEntities.map { entity ->
            RecentCall(
                id = entity.recentCallId.toInt(),
                phoneNumber = entity.phoneNumber,
                name = entity.name,
                photoUri = entity.photoUri,
                startTS = entity.startTS,
                duration = entity.duration,
                type = entity.type,
                simID = entity.simID,
                simColor = entity.simColor,
                specificNumber = entity.specificNumber,
                specificType = entity.specificType,
                isUnknownNumber = entity.isUnknownNumber,
                groupedCalls = null, // TODO: Implement grouped calls logic if needed
                userId = entity.userId,
                verified = entity.verified,
                profileType = entity.profileType,
                classification = entity.classification,
                description = entity.description,
                address = entity.address,
                birthDate = entity.birthDate,
                website = entity.website,
                email = entity.email,
                companyName = entity.companyName,
                position = entity.position,
                companyAddress = entity.companyAddress,
                companyWebsite = entity.companyWebsite
            )
        }
    }
    
    /**
     * Lấy danh sách cuộc gọi được lọc theo page string
     */
    suspend fun getFilteredCallLogsByPage(page: String): List<RecentCall> {
        val callType = when (page) {
            "outgoing" -> 2 // OUTGOING
            "incoming" -> 1 // INCOMING  
            "missed" -> 3 // MISSED
            "blocked" -> 6 // BLOCKED
            else -> -1
        }
        
        return if (callType != -1) {
            getFilteredCallLogs(callType)
        } else {
            emptyList()
        }
    }
    
    /**
     * Xóa cuộc gọi từ database và device
     */
    suspend fun deleteRecentCalls(recentCalls: List<RecentCall>, onComplete: () -> Unit = {}) {
        try {
            Log.d("CallLogDB", "Deleting ${recentCalls.size} recent calls")
            
            // 1. Xóa từ database trước
            val recentCallIds = recentCalls.map { it.id.toString() }
            val databaseDeleteSuccess = deleteCallLogsFromDatabaseByRecentCallId(recentCallIds)
            
            if (databaseDeleteSuccess) {
                // 2. Chỉ xóa từ device nếu database xóa thành công
                val deviceCallIds = recentCalls.map { it.id }
                deleteCallLogsFromDevice(deviceCallIds, onComplete)
            } else {
                Log.e("CallLogDB", "Failed to delete from database, skipping device deletion")
                onComplete()
            }
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error deleting recent calls", e)
            onComplete()
        }
    }
    
    /**
     * Xóa cuộc gọi từ database theo recentCallId
     * @return true nếu xóa thành công, false nếu có lỗi
     */
    private suspend fun deleteCallLogsFromDatabaseByRecentCallId(recentCallIds: List<String>): Boolean {
        return try {
            Log.d("CallLogDB", "Deleting ${recentCallIds.size} calls from database by recentCallId")
            
            var successCount = 0
            var totalCount = recentCallIds.size
            
            // Xóa từng call log theo recentCallId
            recentCallIds.forEach { recentCallId ->
                try {
                    val callLogEntities = callLogLocalRepository.getCallLogsByRecentCallId(recentCallId)
                    if (callLogEntities.isNotEmpty()) {
                        callLogLocalRepository.deleteCallLogs(callLogEntities)
                        successCount++
                        Log.d("CallLogDB", "Deleted call log from database: recentCallId=$recentCallId")
                    } else {
                        Log.w("CallLogDB", "Call log not found in database: recentCallId=$recentCallId")
                    }
                } catch (e: Exception) {
                    Log.e("CallLogDB", "Error deleting call log with recentCallId=$recentCallId", e)
                }
            }
            
            val success = successCount == totalCount
            if (success) {
                Log.d("CallLogDB", "Successfully deleted all ${successCount} calls from database")
            } else {
                Log.w("CallLogDB", "Partially deleted: $successCount/$totalCount calls from database")
            }
            
            success
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error deleting call logs from database", e)
            false
        }
    }
    
    /**
     * Xóa cuộc gọi từ database theo ID (legacy method)
     * @return true nếu xóa thành công, false nếu có lỗi
     */
    private suspend fun deleteCallLogsFromDatabase(callIds: List<Long>): Boolean {
        return try {
            Log.d("CallLogDB", "Deleting ${callIds.size} calls from database")
            
            var successCount = 0
            var totalCount = callIds.size
            
            // Xóa từng call log theo ID
            callIds.forEach { callId ->
                try {
                    val callLogEntity = callLogLocalRepository.getCallLogById(callId)
                    if (callLogEntity != null) {
                        callLogLocalRepository.deleteCallLog(callLogEntity)
                        successCount++
                        Log.d("CallLogDB", "Deleted call log from database: ID=$callId")
                    } else {
                        Log.w("CallLogDB", "Call log not found in database: ID=$callId")
                    }
                } catch (e: Exception) {
                    Log.e("CallLogDB", "Error deleting call log with ID=$callId", e)
                }
            }
            
            val success = successCount == totalCount
            if (success) {
                Log.d("CallLogDB", "Successfully deleted all ${successCount} calls from database")
            } else {
                Log.w("CallLogDB", "Partially deleted: $successCount/$totalCount calls from database")
            }
            
            success
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error deleting call logs from database", e)
            false
        }
    }
    
    /**
     * Xóa cuộc gọi từ device
     */
    private fun deleteCallLogsFromDevice(callIds: List<Int>, onComplete: () -> Unit) {
        try {
            Log.d("CallLogDB", "Deleting ${callIds.size} calls from device")
            
            // Sử dụng RecentsHelper để xóa từ device
            recentsHelper.removeRecentCalls(callIds) {
                Log.d("CallLogDB", "Successfully deleted ${callIds.size} calls from device")
                onComplete()
            }
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error deleting call logs from device", e)
            onComplete()
        }
    }
    
    /**
     * Xóa tất cả cuộc gọi theo type
     */
    suspend fun deleteAllCallsByType(callType: Int, onComplete: () -> Unit = {}) {
        try {
            Log.d("CallLogDB", "Deleting all calls with type: $callType")
            
            // Lấy tất cả cuộc gọi theo type
            val callsToDelete = getFilteredCallLogs(callType)
            
            if (callsToDelete.isNotEmpty()) {
                deleteRecentCalls(callsToDelete, onComplete)
            } else {
                Log.d("CallLogDB", "No calls found with type: $callType")
                onComplete()
            }
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error deleting all calls by type", e)
            onComplete()
        }
    }
    
    /**
     * Xóa tất cả cuộc gọi theo page
     */
    suspend fun deleteAllCallsByPage(page: String, onComplete: () -> Unit = {}) {
        val callType = when (page) {
            "outgoing" -> 2 // OUTGOING
            "incoming" -> 1 // INCOMING  
            "missed" -> 3 // MISSED
            "blocked" -> 6 // BLOCKED
            else -> -1
        }
        
        if (callType != -1) {
            deleteAllCallsByType(callType, onComplete)
        } else {
            Log.w("CallLogDB", "Invalid page for deletion: $page")
            onComplete()
        }
    }

    /**
     * Xử lý cuộc gọi mới từ EventBus
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun handleNewCallFromEventBus(existingRecentCalls: List<RecentCall>, coroutineScope: CoroutineScope) {
        coroutineScope.launch {
            try {
                Log.d("CallLogDB", "Handling new call from EventBus")

                // Lấy cuộc gọi mới nhất từ device (chỉ lấy 5 cuộc gọi gần nhất)
                val queryCount = 5

                // Sử dụng suspendCoroutine để xử lý callback-based functions
                val latestCall = suspendCoroutine<RecentCall?> { continuation ->
                    if (context.config.groupSubsequentCalls) {
                        recentsHelper.getGroupedRecentCalls(
                            existingRecentCalls,
                            queryCount
                        ) { calls ->
                            val result = calls.firstOrNull()
                            continuation.resume(result)
                        }
                    } else {
                        recentsHelper.getRecentCalls(existingRecentCalls, queryCount) { calls ->
                            val groupedCalls = groupCallsByDay(calls)
                            val result = groupedCalls.firstOrNull()
                            continuation.resume(result)
                        }
                    }
                }

                if (latestCall != null) {
                    processSingleNewCall(latestCall)
                } else {
                    Log.d("CallLogDB", "No recent calls found from device")
                }

            } catch (e: Exception) {
                Log.e("CallLogDB", "Error handling new call from EventBus", e)
            }
        }
    }

    /**
     * Xử lý một cuộc gọi mới duy nhất
     */
    private suspend fun processSingleNewCall(newCall: RecentCall) {
        try {
            Log.d(
                "CallLogDB",
                "Processing single new call: ${newCall.phoneNumber} at ${newCall.startTS}"
            )

            val mainCallEntity = createCallLogEntity(newCall)
            callLogLocalRepository.insertCallLog(mainCallEntity)

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error processing single new call", e)
        }
    }
}