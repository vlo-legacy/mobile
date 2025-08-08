package com.f19.phone.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.RecentsHelper
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.common.utils.HashUtils
import com.f19.domain.usecase.contact.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.CreateMultipleFavoriteContactsUseCase
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.GetFavoriteContactsUseCase
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.ContactLocal
import com.f19.model.request.CreateContactRequest
import com.f19.model.request.PhotoData
import com.f19.model.response.BlockedContact
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
//import com.f19.phone.data.CallLogRepository
//import com.f19.phone.ui.view.CallLogEntry
//import com.f19.phone.ui.view.CallType
//import com.f19.phone.ui.view.Seg
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.favorite_contacts.ItemData
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
//import org.burnoutcrew.reorderable.ItemPosition
import javax.inject.Inject
import kotlin.collections.firstOrNull
import kotlin.collections.map

@HiltViewModel
class PhoneScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val createMultipleFavoriteContactsUseCase: CreateMultipleFavoriteContactsUseCase,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
    private val callLogLocalRepository: CallLogLocalRepository,
) : ViewModel() {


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
        refreshCallLog()
        initializeFavoriteContacts()
        fetchBlockedContactsVlo()
        observeCallLogsFromDatabase()
    }


    fun unblockPhone() {
        removeBlockedContactFromContact(_uiState.value.selectBlockedNumber)
        _uiState.update { it.copy(unblockSuccess = !_uiState.value.unblockSuccess) }

    }

    fun blockSelected() {
        _uiState.value.recentCallsToBlock.map { it.phoneNumber }.forEach { number ->
//            context.addBlockedNumber(number)
            createBlockedContactFromPhone(number)
        }
        _uiState.update { it.copy(blockSuccess = !_uiState.value.blockSuccess) }
        clearSelection()
    }

    fun selectBlock(blockedNumber: BlockedContact) {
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

    fun refreshCallLog(loadAll: Boolean = true) {
        val queryCount = if (loadAll) Int.MAX_VALUE else RecentsHelper.QUERY_LIMIT
        val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

        if (context.config.groupSubsequentCalls) {
            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLogAndSaveToDatabase(it)
            }
        } else {
            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLogAndSaveToDatabase(it)
            }
        }
    }

    /**
     * Refresh chỉ cuộc gọi mới (hiệu quả hơn)
     */
    fun refreshNewCallLogs() {
        // Chỉ lấy cuộc gọi mới nhất để kiểm tra
        val queryCount = 10 // Chỉ lấy 10 cuộc gọi gần nhất để kiểm tra
        val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

        if (context.config.groupSubsequentCalls) {
            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLogAndSaveToDatabase(it)
            }
        } else {
            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLogAndSaveToDatabase(it)
            }
        }
    }

    /**
     * Đồng bộ toàn bộ lịch sử cuộc gọi (lần đầu)
     */
    fun syncAllCallHistory() {
        val queryCount = Int.MAX_VALUE // Lấy tất cả cuộc gọi
        val existingRecentCalls = emptyList<RecentCall>() // Không cần existing calls cho lần đầu

        if (context.config.groupSubsequentCalls) {
            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLogAndSaveToDatabase(it)
            }
        } else {
            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLogAndSaveToDatabase(it)
            }
        }
    }

    private fun prepareCallLogAndSaveToDatabase(calls: List<RecentCall>) {
        if (calls.isEmpty()) {
            return
        }

        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            viewModelScope.launch(Dispatchers.Default) {
                val privateContacts = getPrivateContacts()
                val updatedCalls = updateNamesIfEmpty(
                    maybeFilterPrivateCalls(calls, privateContacts),
                    contacts,
                    privateContacts
                )
                
                // Kiểm tra xem đây là lần đầu đồng bộ hay cuộc gọi mới
                val isFirstTimeSync = checkIfFirstTimeSync()
                
                if (isFirstTimeSync) {
                    // Lần đầu: Đồng bộ toàn bộ lịch sử cuộc gọi
                    syncAllCallHistoryToDatabase(updatedCalls)
                } else {
                    // Những lần sau: Chỉ xử lý cuộc gọi mới
                    processNewCallLogs(updatedCalls)
                }
                
                Log.d("KHOaCheck ", "${calls.first()}")
                // Bỏ phần cập nhật allLogs ở đây, để observeCallLogsFromDatabase() xử lý
            }
        }
    }

