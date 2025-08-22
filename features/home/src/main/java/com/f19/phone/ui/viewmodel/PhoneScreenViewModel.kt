package com.f19.phone.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.provider.Telephony
import android.util.Base64
import android.util.Log
import android.util.Size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.hasPermission
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.CallUtils
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.PERMISSION_READ_CONTACTS
import com.f19.call.helpers.PERMISSION_READ_SMS
import com.f19.call.helpers.RecentsHelper
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.helpers.isQPlus
import com.f19.call.model.CallContact
import com.f19.call.model.CallLogItem
import com.f19.call.model.Events
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.chat.create_message.viewmodel.NewConversationHelper
import com.f19.common.utils.HashUtils
import com.f19.domain.usecase.contact.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.CreateMultipleFavoriteContactsUseCase
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.GetContactsStatusUseCase
import com.f19.domain.usecase.contact.GetFavoriteContactsUseCase
import com.f19.domain.usecase.contact.SyncContactsUseCase
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.local.model.ProfileEntity
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.ContactLocal
import com.f19.model.request.CreateContactRequest
import com.f19.model.request.PhotoData
import com.f19.model.request.SyncContactsRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
//import com.f19.phone.data.CallLogRepository
//import com.f19.phone.ui.view.CallLogEntry
//import com.f19.phone.ui.view.CallType
//import com.f19.phone.ui.view.Seg
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.favorite_contacts.ItemData
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
//import kotlinx.coroutines.suspendCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
//import org.burnoutcrew.reorderable.ItemPosition
import javax.inject.Inject
import kotlin.collections.firstOrNull
import kotlin.collections.map
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import androidx.core.net.toUri
import com.f19.domain.usecase.search.GetProfilesBasicInfoUseCase
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.response.BlockedContactToDB

