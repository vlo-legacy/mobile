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
     * Nhóm các RecentCall theo ngày - tất cả cuộc gọi của cùng một số điện thoại trong cùng một ngày
     * sẽ được nhóm thành một RecentCall duy nhất với groupedCalls chứa tất cả các cuộc gọi đó
     */
    private fun groupCallsByDay(calls: List<RecentCall>): List<RecentCall> {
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
    private fun createCallLogEntity(call: RecentCall): com.f19.local.entity.CallLogEntity {
        return com.f19.local.entity.CallLogEntity(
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
            groupedCalls = null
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
}