package com.f19.call.helpers

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.local.entity.CallLogEntity
import com.f19.local.repository.CallLogLocalRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class CallLogManager(
    private val context: Context,
    private val callLogLocalRepository: CallLogLocalRepository,
) {
    private val recentsHelper = RecentsHelper(context)

    @RequiresApi(Build.VERSION_CODES.O)
    fun initCallLog(existingRecentCalls: List<RecentCall>, coroutineScope: CoroutineScope) {
        val isFirstTime = checkIfFirstTimeSync()
        if (isFirstTime) {
            refreshCallLog(true, existingRecentCalls, coroutineScope)
        } else {
            // Nếu đã sync rồi, chỉ refresh cuộc gọi mới
            refreshNewCallLogs(coroutineScope, existingRecentCalls)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun refreshCallLog(
        loadAll: Boolean = true,
        existingRecentCalls: List<RecentCall>,
        coroutineScope: CoroutineScope,
    ) {
        val queryCount = if (loadAll) Int.MAX_VALUE else RecentsHelper.QUERY_LIMIT
//        val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

        if (context.config.groupSubsequentCalls) {
            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) { calls ->
                safeCallLogProcessing(calls, coroutineScope)
            }
        } else {
            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) { calls ->
                val groupedCalls = groupCallsByDay(calls)
                safeCallLogProcessing(groupedCalls, coroutineScope)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun safeCallLogProcessing(calls: List<RecentCall>, coroutineScope: CoroutineScope) {
        coroutineScope.launch {
            try {
                prepareCallLogAndSaveToDatabase(calls, coroutineScope)
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error in safeCallLogProcessing", e)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun prepareCallLogAndSaveToDatabase(
        calls: List<RecentCall>,
        coroutineScope: CoroutineScope
    ) {
        if (calls.isEmpty()) {
            Log.d("CallLogDB", "No calls to process")
            return
        }

        Log.d("CallLogDB", "Processing ${calls.size} calls")

        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            coroutineScope.launch(Dispatchers.Default) {
                try {
//                    val privateContacts = getPrivateContacts()
//                    val updatedCalls = updateNamesIfEmpty(
//                        maybeFilterPrivateCalls(calls, privateContacts),
//                        contacts,
//                        privateContacts
//                    )

                    // Kiểm tra xem đây là lần đầu đồng bộ hay cuộc gọi mới
                    val isFirstTimeSync = checkIfFirstTimeSync()
                    Log.d("CallLogDB", "Is first time sync: $isFirstTimeSync")

                    if (isFirstTimeSync) {
                        // Lần đầu: Đồng bộ toàn bộ lịch sử cuộc gọi
                        Log.d("CallLogDB", "Starting first time sync with ${calls.size} calls")
                        syncAllCallHistoryToDatabase(calls)
                    } else {
                        // Những lần sau: Chỉ xử lý cuộc gọi mới
                        Log.d("CallLogDB", "Processing new calls: ${calls.size} calls")
                        processNewCallLogs(calls)
                    }

                    Log.d("CallLogDB", "Finished processing calls")
                    // Bỏ phần cập nhật allLogs ở đây, để observeCallLogsFromDatabase() xử lý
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
    private suspend fun syncAllCallHistoryToDatabase(calls: List<RecentCall>) {
        try {
            Log.d(
                "CallLogDB",
                "First time sync: Processing ${calls.size} calls (already grouped by day)"
            )

            val callLogEntities = mutableListOf<CallLogEntity>()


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

                // Lấy cuộc gọi mới nhất làm main call
                val newMainCallEntity = sortedCallEntities.first()

                // Tạo main call entity với tất cả cuộc gọi đã sắp xếp
                val callEntityWithGrouped = newMainCallEntity.copy(
                    groupedCalls = sortedCallEntities
                )

                callLogEntities.add(callEntityWithGrouped)

                val totalCount = sortedCallEntities.size
                Log.d(
                    "CallLogDB",
                    "Saved call for ${call.phoneNumber} with $totalCount total calls, main call: ${newMainCallEntity.startTS}"
                )
            }

            callLogLocalRepository.insertCallLogs(callLogEntities)
            Log.d(
                "CallLogDB",
                "First time sync: Saved ${callLogEntities.size} call logs to database"
            )

            // Đánh dấu đã đồng bộ xong
            markFirstTimeSyncComplete()

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error in first time sync", e)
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
                call.groupedCalls?.let { groupedCalls ->
                    allCalls.addAll(groupedCalls)
                }
            }

            Log.d("CallLogDB", "Processing ${allCalls.size} individual calls")

            for (newCall in allCalls) {
                // Lấy ngày của cuộc gọi này
                val callDate = java.time.Instant.ofEpochMilli(newCall.startTS)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()
                val dayStart = callDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
                    .toEpochMilli()
                val dayEnd =
                    callDate.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
                        .toEpochMilli()

                // Kiểm tra xem đã có cuộc gọi của số này trong ngày này chưa
                val existingCallToday = callLogLocalRepository.getCallLogByPhoneAndDate(
                    newCall.phoneNumber, dayStart, dayEnd
                )

                if (existingCallToday == null) {
                    // Chưa có cuộc gọi nào của số này trong ngày này → thêm row mới
                    val mainCallEntity = createCallLogEntity(newCall)
                    val groupedCallEntity = createCallLogEntity(newCall)


                    val callEntityWithGrouped = mainCallEntity.copy(
                        groupedCalls = listOf(groupedCallEntity)
                    )

                    callLogLocalRepository.insertCallLog(callEntityWithGrouped)
                    Log.d(
                        "CallLogDB",
                        "Added new call for ${newCall.phoneNumber} on ${callDate} at ${newCall.startTS}"
                    )
                } else {
                    // Đã có cuộc gọi của số này trong ngày này → update grouped calls và sắp xếp lại
                    val updatedGroupedCalls =
                        (existingCallToday.groupedCalls ?: emptyList()).toMutableList()

                    // Kiểm tra xem cuộc gọi này đã có trong groupedCalls chưa
                    val callKey = "${newCall.phoneNumber}_${newCall.startTS}_${newCall.duration}"
                    val isAlreadyInGrouped = updatedGroupedCalls.any { groupedCall ->
                        "${groupedCall.phoneNumber}_${groupedCall.startTS}_${groupedCall.duration}" == callKey
                    }

                    if (!isAlreadyInGrouped) {
                        // Thêm cuộc gọi mới vào groupedCalls
                        val newCallEntity = createCallLogEntity(newCall)
                        updatedGroupedCalls.add(newCallEntity)

                        // Sắp xếp lại theo thời gian giảm dần (mới nhất trước)
                        val sortedGroupedCalls =
                            updatedGroupedCalls.sortedByDescending { it.startTS }

                        // Lấy cuộc gọi mới nhất làm main call
                        val newMainCall = sortedGroupedCalls.first()

                        // Xóa record cũ để thay thế bằng record mới
                        Log.d(
                            "CallLogDB",
                            "Deleting old record with main call: ${existingCallToday.startTS}"
                        )
                        callLogLocalRepository.deleteCallLog(existingCallToday)

                        // Tạo record mới với cuộc gọi mới nhất làm main call
                        val newCallEntityWithGrouped = newMainCall.copy(
                            groupedCalls = sortedGroupedCalls
                        )

                        // Thêm record mới (sẽ tự động lên đầu do startTS mới nhất)
                        Log.d(
                            "CallLogDB",
                            "Inserting new record with main call: ${newMainCall.startTS}"
                        )
                        callLogLocalRepository.insertCallLog(newCallEntityWithGrouped)
                        Log.d(
                            "CallLogDB",
                            "Replaced old record with new main call for ${newCall.phoneNumber} on ${callDate}, total calls: ${sortedGroupedCalls.size}, new main call: ${newMainCall.startTS}"
                        )
                    } else {
                        Log.d(
                            "CallLogDB",
                            "Call already exists in grouped calls: ${newCall.phoneNumber} at ${newCall.startTS}"
                        )
                    }
                }
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error processing new call logs", e)
        }
    }

    /**
     * Xử lý cuộc gọi mới từ EventBus
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun handleNewCallFromEventBus(
        existingRecentCalls: List<RecentCall>,
        coroutineScope: CoroutineScope
    ) {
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
    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun processSingleNewCall(newCall: RecentCall) {
        try {
            Log.d(
                "CallLogDB",
                "Processing single new call: ${newCall.phoneNumber} at ${newCall.startTS}"
            )

            // Lấy ngày hôm nay (00:00:00)
            val today = java.time.LocalDate.now()
            val todayStart =
                today.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            val todayEnd =
                today.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()
                    .toEpochMilli()

            // Kiểm tra xem đã có cuộc gọi của số này trong ngày hôm nay chưa
            val existingCallToday = callLogLocalRepository.getCallLogByPhoneAndDate(
                newCall.phoneNumber, todayStart, todayEnd
            )

            if (existingCallToday == null) {
                // Chưa có cuộc gọi nào của số này trong ngày hôm nay → thêm mới
                val mainCallEntity = createCallLogEntity(newCall)
                val groupedCallEntity = createCallLogEntity(newCall)

                val callEntityWithGrouped = mainCallEntity.copy(
                    groupedCalls = listOf(groupedCallEntity)
                )

                callLogLocalRepository.insertCallLog(callEntityWithGrouped)
                Log.d(
                    "CallLogDB",
                    "Added new call for today: ${newCall.phoneNumber} at ${newCall.startTS}"
                )
            } else {
                // Đã có cuộc gọi của số này trong ngày hôm nay → update grouped calls
                val updatedGroupedCalls =
                    (existingCallToday.groupedCalls ?: emptyList()).toMutableList()

                // Kiểm tra xem cuộc gọi này đã có trong groupedCalls chưa
                val callKey = "${newCall.phoneNumber}_${newCall.startTS}_${newCall.duration}"
                val isAlreadyInGrouped = updatedGroupedCalls.any { groupedCall ->
                    "${groupedCall.phoneNumber}_${groupedCall.startTS}_${groupedCall.duration}" == callKey
                }

                if (!isAlreadyInGrouped) {
                    // Thêm cuộc gọi mới vào groupedCalls
                    val newCallEntity = createCallLogEntity(newCall)
                    updatedGroupedCalls.add(newCallEntity)

                    // Sắp xếp lại theo thời gian giảm dần (mới nhất trước)
                    val sortedGroupedCalls = updatedGroupedCalls.sortedByDescending { it.startTS }

                    // Lấy cuộc gọi mới nhất làm main call
                    val newMainCall = sortedGroupedCalls.first()

                    // Cập nhật record cũ với cuộc gọi mới nhất làm main call và giữ nguyên ID
                    Log.d(
                        "CallLogDB",
                        "Updating existing record with new main call: ${newMainCall.startTS}"
                    )
                    val updatedCallEntity = existingCallToday.copy(
                        recentCallId = newMainCall.recentCallId,
                        phoneNumber = newMainCall.phoneNumber,
                        name = newMainCall.name,
                        photoUri = newMainCall.photoUri,
                        startTS = newMainCall.startTS,
                        duration = newMainCall.duration,
                        type = newMainCall.type,
                        simID = newMainCall.simID,
                        simColor = newMainCall.simColor,
                        specificNumber = newMainCall.specificNumber,
                        specificType = newMainCall.specificType,
                        isUnknownNumber = newMainCall.isUnknownNumber,
                        groupedCalls = sortedGroupedCalls
                    )

                    // Cập nhật record trong database
                    callLogLocalRepository.updateCallLog(updatedCallEntity)

                    Log.d(
                        "CallLogDB",
                        "Replaced old record with new main call for ${newCall.phoneNumber} today, total calls: ${sortedGroupedCalls.size}, new main call: ${newMainCall.startTS}"
                    )
                } else {
                    Log.d(
                        "CallLogDB",
                        "Call already exists in grouped calls: ${newCall.phoneNumber} at ${newCall.startTS}"
                    )
                }
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error processing single new call", e)
        }
    }

    /**
     * Nhóm các RecentCall theo ngày - tất cả cuộc gọi của cùng một số điện thoại trong cùng một ngày
     * sẽ được nhóm thành một RecentCall duy nhất với groupedCalls chứa tất cả các cuộc gọi đó
     */
    fun groupCallsByDay(calls: List<RecentCall>): List<RecentCall> {
        if (calls.isEmpty()) return calls

        Log.d("CallLogDB", "Starting groupCallsByDay with ${calls.size} calls")

        // Debug: Log tất cả calls trước khi nhóm
        calls.forEachIndexed { index, call ->
            Log.d(
                "CallLogDB",
                "Call $index: ${call.phoneNumber} - ${call.name} - ${call.startTS} - ${call.getDayCode()}"
            )
        }

        // Nhóm theo số điện thoại và ngày
        val groupedByPhoneAndDay = calls.groupBy { call ->
            val dayCode = call.getDayCode()
            // Chuẩn hóa số điện thoại để tránh vấn đề format khác nhau
            val normalizedPhone =
                call.phoneNumber.replace(" ", "").replace("-", "").replace("+84", "0")
            Pair(normalizedPhone, dayCode)
        }

        Log.d("CallLogDB", "Grouped into ${groupedByPhoneAndDay.size} groups")

        val result = mutableListOf<RecentCall>()

        for ((key, phoneCalls) in groupedByPhoneAndDay) {
            val (phoneNumber, dayCode) = key

            Log.d(
                "CallLogDB",
                "Processing group: $phoneNumber on $dayCode with ${phoneCalls.size} calls"
            )

            if (phoneCalls.size == 1) {
                // Chỉ có 1 cuộc gọi trong ngày, không cần nhóm
                result.add(phoneCalls.first())
                Log.d("CallLogDB", "Single call for $phoneNumber on $dayCode")
            } else {
                // Có nhiều cuộc gọi trong ngày, nhóm lại
                // Sắp xếp theo thời gian giảm dần (mới nhất trước)
                val sortedCalls = phoneCalls.sortedByDescending { it.startTS }

                // Debug: Log tất cả calls trong group này
                sortedCalls.forEachIndexed { index, call ->
                    Log.d(
                        "CallLogDB",
                        "  Group call $index: ${call.id} - ${call.phoneNumber} - ${call.startTS} - type: ${call.type}"
                    )
                }

                // Lấy cuộc gọi đầu tiên (mới nhất) làm main call
                val mainCall = sortedCalls.first()

                // Tạo grouped calls (tất cả cuộc gọi còn lại)
                val groupedCalls = sortedCalls.drop(1).toMutableList()

                // Tạo RecentCall mới với grouped calls
                val groupedRecentCall = mainCall.copy(
                    groupedCalls = groupedCalls
                )

                result.add(groupedRecentCall)

                Log.d(
                    "CallLogDB",
                    "Grouped ${phoneCalls.size} calls for $phoneNumber on $dayCode (main: ${mainCall.id}, grouped: ${groupedCalls.map { it.id }})"
                )
            }
        }

        // Sắp xếp kết quả theo thời gian giảm dần
        val finalResult = result.sortedByDescending { it.startTS }
        Log.d("CallLogDB", "Final result: ${finalResult.size} grouped calls")

        return finalResult
    }

    /**
     * Tạo CallLogEntity từ RecentCall
     */
    private fun createCallLogEntity(call: RecentCall): CallLogEntity {
        return CallLogEntity(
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
            groupedCalls = null,
            recentCallId = call.id,
            contactId = call.contactId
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


// Lấy cuộc gọi từ device (không giới hạn số lượng để đảm bảo không bỏ sót)
                val queryCount = 50 // Tăng lên 50 để đảm bảo không bỏ sót
//                val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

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
                prepareCallLogAndSaveToDatabase(newCalls, coroutineScope)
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
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error marking first time sync complete", e)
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

            Log.d(
                "CallLogDB",
                "Found ${filteredEntities.size} calls for type $callType out of ${allCallLogEntities.size} total calls"
            )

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
    private fun convertCallLogEntitiesToRecentCalls(callLogEntities: List<CallLogEntity>): List<RecentCall> {
        if (callLogEntities.isEmpty()) return emptyList()

        return callLogEntities.map { entity ->
            RecentCall(
                id = entity.id,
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
                contactId = entity.contactId,
                groupedCalls = entity.groupedCalls?.let { groupedCalls ->
                    groupedCalls.map { groupedEntity ->
                        RecentCall(
                            id = groupedEntity.recentCallId,
                            phoneNumber = groupedEntity.phoneNumber,
                            name = groupedEntity.name,
                            photoUri = groupedEntity.photoUri,
                            startTS = groupedEntity.startTS,
                            duration = groupedEntity.duration,
                            type = groupedEntity.type,
                            simID = groupedEntity.simID,
                            simColor = groupedEntity.simColor,
                            specificNumber = groupedEntity.specificNumber,
                            specificType = groupedEntity.specificType,
                            isUnknownNumber = groupedEntity.isUnknownNumber,
                            contactId = entity.contactId,
                        )
                    }.toMutableList()
                }
            )
//            RecentCall(
//                id = entity.recentCallId,
//                phoneNumber = entity.phoneNumber,
//                name = entity.name,
//                photoUri = entity.photoUri,
//                startTS = entity.startTS,
//                duration = entity.duration,
//                type = entity.type,
//                simID = entity.simID,
//                simColor = entity.simColor,
//                specificNumber = entity.specificNumber,
//                specificType = entity.specificType,
//                isUnknownNumber = entity.isUnknownNumber,
//                groupedCalls = entity.groupedCalls?.let { groupedCalls ->
//                    groupedCalls.map { groupedEntity ->
//                        RecentCall(
//                            id = groupedEntity.id,
//                            phoneNumber = groupedEntity.phoneNumber,
//                            name = groupedEntity.name,
//                            photoUri = groupedEntity.photoUri,
//                            startTS = groupedEntity.startTS,
//                            duration = groupedEntity.duration,
//                            type = groupedEntity.type,
//                            simID = groupedEntity.simID,
//                            simColor = groupedEntity.simColor,
//                            specificNumber = groupedEntity.specificNumber,
//                            specificType = groupedEntity.specificType,
//                            isUnknownNumber = groupedEntity.isUnknownNumber
//                        )
//                    }.toMutableList()
//                }, // TODO: Implement grouped calls logic if needed
//                userId = entity.userId,
//                verified = entity.verified,
//                profileType = entity.profileType,
//                classification = entity.classification,
//                description = entity.description,
//                address = entity.address,
//                birthDate = entity.birthDate,
//                website = entity.website,
//                email = entity.email,
//                companyName = entity.companyName,
//                position = entity.position,
//                companyAddress = entity.companyAddress,
//                companyWebsite = entity.companyWebsite
//            )
        }
    }

    /**
     * Xóa cuộc gọi từ database và device
     */
    suspend fun deleteRecentCalls(recentCalls: List<RecentCall>, onComplete: () -> Unit = {}) {
        try {
            Log.d("CallLogDB", "Deleting ${recentCalls.size} recent calls")

            // 1. Lọc lấy ID của main call để xóa từ database
            val mainCallIds = recentCalls.map { it.id.toString() }

            // 2. Lọc lấy ID của các cuộc gọi trong groupedCalls để xóa lịch sử
            val groupedCallIds = recentCalls.flatMap { recentCall ->
                recentCall.groupedCalls?.map { it.id } ?: emptyList()
            }

            // 3. Xóa từ database trước (sử dụng ID của main call)
            val databaseDeleteSuccess = deleteCallLogsFromDatabaseByRecentCallId(mainCallIds)

            if (databaseDeleteSuccess) {
                // 4. Chỉ xóa lịch sử từ device nếu database xóa thành công (sử dụng ID của grouped calls)
                if (groupedCallIds.isNotEmpty()) {
                    deleteCallLogsFromDevice(groupedCallIds, onComplete)
                } else {
                    onComplete()
                }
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
                    callLogLocalRepository.deleteCallLogById(recentCallId.toLong())
                    successCount++
                    Log.d("CallLogDB", "Deleted call log from database: recentCallId=$recentCallId")
                } catch (e: Exception) {
                    Log.e("CallLogDB", "Error deleting call log with recentCallId=$recentCallId", e)
                }
            }

            val success = successCount == totalCount
            if (success) {
                Log.d("CallLogDB", "Successfully deleted all ${successCount} calls from database")
            } else {
                Log.w(
                    "CallLogDB",
                    "Partially deleted: $successCount/$totalCount calls from database"
                )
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
    private fun deleteCallLogsFromDevice(callIds: List<Long>, onComplete: () -> Unit) {
        try {
            Log.d("CallLogDB", "Deleting ${callIds.size} calls from device")

            // Sử dụng RecentsHelper để xóa từ device
            recentsHelper.removeRecentCalls(callIds) {
                Log.d("CallLogDB", "Successfully deleted ${callIds.size} calls from device")

                // Thêm delay nhỏ để đảm bảo database được cập nhật hoàn toàn
                CoroutineScope(Dispatchers.Main).launch {
                    delay(100) // Delay 100ms
                    Log.d("CallLogDB", "Delete operation completed, calling onComplete")
                    onComplete()
                }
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
     * Lấy và chuyển đổi call logs từ database thành RecentCall với groupedCalls
     * @return List<RecentCall> đã được sắp xếp theo thời gian giảm dần
     */
    suspend fun getRecentCallsFromDatabase(): List<CallLogItem> {
        return try {
            Log.d("CallLogDB", "Getting recent calls from database")

            val callLogEntities = callLogLocalRepository.getAllCallLogs().first()
            val recentCalls = convertCallLogEntitiesToRecentCalls(callLogEntities)

            // Sắp xếp recentCalls theo thời gian giảm dần (mới nhất trước)
            val sortedRecentCalls = recentCalls.sortedByDescending { it.startTS }

            Log.d("CallLogDB", "Retrieved ${sortedRecentCalls.size} recent calls from database")

            groupCallsByDate(sortedRecentCalls)

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error getting recent calls from database", e)
            emptyList()
        }
    }

    /**
     * Observe real-time changes từ database và chuyển đổi thành CallLogItem
     * @return Flow<List<CallLogItem>> tự động cập nhật khi database thay đổi
     */
    fun observeRecentCallsFromDatabase(): kotlinx.coroutines.flow.Flow<List<CallLogItem>> {
        return callLogLocalRepository.getAllCallLogs()
            .map { callLogEntities ->
                try {
                    Log.d(
                        "CallLogDB",
                        "Observing database changes: ${callLogEntities.size} entities"
                    )

                    val recentCalls = convertCallLogEntitiesToRecentCalls(callLogEntities)

                    // Sắp xếp recentCalls theo thời gian giảm dần (mới nhất trước)
                    val sortedRecentCalls = recentCalls.sortedByDescending { it.startTS }

                    Log.d("CallLogDB", "Converted to ${sortedRecentCalls.size} recent calls")

                    groupCallsByDate(sortedRecentCalls)

                } catch (e: Exception) {
                    Log.e("CallLogDB", "Error processing database changes", e)
                    emptyList()
                }
            }
    }

    private fun groupCallsByDate(recentCalls: List<RecentCall>): List<CallLogItem> {
        val callLog = mutableListOf<CallLogItem>()
        var lastDayCode = ""
        for (call in recentCalls) {
            val currentDayCode = call.getDayCode()
            if (currentDayCode != lastDayCode) {
                callLog += CallLogItem.Date(timestamp = call.startTS, dayCode = currentDayCode)
                lastDayCode = currentDayCode
            }

            callLog += call
        }

        return callLog
    }

    /**
     * Lấy và chuyển đổi call logs từ database theo type cụ thể
     * @param page tên trang ("outgoing", "incoming", "missed", "blocked")
     * @return List<CallLogItem> đã được lọc theo type và sắp xếp theo thời gian giảm dần
     */
    suspend fun getRecentCallsFromDatabaseByPage(page: String): List<CallLogItem> {
        return try {
            val callType = when (page) {
                "outgoing" -> 2 // OUTGOING
                "incoming" -> 1 // INCOMING
                "missed" -> 3 // MISSED
                "blocked" -> 6 // BLOCKED
                else -> -1
            }

            if (callType == -1) {
                Log.w("CallLogDB", "Invalid page: $page")
                return emptyList()
            }

            Log.d(
                "CallLogDB",
                "Getting recent calls from database for page: $page (type: $callType)"
            )

            val callLogEntities = callLogLocalRepository.getAllCallLogs().first()

            // Lọc theo type
            val filteredEntities = callLogEntities.filter { it.type == callType }

            Log.d(
                "CallLogDB",
                "Found ${filteredEntities.size} calls for type $callType out of ${callLogEntities.size} total calls"
            )

            val recentCalls = convertCallLogEntitiesToRecentCalls(filteredEntities)

            // Sắp xếp recentCalls theo thời gian giảm dần (mới nhất trước)
            val sortedRecentCalls = recentCalls.sortedByDescending { it.startTS }

            Log.d(
                "CallLogDB",
                "Retrieved ${sortedRecentCalls.size} recent calls from database for page: $page"
            )

            groupCallsByDate(sortedRecentCalls)

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error getting recent calls from database for page: $page", e)
            emptyList()
        }
    }

    /**
     * Cập nhật tên cho tất cả các cuộc gọi có số điện thoại khớp
     * @param phoneNumber Số điện thoại cần tìm và cập nhật (có thể là 0389356271 hoặc +84389356271)
     * @param name Tên mới cần cập nhật
     */
    suspend fun updateNameForPhoneNumber(phoneNumber: String, name: String, photo: String) {
        try {
            Log.d("CallLogDB", "Updating name for phone number: $phoneNumber to: $name")

            // Normalize số điện thoại để tìm tất cả các format
            val normalizedNumbers = normalizePhoneNumber(phoneNumber)
            var totalUpdatedCount = 0

            // Approach 1: Sử dụng @Update với entities để trigger Room Flow
            for (number in normalizedNumbers) {
                val callLogsToUpdate =
                    callLogLocalRepository.getCallLogsByPhoneNumber(number).first()
                if (callLogsToUpdate.isNotEmpty()) {
                    val updatedCallLogs = callLogsToUpdate.map { callLog ->
                        callLog.copy(
                            name = if (name.isNotEmpty()) {
                                name
                            } else phoneNumber, photoUri = if (photo.isNotEmpty()) {
                                photo
                            } else ""
                        )
                    }
                    callLogLocalRepository.updateCallLogs(updatedCallLogs)
                    totalUpdatedCount += updatedCallLogs.size
                    Log.d(
                        "CallLogDB",
                        "Updated ${updatedCallLogs.size} records for format: $number using @Update"
                    )
                }
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error updating name for phone number: $phoneNumber", e)
        }
    }

    suspend fun updateNameForPhoneNumberWhenDeleteContact(phoneNumber: String) {
        try {

            // Normalize số điện thoại để tìm tất cả các format
            val normalizedNumbers = normalizePhoneNumber(phoneNumber)
            var totalUpdatedCount = 0

            // Approach 1: Sử dụng @Update với entities để trigger Room Flow
            for (number in normalizedNumbers) {
                val callLogsToUpdate =
                    callLogLocalRepository.getCallLogsByPhoneNumber(number).first()
                if (callLogsToUpdate.isNotEmpty()) {
                    val updatedCallLogs = callLogsToUpdate.map { callLog ->
                        callLog.copy(name = phoneNumber, photoUri = "")
                    }
                    callLogLocalRepository.updateCallLogs(updatedCallLogs)
                    totalUpdatedCount += updatedCallLogs.size
                }
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error updating name for phone number: $phoneNumber", e)
        }
    }

    /**
     * Normalize số điện thoại để tạo ra tất cả các format có thể
     * Ví dụ: 0389356271 -> ["0389356271", "+84389356271"]
     * Ví dụ: +84389356271 -> ["+84389356271", "0389356271"]
     */
    private fun normalizePhoneNumber(phoneNumber: String): List<String> {
        val normalized = mutableListOf<String>()
        val cleanNumber =
            phoneNumber.replace("[^+0-9]".toRegex(), "") // Loại bỏ ký tự không phải số

        when {
            // Số bắt đầu bằng +84 (Vietnam country code)
            cleanNumber.startsWith("+84") -> {
                normalized.add(cleanNumber) // +84389356271
                val localNumber = "0" + cleanNumber.substring(3) // 0389356271
                normalized.add(localNumber)
            }
            // Số bắt đầu bằng 84 (không có +)
            cleanNumber.startsWith("84") && cleanNumber.length > 10 -> {
                val withPlus = "+$cleanNumber" // +84389356271
                normalized.add(withPlus)
                normalized.add(cleanNumber) // 84389356271
                val localNumber = "0" + cleanNumber.substring(2) // 0389356271
                normalized.add(localNumber)
            }
            // Số bắt đầu bằng 0 (Vietnam local format)
            cleanNumber.startsWith("0") && cleanNumber.length >= 10 -> {
                normalized.add(cleanNumber) // 0389356271
                val internationalNumber = "+84" + cleanNumber.substring(1) // +84389356271
                normalized.add(internationalNumber)
            }
            // Các trường hợp khác
            else -> {
                normalized.add(cleanNumber)
                // Thử thêm +84 nếu là số 9 chữ số (có thể thiếu 0 đầu)
                if (cleanNumber.length == 9) {
                    normalized.add("0$cleanNumber") // 0389356271
                    normalized.add("+84$cleanNumber") // +84389356271
                }
            }
        }

        // Loại bỏ duplicates và return
        return normalized.distinct()
    }

}