@HiltViewModel
class PhoneScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val createMultipleFavoriteContactsUseCase: CreateMultipleFavoriteContactsUseCase,
    private val getContactsStatusUseCase: GetContactsStatusUseCase,
    private val syncContactsUseCase: SyncContactsUseCase,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
    private val callLogLocalRepository: CallLogLocalRepository,
    private val profileLocalRepository: ProfileLocalRepository,
    private val viewProfileUseCase: ViewProfileUseCase,
    private val getProfilesBasicInfoUseCase: GetProfilesBasicInfoUseCase
) : ViewModel() {

    // Profile Helper để quản lý API calls với database integration
    private val profileHelper = PhoneScreenProfileHelper(
        coroutineScope = viewModelScope,
        profileRepository = profileLocalRepository,
        getProfilesBasicInfoUseCase = getProfilesBasicInfoUseCase
    )

    private val _uiState = MutableStateFlow(PhoneScreenState())
    val state = _uiState.asStateFlow()

    private val _favoriteContacts = mutableStateListOf<com.f19.model.ContactLocal>()

    private val recentsHelper = RecentsHelper(context)

    var dragFavoriteList by mutableStateOf(emptyList<ItemData>())

    private val _selectedItems = MutableStateFlow<Set<RecentCall>>(emptySet())
    val selectedItems = _selectedItems.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode = _selectionMode.asStateFlow()

    init {
        // Chỉ refresh call log nếu chưa sync lần đầu
        viewModelScope.launch {
            val isFirstTime = checkIfFirstTimeSync()
            if (isFirstTime) {
                refreshCallLog()
            } else {
                // Nếu đã sync rồi, chỉ refresh cuộc gọi mới
                refreshNewCallLogs()
            }
        }
        initializeFavoriteContacts()
        setupBlockedContactsObserver()
        fetchBlockedContactsVlo()
        observeCallLogsFromDatabase()

        // Khởi tạo đồng bộ danh bạ
        initializeContactsSync()

        //EventBus.getDefault().register(this)

        // Setup observer cho profile API results
        setupProfileApiObserver()

        // Setup observer cho profile database để đồng bộ data
        observeProfileDatabase()
    }

    /**
     * Thiết lập observer để lắng nghe thay đổi từ database
     * UI sẽ tự động cập nhật khi database thay đổi
     */
    private fun setupBlockedContactsObserver() {
        viewModelScope.launch {
            try {
                // Lấy Flow từ database để lắng nghe thay đổi
                getBlockedContactsUseCase.getBlockedContactsFlow().collectLatest { contacts ->
                    Log.d(
                        "setupBlockedContactsObserver",
                        "Database changed: ${contacts?.size ?: 0} contacts"
                    )
                    _uiState.update {
                        it.copy(
                            blockContactsVlo = contacts ?: emptyList(),
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        }
    }

// Phone Log Call Tab

    fun refreshCallLog(loadAll: Boolean = true) {
        val queryCount = if (loadAll) Int.MAX_VALUE else RecentsHelper.QUERY_LIMIT
        val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

        if (context.config.groupSubsequentCalls) {
            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) { calls ->
                safeCallLogProcessing(calls)
            }
        } else {
            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) { calls ->
                val groupedCalls = groupCallsByDay(calls)
                safeCallLogProcessing(groupedCalls)
            }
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
     * Helper function để xử lý callback-based functions an toàn
     */
    private fun safeCallLogProcessing(calls: List<RecentCall>) {
        viewModelScope.launch {
            try {
                prepareCallLogAndSaveToDatabase(calls)
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error in safeCallLogProcessing", e)
            }
        }
    }

    private fun prepareCallLogAndSaveToDatabase(calls: List<RecentCall>) {
        if (calls.isEmpty()) {
            Log.d("CallLogDB", "No calls to process")
            return
        }

        Log.d("CallLogDB", "Processing ${calls.size} calls")

        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            viewModelScope.launch(Dispatchers.Default) {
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
     * Group calls theo số điện thoại và ngày
     */
    private fun groupCallsByPhoneAndDate(calls: List<RecentCall>): Map<Pair<String, String>, List<RecentCall>> {
        return calls.groupBy { call ->
            val dateKey = call.getDayCode() // Sử dụng getDayCode() để lấy ngày
            Pair(call.phoneNumber, dateKey)
        }
    }

    fun refresh() = refreshCallLog()

    /**
     * Kiểm tra xem đây có phải lần đầu đồng bộ không
     */
    private suspend fun checkIfFirstTimeSync(): Boolean {
        return try {
            val prefs = context.getSharedPreferences("call_log_prefs", Context.MODE_PRIVATE)
            val hasSyncedBefore = prefs.getBoolean("has_synced_before", false)
            !hasSyncedBefore // Nếu chưa sync bao giờ thì đây là lần đầu
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error checking first time sync", e)
            true // Nếu có lỗi, coi như lần đầu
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
     * Đánh dấu đã đồng bộ lần đầu xong
     */
    private suspend fun markFirstTimeSyncComplete() {
        try {
            val prefs = context.getSharedPreferences("call_log_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("has_synced_before", true).apply()
            Log.d("CallLogDB", "First time sync completed and marked")
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error marking first time sync complete", e)
        }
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

    /**
     * Quan sát call logs từ database
     */
    private fun observeCallLogsFromDatabase() {
        viewModelScope.launch {
            callLogLocalRepository.getAllCallLogs().collect { callLogEntities ->
                val recentCalls = callLogEntities.map { entity ->
                    RecentCall(
                        id = entity.id.toInt(),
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
                        groupedCalls = entity.groupedCalls?.let { groupedCalls ->
                            groupedCalls.map { groupedEntity ->
                                RecentCall(
                                    id = groupedEntity.id.toInt(),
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
                                    isUnknownNumber = groupedEntity.isUnknownNumber
                                )
                            }.toMutableList()
                        }
                    )
                }

                // Sắp xếp recentCalls theo thời gian giảm dần (mới nhất trước)
                val sortedRecentCalls = recentCalls.sortedByDescending { it.startTS }
                val groupedCallLogs = groupCallsByDate(sortedRecentCalls)

                _uiState.update {
                    it.copy(
                        recentCalls = sortedRecentCalls,
                        allLogs = groupedCallLogs
                    )
                }

                // Sau khi call logs đã load, trigger merge với profile data
                viewModelScope.launch {
                    try {
                        val profiles = profileLocalRepository.getAllProfiles().first()
                        if (profiles.isNotEmpty() && groupedCallLogs.isNotEmpty()) {
                            Log.d(
                                "ProfileDB",
                                "Call logs loaded, triggering merge with ${profiles.size} profiles"
                            )
                            mergeProfileDataWithCallLogs(profiles)
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileDB", "Error getting profiles for initial merge", e)
                    }
                }
            }
        }
    }

    /**
     * Helper function để xử lý cuộc gọi mới từ device an toàn
     */
    private fun safeProcessNewCallsFromDevice(
        deviceCalls: List<RecentCall>,
        existingCallKeys: Set<String>
    ) {
        viewModelScope.launch {
            try {
                processNewCallsFromDevice(deviceCalls, existingCallKeys)
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error in safeProcessNewCallsFromDevice", e)
            }
        }
    }

    /**
     * Xử lý cuộc gọi mới từ EventBus
     */
    fun handleNewCallFromEventBus() {
        viewModelScope.launch {
            try {
                Log.d("CallLogDB", "Handling new call from EventBus")

                // Lấy cuộc gọi mới nhất từ device (chỉ lấy 5 cuộc gọi gần nhất)
                val queryCount = 5
                val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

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
     * Refresh chỉ cuộc gọi mới (hiệu quả hơn)
     */
    fun refreshNewCallLogs() {
        viewModelScope.launch {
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
                val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

                if (context.config.groupSubsequentCalls) {
                    recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) { calls ->
                        safeProcessNewCallsFromDevice(calls, existingCallKeys)
                    }
                } else {
                    recentsHelper.getRecentCalls(existingRecentCalls, queryCount) { calls ->
                        val groupedCalls = groupCallsByDay(calls)
                        safeProcessNewCallsFromDevice(groupedCalls, existingCallKeys)
                    }
                }
            } catch (e: Exception) {
                Log.e("CallLogDB", "Error in refreshNewCallLogs", e)
            }
        }
    }

    /**
     * Xử lý cuộc gọi mới từ device
     */
    private suspend fun processNewCallsFromDevice(
        deviceCalls: List<RecentCall>,
        existingCallKeys: Set<String>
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
                prepareCallLogAndSaveToDatabase(newCalls)
            } else {
                Log.d("CallLogDB", "No new calls found")
            }

        } catch (e: Exception) {
            Log.e("CallLogDB", "Error processing new calls from device", e)
        }
    }


    fun unblockPhone() {
        removeBlockedContactFromContact(_uiState.value.selectBlockedNumber)
        _uiState.update { it.copy(unblockSuccess = !_uiState.value.unblockSuccess) }

    }

    fun blockSelected() {
        _uiState.value.recentCallsToBlock.forEach { recentCall ->
//            context.addBlockedNumber(recentCall.phoneNumber)
            createBlockedContactFromPhone(
                phone = recentCall.phoneNumber,
                name = recentCall.name.ifEmpty { recentCall.phoneNumber }
            )
        }
        _uiState.update { it.copy(blockSuccess = !_uiState.value.blockSuccess) }
        clearSelection()
    }

    fun selectBlock(blockedNumber: BlockedContactToDB) {
        _uiState.update { it.copy(selectBlockedNumber = blockedNumber) }
    }

    fun toggleSelect(call: RecentCall) {
        // 1) Cập nhật set các RecentCall được chọn
        val current = _selectedItems.value
        // Nếu đã chọn rồi thì bỏ, ngược lại thêm mới
        val next = if (current.any { it.id == call.id }) {
            current.filterNot { it.id == call.id }.toSet()
        } else {
            current + call
        }
        _selectedItems.value = next

        // 2) Bật/tắt chế độ selection mode
        _selectionMode.value = next.isNotEmpty()

        // 3) Đồng bộ lên UI state nếu bạn vẫn cần recentCallsToBlock
        _uiState.update { state ->
            state.copy(recentCallsToBlock = next.toList())
        }
    }

    fun selectAllOrClear() {
        // 1) Lấy toàn bộ RecentCall từ allLogs
        val allCalls = _uiState.value.allLogs
            .filterIsInstance<RecentCall>()
            .toSet()

        // 2) Nếu đã chọn hết rồi, clear; ngược lại chọn tất cả
        if (_selectedItems.value.size == allCalls.size) {
            _selectedItems.value = emptySet()
        } else {
            _selectedItems.value = allCalls
            _selectionMode.value = allCalls.isNotEmpty()
        }

        // 3) Đồng bộ lên recentCallsToBlock nếu cần
        _uiState.update {
            it.copy(
                recentCallsToBlock = _selectedItems.value
                    .distinctBy { it.phoneNumber }       // loại trùng RecentCall cùng id
                    .toList()
            )
        }

        Log.d("KHOATEST", _uiState.value.recentCallsToBlock.toString())
    }

    fun clearSelection() {
        _selectedItems.value = emptySet()
        _selectionMode.value = false
    }

//    /**
//     * Đồng bộ toàn bộ lịch sử cuộc gọi (lần đầu)
//     */
//    fun syncAllCallHistory() {
//        val queryCount = Int.MAX_VALUE // Lấy tất cả cuộc gọi
//        val existingRecentCalls = emptyList<RecentCall>() // Không cần existing calls cho lần đầu
//
//        if (context.config.groupSubsequentCalls) {
//            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) { calls ->
//                safeCallLogProcessing(calls)
//            }
//        } else {
//            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) { calls ->
//                safeCallLogProcessing(calls)
//            }
//        }
//    }


    fun onSegmentChange(seg: Seg) {
        _uiState.update { it.copy(selectedSegment = seg) }
    }

    fun fetchBlockedContactsVlo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                // Kiểm tra xem có dữ liệu trong local DB không
                val localContacts =
                    getBlockedContactsUseCase.getBlockedContacts().getOrNull() ?: emptyList()

                if (localContacts.isEmpty()) {
                    // Lần đầu: Gọi API và lưu vào DB
                    Log.d("fetchBlockedContactsVlo", "First time - calling API and saving to DB")
                    loadBlockedContactsFromAPIAndSaveToDB()
                } else {
                    // Những lần sau: Dữ liệu sẽ được cập nhật tự động qua Flow observer
                    Log.d(
                        "fetchBlockedContactsVlo",
                        "Subsequent time - data will be updated via Flow observer"
                    )
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Lần đầu: Gọi API và lưu vào DB
     */
    private suspend fun loadBlockedContactsFromAPIAndSaveToDB() {
        try {
            getBlockedContactsUseCase.execute().onSuccess { response: GetBlockedContactsResponse ->
                Log.d(
                    "fetchBlockedContactsVlo",
                    "API call successful: ${response.data.content.size} contacts"
                )
                // Dữ liệu sẽ được cập nhật tự động qua Flow observer sau khi lưu vào DB
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { ex ->
                Log.e("fetchBlockedContactsVlo", "Failed to fetch blocked contacts from API", ex)
                _uiState.update { it.copy(isLoading = false) }
            }
        } catch (e: Exception) {
            Log.e(
                "fetchBlockedContactsVlo",
                "Exception in loadBlockedContactsFromAPIAndSaveToDB",
                e
            )
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Refresh data từ API (dùng khi cần đồng bộ lại)
     */
    fun refreshBlockedContactsFromAPI() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            loadBlockedContactsFromAPIAndSaveToDB()
        }
    }

    /**
     * Khởi tạo favorite contacts theo logic:
     * - Lần đầu: Lưu FavoriteContact vào DB local, check server có data không, nếu không có thì đồng bộ lên server
     * - Những lần sau: Lấy FavoriteContact từ local DB để đọc
     */
    fun initializeFavoriteContacts() {
        viewModelScope.launch {
            val isFirstTime = favoriteContactLocalRepository.isFirstTimeSetup()

            if (isFirstTime) {
                // Lần đầu tiên: Lấy từ device, lưu vào DB local, check server và đồng bộ nếu cần
                Log.d("FavoriteContacts", "First time setup - loading from device contacts")
                loadFavoriteContactsFromDeviceAndSyncToServer()
            } else {
                // Những lần sau: Chỉ lấy từ local DB để đọc
                Log.d("FavoriteContacts", "Subsequent setup - loading from local DB")
                loadFavoriteContactsFromLocalDB()
            }
        }
    }

    /**
     * Lần đầu tiên: Lấy favorite contacts từ device, lưu vào DB local, check server và đồng bộ nếu cần
     */
    private suspend fun loadFavoriteContactsFromDeviceAndSyncToServer() {
        try {
            // Lấy favorite contacts từ device
            val deviceFavorites = getFavoriteContactsFromDevice()
            val contactLocals = deviceFavorites.map { contact ->
                ContactLocal(
                    id = contact.id.toString(),
                    name = contact.name,
                    phoneNumbers = contact.phoneNumbers.firstOrNull()?.value?.toStandardPhoneNumberWithPlus()
                        ?: "",
                    photoUri = contact.photoUri,
                    starred = contact.starred,
                    lookupKey = "db local",
                    contactId = contact.contactId.toLong()
                )
            }

            // Lưu vào local database
            favoriteContactLocalRepository.insertAllFavoriteContacts(contactLocals)

            // Đánh dấu đã setup xong
            favoriteContactLocalRepository.markFirstTimeSetupComplete()

            // Check server có data không, nếu không có thì đồng bộ lên server
            checkServerAndSyncIfNeeded(deviceFavorites)

            // Cập nhật UI
            updateFavoriteContactsUI(contactLocals)

            Log.d("FavoriteContacts", "First time setup completed successfully")
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error in first time setup", e)
            // Fallback: load từ local DB nếu có lỗi
            loadFavoriteContactsFromLocalDB()
        }
    }

    /**
     * Check server có data không, nếu không có thì đồng bộ lên server
     */
    private suspend fun checkServerAndSyncIfNeeded(deviceFavorites: List<Contact>) {
        try {
            // Check server có data không
            getFavoriteContactsUseCase.execute().onSuccess { response ->
                if (response.data.content.isEmpty()) {
                    // Server không có data, đồng bộ lên server
                    Log.d("FavoriteContacts", "Server is empty, syncing device favorites to server")
                    syncFavoriteContactsToServer(deviceFavorites)
                } else {
                    Log.d(
                        "FavoriteContacts",
                        "Server already has ${response.data.content.size} contacts, skipping sync"
                    )
                }
            }.onFailure { ex ->
                Log.e("FavoriteContacts", "Failed to check server, syncing to server anyway", ex)
                // Nếu không check được server, đồng bộ lên server để đảm bảo
                syncFavoriteContactsToServer(deviceFavorites)
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error checking server", e)
            // Nếu có lỗi, đồng bộ lên server để đảm bảo
            syncFavoriteContactsToServer(deviceFavorites)
        }
    }


    /**
     * Fallback: Load từ local database
     */
    private suspend fun loadFavoriteContactsFromLocalDB() {
        try {
            favoriteContactLocalRepository.getStarredFavoriteContacts().collect { localFavorites ->
                updateFavoriteContactsUI(localFavorites)
                Log.d("FavoriteContacts", "Loaded ${localFavorites.size} favorites from local DB")
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error loading from local DB", e)
            // Final fallback: load từ device
            val deviceFavorites = getFavoriteContactsFromDevice()
            val contactLocals = deviceFavorites.map { contact ->
                ContactLocal(
                    id = contact.id.toString(),
                    name = contact.name,
                    phoneNumbers = contact.phoneNumbers.firstOrNull()?.value ?: "",
                    photoUri = contact.photoUri,
                    starred = contact.starred,
                    lookupKey = "db local",
                    contactId = contact.contactId.toLong()
                )
            }
            updateFavoriteContactsUI(contactLocals)
        }
    }

    /**
     * Lấy favorite contacts từ device
     */
    private suspend fun getFavoriteContactsFromDevice(): List<Contact> {
        return withContext(Dispatchers.IO) {
            val contacts = mutableListOf<Contact>()

            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { allContacts ->
                var deviceContacts = allContacts

                if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                    val privateCursor = context.getMyContactsCursor(
                        favoritesOnly = true,
                        withPhoneNumbersOnly = true
                    )
                    val privateContacts =
                        MyContactsContentProvider.getContacts(context, privateCursor).map {
                            it.copy(starred = 1)
                        }
                    if (privateContacts.isNotEmpty()) {
                        deviceContacts.addAll(privateContacts)
                        deviceContacts.sort()
                    }
                }

                val favorites = deviceContacts.filter { it.starred == 1 }
//                val contactLocals = favorites.map { contact ->
//                    ContactLocal(
//                        id = contact.id.toString(),
//                        name = contact.name,
//                        phoneNumbers = contact.phoneNumbers.firstOrNull()?.value ?: "",
//                        photoUri = contact.photoUri,
//                        starred = contact.starred,
//                        lookupKey = "db local",
//                        contactId = contact.contactId.toLong()
//                    )
//                }
                contacts.addAll(favorites)
            }

            contacts
        }
    }

    /**
     * Đồng bộ favorite contacts lên server
     */
    private suspend fun syncFavoriteContactsToServer(contacts: List<Contact>) {
        try {
            val requests = contacts.map { contact ->
                CreateContactRequest(
                    contactId = (contact.id).toString(),
                    primaryPhone = contact.phoneNumbers.toString(),
                    namePrefix = contact.surname,
                    firstName = contact.firstName,
                    phoneticFirstName = null,
                    middleName = contact.middleName,
                    phoneticMiddleName = null,
                    lastName = null,
                    phoneticLastName = null,
                    nameSuffix = null,
                    nickname = contact.nickname,
                    fileAs = contact.name,
                    company = contact.organization.company,
                    department = contact.organization.jobPosition,
                    title = null,
                    birthday = contact.birthdays.firstOrNull()?.toString(),
                    nonGregorianBirthday = null,
                    website = contact.websites.firstOrNull(),
                    notes = "Synced from device contacts",
                    photoData = if (contact.photoUri.isNotEmpty() && contact.photo != null) {
                        PhotoData(
                            filename = contact.photoUri + ".bmp",
                            data = bitmapToBase64(contact.photoUri).toString()
                        )
                    } else null,
                    labels = null,
                    phoneNumbers = if (contact.phoneNumbers.isNotEmpty()) {
                        contact.phoneNumbers.map { phoneNumber ->
                            com.f19.model.request.PhoneNumber(
                                label = phoneNumber.label,
                                number = phoneNumber.value
                            )
                        }
                    } else null,
                    emails = if (contact.emails.isNotEmpty()) {
                        contact.emails.map { email ->
                            com.f19.model.request.Email(
                                label = email.label,
                                value = email.value
                            )
                        }
                    } else null,
                    addresses = if (contact.addresses.isNotEmpty()) {
                        contact.addresses.map { address ->
                            com.f19.model.request.Address(
                                detail = address.value,
                                street = address.street,
                                city = address.city,
                                region = address.region,
                                postalCode = address.postcode,
                                country = address.country
                            )
                        }
                    } else null,
                    relatedPersons = null,
                    relatedPersonsNumber = null,
                    customFields = null,
                    socialProfiles = null,
                    instantMessages = null,
                    dates = null,
                    blocked = false,
                    favorite = true,
                    organization = false
                )
            }

            createMultipleFavoriteContactsUseCase.execute(requests).onSuccess { response ->
                Log.d("FavoriteContacts", "Successfully synced ${requests.size} contacts to server")
            }.onFailure { ex ->
                Log.e("FavoriteContacts", "Failed to sync contacts to server", ex)
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error syncing to server", e)
        }
    }

    fun getBitmap(photoUri: String): Bitmap? {
        var bitmap: Bitmap? = null
        if (photoUri.isNotEmpty() == true) {
            val photoUri = photoUri.toUri()
            try {
                val contentResolver = context.contentResolver
                bitmap = if (isQPlus()) {
                    val tmbSize = 40
                    contentResolver.loadThumbnail(photoUri, Size(tmbSize, tmbSize), null)
                } else {
                    MediaStore.Images.Media.getBitmap(contentResolver, photoUri)
                }
            } catch (ignored: Exception) {
                return null
            }
        }
        return bitmap
    }

    fun bitmapToBase64(photoUri: String): String? {
        var bitmap = getBitmap(photoUri)
        if (bitmap == null) return null
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream) // Hoặc JPEG
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    /**
     * Cập nhật thứ tự favorite contacts trong database sau khi kéo thả
     */
    fun updateFavoriteContactsOrder() {
        viewModelScope.launch {
            try {
                // Lấy danh sách contact IDs theo thứ tự hiện tại của dragFavoriteList
                val contactIds = dragFavoriteList.map { itemData ->
                    // Trích xuất ID từ key (format: "id{contactId}")
                    itemData.key.removePrefix("id")
                }

                // Cập nhật thứ tự trong database
                favoriteContactLocalRepository.reorderFavoriteContacts(contactIds)

                Log.d("FavoriteContacts", "Updated order for ${contactIds.size} favorite contacts")
            } catch (e: Exception) {
                Log.e("FavoriteContacts", "Error updating favorite contacts order", e)
            }
        }
    }

    /**
     * Cập nhật UI với favorite contacts
     */
    private fun updateFavoriteContactsUI(contacts: List<ContactLocal>) {
        _uiState.update { it.copy(favoriteCalls = contacts) }
        dragFavoriteList = listContactToItemData()
        _favoriteContacts.clear()
        _favoriteContacts.addAll(contacts)
    }

    fun listContactToItemData(): List<ItemData> {
        return _uiState.value.favoriteCalls.mapIndexed { index, contact ->
            ItemData(
                title = contact.name,
                key = "id${contact.id}",
                photoUri = contact.photoUri ?: "",
                isLocked = false,
                phoneNum = contact.phoneNumbers
            )
        }
    }

    /**
     * Tạo blocked contact mới
     */
    fun createBlockedVloContact(
        name: String? = null,
        phone: String? = null,
        address: String? = null,
        company: String? = null,
        birthday: String? = null,
        email: String? = null,
        note: String? = null,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val request = CreateBlockContactRequest(
                    primaryPhone = phone?.toStandardPhoneNumber(),
                    fileAs = name,
                )

                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->

                    // UI sẽ tự động cập nhật qua Flow observer
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            blockSuccess = !it.blockSuccess  // Trigger UI update
                        )
                    }
                }.onFailure { ex ->
                    Log.e("createBlockedContact", "Failed to create blocked contact", ex)
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("createBlockedContact", "Exception creating blocked contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Tạo blocked contact từ số điện thoại
     */
    fun createBlockedContactFromPhone(phone: String, name: String = "") {
        createBlockedVloContact(
            name = name.ifEmpty { phone },
            phone = phone
        )
    }

    /**
     * Bỏ chặn contact
     */
    fun removeBlockedContact(phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                getBlockedContactsUseCase.removeBlockedContact(phone).onSuccess { response ->
                    Log.d("removeBlockedContact", "Successfully removed blocked contact: $phone")

                    // UI sẽ tự động cập nhật qua Flow observer
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            unblockSuccess = !it.unblockSuccess  // Trigger UI update
                        )
                    }
                }.onFailure { ex ->
                    Log.e("removeBlockedContact", "Failed to remove blocked contact: $phone", ex)
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("removeBlockedContact", "Exception removing blocked contact: $phone", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Bỏ chặn contact từ BlockedContact
     */
    fun removeBlockedContactFromContact(contact: BlockedContactToDB?) {
        removeBlockedContact(contact?.primaryPhone.toString())
    }

    fun callHandle(number: String) {
        CallUtils.handleCall(
            context = context,
            number = number,
            onShowSimSelection = { simAccounts, phoneNumber ->
                _uiState.update {
                    it.copy(
                        simAccounts = simAccounts,
                        showSelectSim = true,
                        phoneNumber = phoneNumber
                    )
                }
            },
            defaultSimIndex = context.baseConfig.useMainSIM
        )
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showSelectSim = false) }
    }

    fun onSimChosen(simIndex: Int, setDefault: Boolean, pendingNumber: String) {
        CallUtils.onSimChosen(
            context = context,
            simIndex = simIndex,
            setDefault = setDefault,
            pendingNumber = pendingNumber,
            onSaveDefault = { simIndexString ->
                context.baseConfig.useMainSIM = simIndexString
            },
            onDismiss = { onDialogDismiss() }
        )
    }

    suspend fun getOrCreateThreadId(phoneNumber: String): Long {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d(
                    "ViewProfileScreenViewModel",
                    "Getting or creating threadId for phone: $phoneNumber"
                )
                val threadId = Telephony.Threads.getOrCreateThreadId(context, phoneNumber)
                android.util.Log.d(
                    "ViewProfileScreenViewModel",
                    "Successfully got threadId: $threadId"
                )
                threadId
            } catch (e: Exception) {
                android.util.Log.e(
                    "ViewProfileScreenViewModel",
                    "Failed to get threadId for $phoneNumber",
                    e
                )
                0L
            }
        }
    }

    fun navigateToConversationWithCallback(
        phoneNumber: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            android.util.Log.d(
                "ViewProfileScreenViewModel",
                "Handling navigation with callback for phone: $phoneNumber"
            )

            // Kiểm tra quyền truy cập SMS
            if (!context.hasPermission(PERMISSION_READ_SMS)) {
                android.util.Log.e("ViewProfileScreenViewModel", "No SMS permission")
                onError("Cần quyền truy cập SMS để gửi tin nhắn")
                return@launch
            }

            val threadId = getOrCreateThreadId(phoneNumber)
            if (threadId != 0L) {
                android.util.Log.d(
                    "ViewProfileScreenViewModel",
                    "Successfully got threadId: $threadId"
                )
                // Lưu phoneNumber để MessageViewModel có thể sử dụng cho cuộc trò chuyện mới
                NewConversationHelper.setPhoneNumberForThread(threadId, phoneNumber)

                // Gọi callback thành công
                onSuccess(threadId)
            } else {
                android.util.Log.e(
                    "ViewProfileScreenViewModel",
                    "Failed to get threadId for $phoneNumber"
                )
                onError("Không thể tạo cuộc trò chuyện cho số điện thoại này")
            }
        }
    }

    /**
     * Khởi tạo đồng bộ danh bạ
     */
    private fun initializeContactsSync() {
        viewModelScope.launch {
            try {
                val isFirstTime = checkIfFirstTimeContactsSync()

                if (isFirstTime) {
                    // Lần đầu: Đồng bộ toàn bộ danh bạ
                    Log.d("ContactsSync", "First time sync - syncing all contacts")
                    syncAllContactsToServer()
                } else {
                    // Những lần sau: Kiểm tra xem có cần đồng bộ không (sau 7 ngày)
                    val shouldSync = checkIfShouldSyncContacts()
                    if (shouldSync) {
                        Log.d("ContactsSync", "7 days passed - checking for contacts to sync")
                        syncContactsBasedOnStatus()
                    } else {
                        Log.d("ContactsSync", "No need to sync contacts yet")
                    }
                }

                // Cập nhật thời gian truy cập cuối
                updateLastAppAccessTime()

            } catch (e: Exception) {
                Log.e("ContactsSync", "Error in initializeContactsSync", e)
            }
        }
    }

    /**
     * Kiểm tra xem đây có phải lần đầu đồng bộ danh bạ không
     */
    private suspend fun checkIfFirstTimeContactsSync(): Boolean {
        return try {
            val prefs = context.getSharedPreferences("contacts_sync_prefs", Context.MODE_PRIVATE)
            val hasSyncedBefore = prefs.getBoolean("has_synced_contacts_before", false)
            !hasSyncedBefore
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error checking first time contacts sync", e)
            true
        }
    }

    /**
     * Kiểm tra xem có cần đồng bộ danh bạ không (sau 7 ngày)
     */
    private suspend fun checkIfShouldSyncContacts(): Boolean {
        return try {
            val prefs = context.getSharedPreferences("contacts_sync_prefs", Context.MODE_PRIVATE)
            val lastAccessTime = prefs.getLong("last_app_access_time", 0L)
            val currentTime = System.currentTimeMillis()
            val sevenDaysInMillis = 7 * 24 * 60 * 60 * 1000L

            (currentTime - lastAccessTime) >= sevenDaysInMillis
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error checking if should sync contacts", e)
            true
        }
    }

    /**
     * Cập nhật thời gian truy cập cuối
     */
    private suspend fun updateLastAppAccessTime() {
        try {
            val prefs = context.getSharedPreferences("contacts_sync_prefs", Context.MODE_PRIVATE)
            prefs.edit().putLong("last_app_access_time", System.currentTimeMillis()).apply()
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error updating last app access time", e)
        }
    }

    /**
     * Đồng bộ toàn bộ danh bạ lên server (lần đầu)
     */
    private suspend fun syncAllContactsToServer() {
        try {
            Log.d("ContactsSync", "Starting full contacts sync")

            // Lấy toàn bộ danh bạ từ device
            val allContacts = getAllContactsFromDevice()
            Log.d("ContactsSync", "Found ${allContacts.size} contacts on device")

            if (allContacts.isNotEmpty()) {
                // Chuyển đổi thành SyncContactsRequest
                val syncRequest = createSyncContactsRequest(allContacts)

                // Gọi API đồng bộ
                syncContactsUseCase.execute(syncRequest).onSuccess { response ->
                    Log.d(
                        "ContactsSync",
                        "Successfully synced ${allContacts.size} contacts to server"
                    )

                    // Đánh dấu đã đồng bộ lần đầu
                    markFirstTimeContactsSyncComplete()
                }.onFailure { ex ->
                    Log.e("ContactsSync", "Failed to sync contacts to server", ex)
                }
            } else {
                Log.d("ContactsSync", "No contacts found on device")
                markFirstTimeContactsSyncComplete()
            }

        } catch (e: Exception) {
            Log.e("ContactsSync", "Error in syncAllContactsToServer", e)
        }
    }

    /**
     * Đồng bộ danh bạ dựa trên status từ server
     */
    private suspend fun syncContactsBasedOnStatus() {
        try {
            Log.d("ContactsSync", "Checking contacts status from server")

            // Lấy danh sách skipUpdateIds từ server
            getContactsStatusUseCase.execute().onSuccess { response ->
                val skipUpdateIds = response.data.skipUpdateIds
                Log.d("ContactsSync", "Server skipUpdateIds: $skipUpdateIds")

                // Lấy toàn bộ danh bạ từ device
                val allContacts = getAllContactsFromDevice()
                Log.d("ContactsSync", "Found ${allContacts.size} contacts on device")

                // Lọc ra các contact cần đồng bộ (không có trong skipUpdateIds)
                val contactsToSync = allContacts.filter { contact ->
                    val contactId = contact.id.toString()
                    !skipUpdateIds.contains(contactId)
                }

                Log.d(
                    "ContactsSync",
                    "Contacts to sync: ${contactsToSync.size} out of ${allContacts.size}"
                )

                if (contactsToSync.isNotEmpty()) {
                    // Chuyển đổi thành SyncContactsRequest
                    val syncRequest = createSyncContactsRequest(contactsToSync)

                    // Gọi API đồng bộ
                    syncContactsUseCase.execute(syncRequest).onSuccess { response ->
                        Log.d(
                            "ContactsSync",
                            "Successfully synced ${contactsToSync.size} contacts to server"
                        )
                    }.onFailure { ex ->
                        Log.e("ContactsSync", "Failed to sync contacts to server", ex)
                    }
                } else {
                    Log.d("ContactsSync", "No contacts need to be synced")
                }

            }.onFailure { ex ->
                Log.e("ContactsSync", "Failed to get contacts status from server", ex)
            }

        } catch (e: Exception) {
            Log.e("ContactsSync", "Error in syncContactsBasedOnStatus", e)
        }
    }

    /**
     * Lấy toàn bộ danh bạ từ device
     */
    private suspend fun getAllContactsFromDevice(): List<Contact> {
        return withContext(Dispatchers.IO) {
            val contacts = mutableListOf<Contact>()

            ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { allContacts ->
                contacts.addAll(allContacts)
            }

            contacts
        }
    }

    /**
     * Tạo SyncContactsRequest từ danh sách contacts
     */
    private fun createSyncContactsRequest(contacts: List<Contact>): SyncContactsRequest {
        val contactSyncDataList = contacts.map { contact ->
            com.f19.model.request.ContactSyncData(
                contactId = contact.id.toString(),
                primaryPhone = contact.phoneNumbers.firstOrNull()?.value,
                namePrefix = contact.prefix,
                firstName = contact.firstName,
                phoneticFirstName = null,
                middleName = contact.middleName,
                phoneticMiddleName = null,
                lastName = contact.surname,
                phoneticLastName = null,
                nameSuffix = contact.suffix,
                nickname = contact.nickname,
                fileAs = contact.name,
                givenName = null,
                company = contact.organization.company,
                department = contact.organization.jobPosition,
                title = null,
                birthday = contact.birthdays.firstOrNull(),
                nonGregorianBirthday = null,
                website = contact.websites.firstOrNull(),
                notes = contact.notes,
                photoData = if (contact.photoUri.isNotEmpty()) {
                    com.f19.model.request.PhotoData(
                        filename = contact.photoUri + ".bmp",
                        data = bitmapToBase64(contact.photoUri) ?: ""
                    )
                } else null,
                labels = null,
                phoneNumbers = if (contact.phoneNumbers.isNotEmpty()) {
                    contact.phoneNumbers.map { phoneNumber ->
                        com.f19.model.request.PhoneNumber(
                            label = phoneNumber.label,
                            number = phoneNumber.value
                        )
                    }
                } else null,
                emails = if (contact.emails.isNotEmpty()) {
                    contact.emails.map { email ->
                        com.f19.model.request.Email(
                            label = email.label,
                            value = email.value
                        )
                    }
                } else null,
                addresses = if (contact.addresses.isNotEmpty()) {
                    contact.addresses.map { address ->
                        com.f19.model.request.Address(
                            detail = address.value,
                            street = address.street,
                            city = address.city,
                            region = address.region,
                            postalCode = address.postcode,
                            country = address.country
                        )
                    }
                } else null,
                relatedPersons = null,
                relatedPersonsNumber = null,
                customFields = null,
                socialProfiles = null,
                instantMessages = null,
                dates = null,
                blocked = false,
                favorite = contact.starred == 1,
                organization = false
            )
        }

        return SyncContactsRequest(contacts = contactSyncDataList)
    }

    /**
     * Đánh dấu đã đồng bộ danh bạ lần đầu xong
     */
    private suspend fun markFirstTimeContactsSyncComplete() {
        try {
            val prefs = context.getSharedPreferences("contacts_sync_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("has_synced_contacts_before", true).apply()
            Log.d("ContactsSync", "First time contacts sync completed and marked")
        } catch (e: Exception) {
            Log.e("ContactsSync", "Error marking first time contacts sync complete", e)
        }
    }

    // ==================== PROFILE LOADING MANAGEMENT ====================

    /**
     * Setup observer cho profile API results từ ProfileHelper
     */
    private fun setupProfileApiObserver() {
        viewModelScope.launch {
            profileHelper.apiResultFlow.collect { result ->
                when (result) {
                    is PhoneScreenProfileHelper.ApiResult.Loading -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.LOADING)
                        Log.d("ProfileAPI", "Loading profile for: ${result.phoneNumber}")
                    }

                    is PhoneScreenProfileHelper.ApiResult.Success -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.SUCCESS)
                        Log.d(
                            "ProfileAPI",
                            "Success profile for: ${result.phoneNumber}, data: ${result.data}"
                        )

                        // Profile data đã được lưu vào database trong ProfileHelper
                        // observeProfileDatabase() sẽ tự động trigger merge
                    }

                    is PhoneScreenProfileHelper.ApiResult.Error -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.ERROR)
                        Log.e(
                            "ProfileAPI",
                            "Error profile for: ${result.phoneNumber}, error: ${result.error}"
                        )
                    }

                    is PhoneScreenProfileHelper.ApiResult.Timeout -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.TIMEOUT)
                        Log.w("ProfileAPI", "Timeout profile for: ${result.phoneNumber}")
                    }
                }
            }
        }
    }

    /**
     * Cập nhật loading state cho một phone number
     */
    private fun updateProfileLoadingState(phoneNumber: String, state: ProfileLoadingState) {
        _uiState.update { currentState ->
            val updatedStates = currentState.profileLoadingStates.toMutableMap()
            updatedStates[phoneNumber] = state
            currentState.copy(profileLoadingStates = updatedStates)
        }
    }

    /**
     * Trigger profile loading cho một phone number khi item xuất hiện trên screen
     */
    fun onCallLogItemVisible(phoneNumber: String) {
        val currentState = _uiState.value.profileLoadingStates[phoneNumber]

        // Chỉ trigger nếu chưa có state hoặc state là IDLE
        if (currentState == null || currentState == ProfileLoadingState.IDLE) {
            Log.d("ProfileAPI", "Triggering profile load for visible item: $phoneNumber")
            profileHelper.addPhoneNumberToQueue(phoneNumber)
        } else {
            Log.d(
                "ProfileAPI",
                "Profile already processed/processing for: $phoneNumber, state: $currentState"
            )
        }
    }

    /**
     * Get profile loading state cho một phone number
     */
    fun getProfileLoadingState(phoneNumber: String): ProfileLoadingState {
        return _uiState.value.profileLoadingStates[phoneNumber] ?: ProfileLoadingState.IDLE
    }

    /**
     * Clear tất cả profile loading states
     */
    fun clearProfileLoadingStates() {
        _uiState.update { it.copy(profileLoadingStates = emptyMap()) }
        profileHelper.clearQueue()
    }

    /**
     * Retry profile loading cho một phone number
     */
    fun retryProfileLoading(phoneNumber: String) {
        updateProfileLoadingState(phoneNumber, ProfileLoadingState.IDLE)
        profileHelper.addPhoneNumberToQueue(phoneNumber)
    }

    /**
     * Observer cho ProfileDatabase để đồng bộ profile data vào allLogs
     */
    private fun observeProfileDatabase() {
        viewModelScope.launch {
            profileLocalRepository.getAllProfiles().collect { profiles ->
                Log.d("ProfileDB", "Profile database changed: ${profiles.size} profiles")

                // Chỉ merge nếu đã có call logs để tránh merge với empty list
                val currentAllLogs = _uiState.value.allLogs
                if (currentAllLogs.isNotEmpty()) {
                    // Merge profile data với current allLogs
                    mergeProfileDataWithCallLogs(profiles)
                } else {
                    Log.d(
                        "ProfileDB",
                        "Call logs not ready yet, skipping merge. Will merge when call logs are loaded."
                    )
                }
            }
        }
    }

    /**
     * Merge profile data với call logs trong allLogs (optimized version)
     */
    private fun mergeProfileDataWithCallLogs(profiles: List<ProfileEntity>) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val currentAllLogs = _uiState.value.allLogs
                if (currentAllLogs.isEmpty()) {
                    Log.d("ProfileDB", "No call logs to merge with")
                    return@launch
                }

                val profileMap = profiles.associateBy { it.phoneNumber }
                Log.d(
                    "ProfileDB",
                    "Merging ${profiles.size} profiles with ${currentAllLogs.size} call log items"
                )

                val startTime = System.currentTimeMillis()
                var mergedCount = 0

                val updatedAllLogs = currentAllLogs.map { callLogItem ->
                    when (callLogItem) {
                        is RecentCall -> {
                            val profile = profileMap[callLogItem.phoneNumber]
                            if (profile != null) {
                                mergedCount++

                                // Helper function để merge profile data
                                fun mergeCallWithProfile(
                                    call: RecentCall,
                                    profileData: ProfileEntity
                                ): RecentCall {
                                    return call.copy(
                                        name = if (call.name.isBlank() || call.name == call.phoneNumber) {
                                            profileData.name ?: call.name
                                        } else {
                                            call.name
                                        },
                                        photoUri = if (call.photoUri.isNullOrBlank()) {
                                            profileData.avatarUrl ?: call.photoUri
                                        } else {
                                            call.photoUri
                                        },
                                        profileUri = if (profileData.avatarUrl != null) {
                                            profileData.avatarUrl
                                        } else null,
                                        classification = profileData.classification,
                                        userId = profileData.userId
                                    )
                                }

                                // Merge main call
                                val updatedCall = mergeCallWithProfile(callLogItem, profile)

                                // Merge grouped calls nếu có (chỉ merge những call cùng phone number)
                                val updatedGroupedCalls =
                                    updatedCall.groupedCalls?.map { groupedCall ->
                                        if (groupedCall.phoneNumber == callLogItem.phoneNumber) {
                                            mergeCallWithProfile(groupedCall, profile)
                                        } else {
                                            groupedCall
                                        }
                                    }?.toMutableList()

                                updatedCall.copy(groupedCalls = updatedGroupedCalls)
                            } else {
                                callLogItem
                            }
                        }

                        else -> callLogItem // CallLogItem.Date không cần update
                    }
                }

                val endTime = System.currentTimeMillis()
                Log.d("ProfileDB", "Merged $mergedCount call logs in ${endTime - startTime}ms")

                // Cập nhật state trên Main thread
                withContext(Dispatchers.Main) {
                    _uiState.update { currentState ->
                        val updatedRecentCalls = updatedAllLogs.filterIsInstance<RecentCall>()
                        currentState.copy(
                            allLogs = updatedAllLogs,
                            recentCalls = updatedRecentCalls
                        )
                    }
                }

                Log.d("ProfileDB", "Successfully merged profile data with call logs")

            } catch (e: Exception) {
                Log.e("ProfileDB", "Error merging profile data with call logs", e)
            }
        }
    }

    /**
     * Get profile data cho một phone number từ database
     */
    suspend fun getProfileFromDatabase(phoneNumber: String): ProfileEntity? {
        return try {
            profileLocalRepository.getProfileByPhoneNumber(phoneNumber)
        } catch (e: Exception) {
            Log.e("ProfileDB", "Error getting profile from database for $phoneNumber", e)
            null
        }
    }
}
