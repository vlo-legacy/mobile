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
import com.f19.call.extensions.hasPhonePermissions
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

import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import androidx.core.net.toUri
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.helpers.CallLogManager
import com.f19.call.helpers.FavoriteContactManager
import com.f19.call.helpers.ImageHelper.bitmapToBase64
import com.f19.call.helpers.InitializeContactsManager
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
    private val getProfilesBasicInfoUseCase: GetProfilesBasicInfoUseCase,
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

    private val favoriteContactManager = FavoriteContactManager(
        context,
        favoriteContactLocalRepository,
        createFavoriteContactUseCase,
        createMultipleFavoriteContactsUseCase,
        getFavoriteContactsUseCase
    )
    private val blockedContactManager = BlockedContactManager(context, getBlockedContactsUseCase)
    private val initializeContactsManager = InitializeContactsManager(context,syncContactsUseCase,getContactsStatusUseCase)

    private val callLogManager = CallLogManager(context,callLogLocalRepository)

    init {
        // Đăng ký EventBus
//        EventBus.getDefault().register(this)
        
        //done
        initializeFavoriteContacts()
        fetchBlockedContactsVlo()
        setupBlockedContactsObserver()
        
        // Chỉ khởi tạo call log khi có đủ quyền
//        if (context.hasPhonePermissions()) {
//            initCallLog()
//        }
        
        // Khởi tạo đồng bộ danh bạ
        initializeContactsSync()
        //not done
        observeCallLogsFromDatabase()

        // Setup observer cho profile API results
        setupProfileApiObserver()

        // Setup observer cho profile database để đồng bộ data
        observeProfileDatabase()
    }

    fun initCallLog(){
        callLogManager.initCallLog(_uiState.value.allLogs.filterIsInstance<RecentCall>(),viewModelScope)
    }

    fun hasPhonePermissions(): Boolean{
        return context.hasPhonePermissions()
    }

    /**
     * Khởi tạo call log khi có đủ quyền
     * Có thể gọi từ bên ngoài khi người dùng cấp quyền
     */
    fun initCallLogIfPermissionGranted() {
        Log.d("PhoneScreenViewModel", "initCallLogIfPermissionGranted called")
        Log.d("PhoneScreenViewModel", "hasPhonePermissions: ${context.hasPhonePermissions()}")
        if (context.hasPhonePermissions()) {
            Log.d("PhoneScreenViewModel", "Calling initCallLog()")
            initCallLog()
        } else {
            Log.d("PhoneScreenViewModel", "No phone permissions, skipping initCallLog")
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

    /**
     * Quan sát call logs từ database
     */
    private fun observeCallLogsFromDatabase() {
        viewModelScope.launch {
            callLogLocalRepository.getAllCallLogs().collect { callLogEntities ->
                val recentCalls = callLogEntities.map { entity ->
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
//                        groupedCalls = entity.groupedCalls?.let { groupedCalls ->
//                            groupedCalls.map { groupedEntity ->
//                                RecentCall(
//                                    id = groupedEntity.id.toInt(),
//                                    phoneNumber = groupedEntity.phoneNumber,
//                                    name = groupedEntity.name,
//                                    photoUri = groupedEntity.photoUri,
//                                    startTS = groupedEntity.startTS,
//                                    duration = groupedEntity.duration,
//                                    type = groupedEntity.type,
//                                    simID = groupedEntity.simID,
//                                    simColor = groupedEntity.simColor,
//                                    specificNumber = groupedEntity.specificNumber,
//                                    specificType = groupedEntity.specificType,
//                                    isUnknownNumber = groupedEntity.isUnknownNumber
//                                )
//                            }.toMutableList()
//                        }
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
     * Xử lý cuộc gọi mới từ EventBus
     */
    fun handleNewCallFromEventBus() {
        val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()
        callLogManager.handleNewCallFromEventBus(existingRecentCalls, viewModelScope)
    }

    fun unblockPhone() {
        removeBlockedContactFromContact(_uiState.value.selectBlockedNumber)
        _uiState.update { it.copy(unblockSuccess = !_uiState.value.unblockSuccess) }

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

    fun onSegmentChange(seg: Seg) {
        _uiState.update { it.copy(selectedSegment = seg) }
    }


    ///Block
    fun fetchBlockedContactsVlo() {
        blockedContactManager.fetchBlockedContacts(
            coroutineScope = viewModelScope,
            onLoading = {
                _uiState.update { it.copy(isLoading = true) }
            },
            onSuccess = {
                _uiState.update { it.copy(isLoading = false) }
            },
            onError = { e ->
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo", e)
                _uiState.update { it.copy(isLoading = false) }
            })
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

    fun blockSelected() {
        _uiState.value.recentCallsToBlock.forEach { recentCall ->



            blockedContactManager.createBlockedContactFromPhone(
                phone = recentCall.phoneNumber,
                name = recentCall.name.ifEmpty { recentCall.phoneNumber },
                coroutineScope = viewModelScope,
                onLoading = {
                    _uiState.update { it.copy(isLoading = true) }
                },
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false) }
                },
                onError = { e ->
                    Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo ${e.toString()}", )
                    _uiState.update { it.copy(isLoading = false) }
                }
            )
        }
        _uiState.update { it.copy(blockSuccess = !_uiState.value.blockSuccess) }
        clearSelection()
    }

    /**
     * Bỏ chặn contact
     */
    fun removeBlockedContact(phone: String) {

        blockedContactManager.removeBlockedContact(
            phone = phone,
            coroutineScope = viewModelScope,
            onLoading = {
                _uiState.update { it.copy(isLoading = true) }
            },
            onSuccess = {
                _uiState.update { it.copy(isLoading = false,unblockSuccess = !it.unblockSuccess) }
            },
            onError = { e ->
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo",)
                _uiState.update { it.copy(isLoading = false) }
            }
        )
    }

    /**
     * Bỏ chặn contact từ BlockedContact
     */
    fun removeBlockedContactFromContact(contact: BlockedContactToDB?) {
        removeBlockedContact(contact?.primaryPhone.toString())
    }

    /**
     * Khởi tạo favorite contacts theo logic:
     * - Lần đầu: Lưu FavoriteContact vào DB local, check server có data không, nếu không có thì đồng bộ lên server
     * - Những lần sau: Lấy FavoriteContact từ local DB để đọc
     */
    fun initializeFavoriteContacts() {
        favoriteContactManager.initializeFavoriteContacts(coroutineScope = viewModelScope)
        viewModelScope.launch {
            var favoriteContact = favoriteContactManager.loadFavoriteContactsFromLocalDB()
            _uiState.update { it.copy(favoriteCalls = favoriteContact) }
            dragFavoriteList = listContactToItemData()
            _favoriteContacts.clear()
            _favoriteContacts.addAll(favoriteContact)
        }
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

    fun callHandle(number: String) {
        _uiState.update {
            it.copy(
                showCallUiHandle = true,
                phoneNumber = number
            )
        }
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
        initializeContactsManager.initializeContactsSync(viewModelScope)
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

    fun onCallUiHandleDismiss() {
        _uiState.update { it.copy(showCallUiHandle = false) }
    }

    /**
     * Hiển thị CallUiHandle dialog để cài đặt sim mặc định
     */
    fun showDefaultSimSelection() {
        _uiState.update { 
            it.copy(
                showCallUiHandle = true,
                phoneNumber = "" // Không cần số điện thoại cho việc cài đặt sim mặc định
            ) 
        }
    }

    /**
     * Xóa các cuộc gọi được chọn
     */
    fun deleteSelectedCalls() {
        viewModelScope.launch {
            try {
                Log.d("PhoneScreenViewModel", "Deleting ${_selectedItems.value.size} selected calls")
                
                _uiState.update { it.copy(isLoading = true) }
                
                // Chỉ xóa khi đang ở Seg.ALL và có cuộc gọi được chọn
                if (_uiState.value.selectedSegment == Seg.ALL && _selectedItems.value.isNotEmpty()) {
                    // Sử dụng CallLogManager để xóa các cuộc gọi đã chọn
                    callLogManager.deleteRecentCalls(_selectedItems.value.toList()) {
                        Log.d("PhoneScreenViewModel", "Successfully deleted selected calls")
                        _uiState.update { it.copy(isLoading = false) }
                        
                        // Clear selection sau khi xóa thành công
                        clearSelection()
                        
                        // Reload dữ liệu sau khi xóa thành công
                        // Dữ liệu sẽ tự động được cập nhật thông qua observeCallLogsFromDatabase
                    }
                } else {
                    Log.d("PhoneScreenViewModel", "No calls selected or not in Seg.ALL")
                    _uiState.update { it.copy(isLoading = false) }
                }
                
            } catch (e: Exception) {
                Log.e("PhoneScreenViewModel", "Error deleting selected calls", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Xóa tất cả cuộc gọi trong Seg.ALL
     */
    fun deleteAllCalls() {
        viewModelScope.launch {
            try {
                Log.d("PhoneScreenViewModel", "Deleting all calls for Seg.ALL")
                
                _uiState.update { it.copy(isLoading = true) }
                
                // Chỉ xóa tất cả cuộc gọi (không phân biệt type) khi đang ở Seg.ALL
                if (_uiState.value.selectedSegment == Seg.ALL) {
                    // Lấy tất cả cuộc gọi từ allLogs
                    val allRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()
                    
                    if (allRecentCalls.isNotEmpty()) {
                        // Sử dụng CallLogManager để xóa tất cả cuộc gọi
                        callLogManager.deleteRecentCalls(allRecentCalls) {
                            Log.d("PhoneScreenViewModel", "Successfully deleted all calls")
                            _uiState.update { it.copy(isLoading = false) }
                            
                            // Reload dữ liệu sau khi xóa thành công
                            // Dữ liệu sẽ tự động được cập nhật thông qua observeCallLogsFromDatabase
                        }
                    } else {
                        Log.d("PhoneScreenViewModel", "No calls to delete")
                        _uiState.update { it.copy(isLoading = false) }
                    }
                } else {
                    Log.d("PhoneScreenViewModel", "Not in Seg.ALL, skipping delete all calls")
                    _uiState.update { it.copy(isLoading = false) }
                }
                
            } catch (e: Exception) {
                Log.e("PhoneScreenViewModel", "Error deleting all calls", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