//    private fun prepareCallLog(calls: List<RecentCall>) {
//        if (calls.isEmpty()) {
//            _uiState.value.allLogs = emptyList()
//            return
//        }
//
//        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
//            viewModelScope.launch(Dispatchers.Default) {
//                val privateContacts = getPrivateContacts()
//                val updatedCalls = updateNamesIfEmpty(
//                    maybeFilterPrivateCalls(calls, privateContacts),
//                    contacts,
//                    privateContacts
//                )
//                Log.d("KHOaCheck ", "${calls.first()}")
//                _uiState.update {
//                    it.copy(
//                        recentCalls = calls,
//                        allLogs = groupCallsByDate(updatedCalls)
//                    )
//                }
//            }
//        }
//    }

    private fun getPrivateContacts(): ArrayList<Contact> {
        val cursor = context.getMyContactsCursor(false, true)
        return MyContactsContentProvider.getContacts(context, cursor)
    }

    private fun maybeFilterPrivateCalls(
        calls: List<RecentCall>,
        privateContacts: List<Contact>
    ): List<RecentCall> {
        return if (SMT_PRIVATE in context.baseConfig.ignoredContactSources) {
            val privateNumbers = privateContacts.flatMap { it.phoneNumbers }.map { it.value }
            calls.filterNot { it.phoneNumber in privateNumbers }
        } else {
            calls
        }
    }

    private fun updateNamesIfEmpty(
        calls: List<RecentCall>,
        contacts: List<Contact>,
        privateContacts: List<Contact>
    ): List<RecentCall> {
        val contactsWithNumbers = contacts.filter { it.phoneNumbers.isNotEmpty() }
        return calls.map { call ->
            if (call.phoneNumber == call.name) {
                val name =
                    privateContacts.firstOrNull { it.doesContainPhoneNumber(call.phoneNumber) }
                        ?.getNameToDisplay()
                        ?: contactsWithNumbers.firstOrNull { it.phoneNumbers.first().normalizedNumber == call.phoneNumber }
                            ?.getNameToDisplay()
                        ?: call.name
                call.copy(name = name)
            } else call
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

    fun refresh() = refreshCallLog()

    /**
     * Lưu call logs vào database
     */
    private suspend fun saveCallLogsToDatabase(calls: List<RecentCall>) {
        try {
            val callLogEntities = calls.map { call ->
                com.f19.local.entity.CallLogEntity(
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
                    groupedCalls = call.groupedCalls?.map { groupedCall ->
                        com.f19.local.entity.CallLogEntity(
                            phoneNumber = groupedCall.phoneNumber,
                            name = groupedCall.name,
                            photoUri = groupedCall.photoUri,
                            startTS = groupedCall.startTS,
                            duration = groupedCall.duration,
                            type = groupedCall.type,
                            simID = groupedCall.simID,
                            simColor = groupedCall.simColor,
                            specificNumber = groupedCall.specificNumber,
                            specificType = groupedCall.specificType,
                            isUnknownNumber = groupedCall.isUnknownNumber
                        )
                    }
                )
            }
            
            callLogLocalRepository.insertCallLogs(callLogEntities)
            Log.d("CallLogDB", "Saved ${callLogEntities.size} call logs to database")
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error saving call logs to database", e)
        }
    }

    /**
     * Kiểm tra xem đây có phải lần đầu đồng bộ không
     */
    private suspend fun checkIfFirstTimeSync(): Boolean {
        return try {
            val callLogsCount = callLogLocalRepository.getCallLogsCount()
            callLogsCount == 0 // Nếu database rỗng thì đây là lần đầu
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error checking first time sync", e)
            true // Nếu có lỗi, coi như lần đầu
        }
    }

    /**
     * Luồng 1: Đồng bộ toàn bộ lịch sử cuộc gọi vào database (lần đầu)
     */
    private suspend fun syncAllCallHistoryToDatabase(calls: List<RecentCall>) {
        try {
            val callLogEntities = calls.map { call ->
                createCallLogEntity(call)
            }
            
            callLogLocalRepository.insertCallLogs(callLogEntities)
            Log.d("CallLogDB", "First time sync: Saved ${callLogEntities.size} call logs to database")
            
            // Đánh dấu đã đồng bộ xong
            markFirstTimeSyncComplete()
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error in first time sync", e)
        }
    }

    /**
     * Luồng 2: Xử lý cuộc gọi mới (những lần sau)
     */
    private suspend fun processNewCallLogs(newCalls: List<RecentCall>) {
        try {
            // Lấy danh sách cuộc gọi hiện tại từ database
            val existingCallLogs = callLogLocalRepository.getAllCallLogs().first()
            
            // Nhóm cuộc gọi hiện tại theo phoneNumber và ngày
            val existingCallsByPhoneAndDay = existingCallLogs.groupBy { call ->
                val callDate = java.time.Instant.ofEpochMilli(call.startTS)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()
                "${call.phoneNumber}_${callDate}"
            }
            
            val callsToInsert = mutableListOf<com.f19.local.entity.CallLogEntity>()
            val callsToUpdate = mutableListOf<com.f19.local.entity.CallLogEntity>()
            
            for (newCall in newCalls) {
                val callDate = java.time.Instant.ofEpochMilli(newCall.startTS)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate()
                val key = "${newCall.phoneNumber}_${callDate}"
                
                val existingCallsForPhone = existingCallsByPhoneAndDay[key]
                
                if (existingCallsForPhone == null) {
                    // Số điện thoại chưa có cuộc gọi hôm nay → thêm mới
                    callsToInsert.add(createCallLogEntity(newCall))
                    Log.d("CallLogDB", "New call for today: ${newCall.phoneNumber}")
                } else {
                    // Số điện thoại đã có cuộc gọi hôm nay → update groupedCalls
                    val existingCall = existingCallsForPhone.first()
                    val updatedGroupedCalls = (existingCall.groupedCalls ?: emptyList()).toMutableList()
                    
                    // Thêm cuộc gọi mới vào groupedCalls
                    updatedGroupedCalls.add(createCallLogEntity(newCall))
                    
                    // Cập nhật existing call với groupedCalls mới
                    val updatedCall = existingCall.copy(groupedCalls = updatedGroupedCalls)
                    callsToUpdate.add(updatedCall)
                    Log.d("CallLogDB", "Updated grouped calls for: ${newCall.phoneNumber}")
                }
            }
            
            // Thực hiện insert và update
            if (callsToInsert.isNotEmpty()) {
                callLogLocalRepository.insertCallLogs(callsToInsert)
                Log.d("CallLogDB", "Inserted ${callsToInsert.size} new call logs")
            }
            
            if (callsToUpdate.isNotEmpty()) {
                callLogLocalRepository.updateCallLogs(callsToUpdate)
                Log.d("CallLogDB", "Updated ${callsToUpdate.size} existing call logs with new grouped calls")
            }
            
            if (callsToInsert.isEmpty() && callsToUpdate.isEmpty()) {
                Log.d("CallLogDB", "No new call logs to save")
            }
            
        } catch (e: Exception) {
            Log.e("CallLogDB", "Error processing new call logs", e)
        }
    }

    /**
     * Đánh dấu đã đồng bộ lần đầu xong
     */
    private suspend fun markFirstTimeSyncComplete() {
        // Có thể lưu flag vào SharedPreferences hoặc database
        Log.d("CallLogDB", "First time sync completed")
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
            groupedCalls = call.groupedCalls?.map { groupedCall ->
                createCallLogEntity(groupedCall)
            }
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
                        groupedCalls = entity.groupedCalls?.map { groupedEntity ->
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
                        }?.toMutableList()
                    )
                }
                
                _uiState.update {
                    it.copy(
                        recentCalls = recentCalls,
                        allLogs = groupCallsByDate(recentCalls)
                    )
                }
            }
        }
    }

    /**
     * Refresh favorite contacts từ local DB
     */
    fun refreshFavoriteContacts() {
        viewModelScope.launch {
            loadFavoriteContactsFromLocalDB()
        }
    }


    fun onSegmentChange(seg: Seg) {
        _uiState.update { it.copy(selectedSegment = seg) }
    }

    /**
     * Refresh favorite contacts từ server (cho các thao tác thêm/xóa)
     */
    private fun fetchFavoriteContactsVlo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getFavoriteContactsUseCase.execute()
                .onSuccess { response: GetFavoriteContactsResponse ->
                    val serverFavorites = response.data.content.map { serverContact ->
                        ContactLocal(
                            id = serverContact.id ?: "",
                            name = serverContact.name ?: "",
                            phoneNumbers = serverContact.phone?.toStandardPhoneNumberWithPlus().toString(),
                            photoUri = null,
                            starred = 1,
                            lookupKey = null,
                            contactId = 0
                        )
                    }

                    // Cập nhật local database
                    favoriteContactLocalRepository.insertAllFavoriteContacts(serverFavorites)

                    // Cập nhật UI
                    updateFavoriteContactsUI(serverFavorites)

                    _uiState.update { it.copy(isLoading = false) }
                    Log.d(
                        "fetchFavoriteContacts",
                        "Successfully refreshed ${serverFavorites.size} favorites from server"
                    )
                }.onFailure { ex ->
                Log.e("fetchFavoriteContacts", "Failed to fetch favorites from server", ex)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun fetchBlockedContactsVlo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getBlockedContactsUseCase.execute().onSuccess { response: GetBlockedContactsResponse ->
                Log.d(
                    "fetchBlockedContactsVlo",
                    "API call successful: ${response.data.content.size} contacts"
                )


                _uiState.update {
                    it.copy(
                        isLoading = false,
                        blockContactsVlo = response.data.content
                    )
                }
            }.onFailure { ex ->
                Log.e("fetchBlockedContactsVlo", "Failed to fetch blocked contacts", ex)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Hash phone number theo logic: bỏ dấu + và hash với key từ keystore
     */
    private fun hashPhoneNumber(phoneNumber: String): String {
        return try {
            // Bỏ dấu + ở đầu nếu có
            val cleanPhone = if (phoneNumber.startsWith("+")) {
                phoneNumber.substring(1)
            } else {
                phoneNumber
            }

            // Hash với key từ keystore
            val hashKey = KeyStoreCrypto.unwrapHashKey(context)
            HashUtils.generateXXHash64(cleanPhone, hashKey) ?: cleanPhone
        } catch (e: Exception) {
            Log.e("PhoneScreenViewModel", "Failed to hash phone number: $phoneNumber", e)
            // Fallback về phone gốc nếu hash thất bại
            phoneNumber
        }
    }

    /**
     * Khởi tạo favorite contacts theo logic:
     * - Lần đầu: Lưu FavoriteContact vào DB local, check server có data không, nếu không có thì đồng bộ lên server
     * - Những lần sau: Lấy FavoriteContact từ local DB để đọc
     */
    private fun initializeFavoriteContacts() {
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
                    phoneNumbers = contact.phoneNumbers.firstOrNull()?.value?.toStandardPhoneNumberWithPlus() ?: "",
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
                    Log.d("FavoriteContacts", "Server already has ${response.data.content.size} contacts, skipping sync")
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
     * Những lần sau: Lấy favorite contacts từ server
     */
    private suspend fun loadFavoriteContactsFromServer() {
        try {
            // Lấy từ server
            getFavoriteContactsUseCase.execute().onSuccess { response ->
                val serverFavorites = response.data.content.map { serverContact ->
                    ContactLocal(
                        id = serverContact.id ?: "",
                        name = serverContact.name ?: "",
                        phoneNumbers = serverContact.phone?.toStandardPhoneNumberWithPlus() ?: "",
                        photoUri = null,
                        starred = 1,
                        lookupKey = null,
                        contactId = 0
                    )
                }

                // Cập nhật local database
                favoriteContactLocalRepository.insertAllFavoriteContacts(serverFavorites)

                // Cập nhật UI
                updateFavoriteContactsUI(serverFavorites)

                Log.d("FavoriteContacts", "Loaded ${serverFavorites.size} favorites from server")
            }.onFailure { ex ->
                Log.e("FavoriteContacts", "Failed to load from server, loading from local DB", ex)
                // Fallback: load từ local DB
                loadFavoriteContactsFromLocalDB()
            }
        } catch (e: Exception) {
            Log.e("FavoriteContacts", "Error loading from server", e)
            // Fallback: load từ local DB
            loadFavoriteContactsFromLocalDB()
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
                    photoData = PhotoData(
                        filename = contact.photoUri,
                        data = bitmapToBase64(contact.photo)
                    ),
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

    fun bitmapToBase64(bitmap: Bitmap?): String? {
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

//    private fun getBlockContacts() {
//        val blockedNumbers = context.getBlockedNumbers()
//        _uiState.update { it.copy(blockContacts = blockedNumbers) }
//        Log.d("KHOATEST",_uiState.value.blockContacts.size.toString())
//    }


//    fun moveFavorite(from: ItemPosition, to: ItemPosition) {
//        dragFavoriteList = dragFavoriteList.toMutableList().apply {
//            add(to.index, removeAt(from.index))
//        }
//    }
//
//    fun removeFavoriteItem(item: ItemData) {
//        dragFavoriteList = dragFavoriteList.filterNot { it.key == item.key }
//    }
//
//    fun isFavoriteDragEnabled(draggedOver: ItemPosition, dragging: ItemPosition) = dragFavoriteList.getOrNull(draggedOver.index)?.isLocked != true

    fun listContactToItemData(): List<ItemData> {
        return _uiState.value.favoriteCalls.mapIndexed { index, contact ->
            ItemData(
                title = contact.name,
                key = "id${contact.id}",
                photoUri = contact.photoUri ?: "",
                isLocked = false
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
                val request = CreateContactRequest(
                    primaryPhone = phone,
                    notes = note,
                    nickname = name
                )

                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->
                    Log.d(
                        "createBlockedContact",
                        "Successfully created blocked contact: ${response.data.name}"
                    )

                    // Refresh danh sách blocked contacts
                    fetchBlockedContactsVlo()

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
     * Tạo blocked contact từ RecentCall
     */
//    fun createBlockedContactFromRecentCall(recentCall: RecentCall) {
//        createBlockedVloContact(
//            name = recentCall.name,
//            phone = recentCall.phoneNumber,
//            note = "Blocked from call log"
//        )
//    }

    /**
     * Tạo blocked contact từ số điện thoại
     */
    fun createBlockedContactFromPhone(phone: String, name: String = "") {
        createBlockedVloContact(
            name = name.ifEmpty { phone.toStandardPhoneNumberWithPlus() },
            phone = phone.toStandardPhoneNumberWithPlus()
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

                    // Refresh danh sách blocked contacts
                    fetchBlockedContactsVlo()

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
    fun removeBlockedContactFromContact(contact: BlockedContact?) {
        removeBlockedContact(contact?.phone.toString())
    }

    /**
     * Bỏ chặn contact từ số điện thoại (đã chuẩn hóa)
     */
    fun removeBlockedContactFromPhone(phone: String) {
        // Chuẩn hóa số điện thoại trước khi gọi API
        val standardizedPhone = phone.toStandardPhoneNumber()
        removeBlockedContact(standardizedPhone)
    }

    /**
     * Tạo favorite contact mới
     */
//    fun createFavoriteVloContact(
//        phone: String? = null,
//        fileAs: String? = null,
//    ) {
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//
//            try {
//                val request = CreateContactRequest(
//                    contactId = phone,
//                    primaryPhone = phone,
//                    fileAs = fileAs,
//                )
//
//                createFavoriteContactUseCase.execute(request).onSuccess { response ->
//                    Log.d(
//                        "createFavoriteContact",
//                        "Successfully created favorite contact: ${response.data.name}"
//                    )
//
//                    // Refresh danh sách favorite contacts từ local DB
//                    loadFavoriteContactsFromLocalDB()
//
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            blockSuccess = !it.blockSuccess  // Trigger UI update
//                        )
//                    }
//                }.onFailure { ex ->
//                    Log.e("createFavoriteContact", "Failed to create favorite contact", ex)
//                    _uiState.update { it.copy(isLoading = false) }
//                }
//            } catch (e: Exception) {
//                Log.e("createFavoriteContact", "Exception creating favorite contact", e)
//                _uiState.update { it.copy(isLoading = false) }
//            }
//        }
//    }

    /**
     * Tạo favorite contact từ RecentCall
     */
//    fun createFavoriteContactFromRecentCall(recentCall: RecentCall) {
//        createFavoriteVloContact(
//            name = recentCall.name,
//            phone = recentCall.phoneNumber,
//            note = "Thêm từ cuộc gọi gần đây"
//        )
//    }

    /**
     * Tạo nhiều favorite contacts cùng lúc
     */
    fun createMultipleFavoriteContacts(contacts: List<Pair<String, String?>>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val requests = contacts.map { (phone, name) ->
                    CreateContactRequest(
                        contactId = phone.toStandardPhoneNumber(),
                        primaryPhone = phone.toStandardPhoneNumber(),
                        namePrefix = null,
                        firstName = null,
                        phoneticFirstName = null,
                        middleName = null,
                        phoneticMiddleName = null,
                        lastName = null,
                        phoneticLastName = null,
                        nameSuffix = null,
                        nickname = name,
                        fileAs = name ?: phone,
                        company = null,
                        department = null,
                        title = null,
                        birthday = null,
                        nonGregorianBirthday = null,
                        website = null,
                        notes = "Added from app",
                        photoData = null,
                        labels = null,
                        phoneNumbers = listOf(
                            com.f19.model.request.PhoneNumber(
                                label = "Mobile",
                                number = phone.toStandardPhoneNumber()
                            )
                        ),
                        emails = null,
                        addresses = null,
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
                    Log.d(
                        "createMultipleFavoriteContacts",
                        "Successfully created ${requests.size} favorite contacts"
                    )

                    // Refresh danh sách favorite contacts từ local DB
                    loadFavoriteContactsFromLocalDB()

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            blockSuccess = !it.blockSuccess  // Trigger UI update
                        )
                    }
                }.onFailure { ex ->
                    Log.e(
                        "createMultipleFavoriteContacts",
                        "Failed to create multiple favorite contacts",
                        ex
                    )
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e(
                    "createMultipleFavoriteContacts",
                    "Exception creating multiple favorite contacts",
                    e
                )
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
