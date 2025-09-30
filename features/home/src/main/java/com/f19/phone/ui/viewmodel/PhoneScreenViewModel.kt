package com.f19.phone.ui.viewmodel

import android.content.Context
import android.provider.Telephony
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.csv.CSVImportScheduler
import com.f19.call.csv.triggerCSVImportIfNeeded
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getSimInfo
import com.f19.call.extensions.hasPermission
import com.f19.call.extensions.hasPhonePermissions
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.helpers.CallLogManager
import com.f19.call.helpers.FavoriteContactManager
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.csv.CSVImportScheduler
import com.f19.call.csv.isCSVImportTriggered
import com.f19.call.csv.triggerCSVImportIfNeeded
import com.f19.call.helpers.PERMISSION_READ_SMS
import com.f19.call.model.RecentCall
import com.f19.common.utils.PhoneUtil.formatPhoneToE164
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.CreateMultipleFavoriteContactsUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.impl.GetContactsStatusUseCase
import com.f19.domain.usecase.contact.impl.GetFavoriteContactsUseCase
import com.f19.domain.usecase.contact.impl.RemoveFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.SyncContactsUseCase
import com.f19.domain.usecase.search.impl.GetProfilesBasicInfoUseCase
import com.f19.domain.usecase.user.impl.BlockSettingUseCase
import com.f19.local.model.ProfileEntity
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.BlockedContactToDB
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.favorite_contacts.ItemData
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.collections.map
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.helpers.CallLogManager
import com.f19.call.helpers.FavoriteContactManager
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.call.impl.GetServerPublicKeyUseCase
import com.f19.domain.usecase.contact.impl.RemoveFavoriteContactUseCase
import com.f19.domain.usecase.user.impl.BlockSettingUseCase
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.BlockedContactToDB
import kotlin.collections.toSet

@HiltViewModel
class PhoneScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val createMultipleFavoriteContactsUseCase: CreateMultipleFavoriteContactsUseCase,
    private val getContactsStatusUseCase: GetContactsStatusUseCase,
    private val syncContactsUseCase: SyncContactsUseCase,
    private val removeFavoriteContactUseCase: RemoveFavoriteContactUseCase,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
    private val callLogLocalRepository: CallLogLocalRepository,
    private val profileLocalRepository: ProfileLocalRepository,
    private val getProfilesBasicInfoUseCase: GetProfilesBasicInfoUseCase,
    private val getBlockedCountriesUseCase: GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase,
    private val blockSettingUseCase: BlockSettingUseCase,
    private val csvImportScheduler: CSVImportScheduler,
    private val apiPhoneCacheLocalRepository: ApiPhoneCacheLocalRepository,
) : ViewModel() {

    // Profile Helper để quản lý API calls với database integration
    private val profileHelper = PhoneScreenProfileHelper(
        coroutineScope = viewModelScope,
        profileRepository = profileLocalRepository,
        getProfilesBasicInfoUseCase = getProfilesBasicInfoUseCase,
                apiPhoneCacheLocalRepository=apiPhoneCacheLocalRepository
    )

    private val _uiState = MutableStateFlow(PhoneScreenState())
    val state = _uiState.asStateFlow()

    private val _favoriteContacts = mutableStateListOf<com.f19.model.ContactLocal>()

//    private val recentsHelper = RecentsHelper(context)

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
        getFavoriteContactsUseCase,
        removeFavoriteContactUseCase,
    )
    private val blockedContactManager = BlockedContactManager(
        context,
        getBlockedContactsUseCase,
        getBlockedCountriesUseCase,
        getBlockedSerialPhoneNumbersUseCase
    )
//    private val initializeContactsManager = InitializeContactsManager(context, syncContactsUseCase, getContactsStatusUseCase)

    private val callLogManager = CallLogManager(context, callLogLocalRepository)

    init {

        //done
        initializeFavoriteContacts()
        fetchBlockedContactsVlo()
        setupBlockedContactsObserver()
        setupFavoriteContactsObserver()

        // Khởi tạo đồng bộ danh bạ
//        initializeContactsSync()
        //not done
        observeCallLogsFromDatabase()

        // Setup observer cho profile API results
        setupProfileApiObserver()

        // Setup observer cho profile database để đồng bộ data
        observeProfileDatabase()

        loadSimCount()
        getBlockSetting()

        // Trigger CSV import sau khi user login và vào PhoneScreen
        triggerCSVImportIfNeeded(context, csvImportScheduler)
        if(isCSVImportTriggered(context, csvImportScheduler)){

        }
    }

    fun getBlockSetting() {
        if (context.baseConfig.blockStatusVlo != null) {
            viewModelScope.launch {
                blockSettingUseCase.execute().onSuccess { response ->
                    Log.d("BlockManageViewModel", "API Response: $response")
                    context.baseConfig.blockStatusVlo = response.protectionLevel
                    context.baseConfig.isBlockUnknownNumbersVlo =
                        response.blockUnknownNumbers == true || response.blockNonContacts == true
                    context.baseConfig.isBlockForeignNumbersVlo =
                        response.blockForeignNumbers == true

                }
                    .onError { err ->
                        Log.e("BlockManageViewModel", "API Error: $err")

                    }
            }
        }
    }

    fun initCallLog() {
        callLogManager.initCallLog(
            _uiState.value.allLogs.filterIsInstance<RecentCall>(),
            viewModelScope
        )
    }

    fun hasPhonePermissions(): Boolean {
        return context.hasPhonePermissions()
    }

    /**
     * Khởi tạo call log khi có đủ quyền
     * Có thể gọi từ bên ngoài khi người dùng cấp quyền
     */
    fun initCallLogIfPermissionGranted() {
        if (context.hasPhonePermissions()) {
            initCallLog()
        }
    }

//    private fun groupCallsByDate(recentCalls: List<RecentCall>): List<CallLogItem> {
//        val callLog = mutableListOf<CallLogItem>()
//        var lastDayCode = ""
//        for (call in recentCalls) {
//            val currentDayCode = call.getDayCode()
//            if (currentDayCode != lastDayCode) {
//                callLog += CallLogItem.Date(timestamp = call.startTS, dayCode = currentDayCode)
//                lastDayCode = currentDayCode
//            }
//
//            callLog += call
//        }
//
//        return callLog
//    }

    /**
     * Quan sát call logs từ database
     */
    private fun observeCallLogsFromDatabase() {
//        viewModelScope.launch {
//
//            // Sử dụng CallLogManager để lấy và chuyển đổi dữ liệu
//            val callLogItems = callLogManager.getRecentCallsFromDatabase()
//
//            // Lọc ra RecentCall từ CallLogItem
//            val recentCalls = callLogItems.filterIsInstance<RecentCall>()
//
//            _uiState.update {
//                it.copy(
//                    recentCalls = recentCalls,
//                    allLogs = callLogItems
//                )
//            }
//
//            // Sau khi call logs đã load, trigger merge với profile data
//            viewModelScope.launch {
//                try {
//                    val profiles = profileLocalRepository.getAllProfiles().first()
//                    if (profiles.isNotEmpty() && callLogItems.isNotEmpty()) {
//                        Log.d(
//                            "ProfileDB",
//                            "Call logs loaded, triggering merge with ${profiles.size} profiles"
//                        )
//                        mergeProfileDataWithCallLogs(profiles)
//                    }
//                } catch (e: Exception) {
//                    Log.e("ProfileDB", "Error getting profiles for initial merge", e)
//                }
//            }
//        }
        viewModelScope.launch {
            callLogManager.observeRecentCallsFromDatabase()
                .collect { callLogItems ->
                    // Lọc ra RecentCall từ CallLogItem
                    val recentCalls = callLogItems.filterIsInstance<RecentCall>()

                    _uiState.update {
                        it.copy(
                            recentCalls = recentCalls,
                            allLogs = callLogItems
                        )
                    }

                    // Trigger merge với profile data
                    try {
                        val profiles = profileLocalRepository.getAllProfiles().first()
                        if (profiles.isNotEmpty() && callLogItems.isNotEmpty()) {
                            mergeProfileDataWithCallLogs(profiles)
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileDB", "Error getting profiles for merge", e)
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
        blockedContactManager.setupBlockedContactsObserver(
            coroutineScope = viewModelScope,
            onContactsChanged = { contacts ->
                _uiState.update {
                    it.copy(
                        blockContactsVlo = contacts ?: emptyList(),
                        isLoading = false
                    )
                }
            },
            onError = { e ->
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        )
    }

    /**
     * Thiết lập observer để lắng nghe thay đổi favorite contacts từ database
     * UI sẽ tự động cập nhật khi có thay đổi trong danh sách yêu thích
     */
    private fun setupFavoriteContactsObserver() {
        viewModelScope.launch {
            try {
                // Lấy Flow từ FavoriteContactManager để lắng nghe thay đổi
                favoriteContactManager.observeFavoriteContacts().collectLatest { favoriteContacts ->
                    Log.d(
                        "setupFavoriteContactsObserver",
                        "Favorite contacts database changed: ${favoriteContacts.size} contacts"
                    )

                    // Cập nhật UI state
                    _uiState.update {
                        it.copy(favoriteCalls = favoriteContacts)
                    }

                    // Cập nhật dragFavoriteList cho drag & drop
                    dragFavoriteList = favoriteContacts.mapIndexed { index, contact ->
                        ItemData(
                            title = contact.name,
                            key = "id${contact.id}",
                            photoUri = contact.photoUri ?: "",
                            isLocked = false,
                            contactId = contact.id,
                            phoneNum = contact.phoneNumbers
                        )
                    }

                    // Cập nhật _favoriteContacts list
                    _favoriteContacts.clear()
                    _favoriteContacts.addAll(favoriteContacts)

                    Log.d("setupFavoriteContactsObserver", "Updated favorite contacts UI state")
                }
            } catch (e: Exception) {
                Log.e("setupFavoriteContactsObserver", "Error observing favorite contacts", e)
            }
        }
    }

    fun blockSelected() {
        _uiState.value.recentCallsToBlock.forEach { recentCall ->


            blockedContactManager.createBlockedContactFromPhone(
                phone = formatPhoneToE164(recentCall.phoneNumber),
                name = recentCall.name.ifEmpty { recentCall.phoneNumber },
                coroutineScope = viewModelScope,
                onLoading = {
                    _uiState.update { it.copy(isLoading = true) }
                },
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false) }
                },
                onError = { e ->
                    Log.e(
                        "fetchBlockedContactsVlo",
                        "Error in fetchBlockedContactsVlo ${e.toString()}"
                    )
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
                _uiState.update { it.copy(isLoading = false, unblockSuccess = !it.unblockSuccess) }
            },
            onError = { e ->
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo")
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
     *
     * Lưu ý: Flow observer sẽ tự động cập nhật UI khi có thay đổi trong database
     */
    fun initializeFavoriteContacts() {
        favoriteContactManager.initializeFavoriteContacts(coroutineScope = viewModelScope)
        // Flow observer sẽ tự động cập nhật UI state, không cần load thủ công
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
     * Loại bỏ contact khỏi danh sách yêu thích
     */
    fun removeFromFavorites(phoneNumber: String) {
        favoriteContactManager.removeFromFavorites(
            coroutineScope = viewModelScope,
            phoneNumber = phoneNumber,
            onSuccess = {
                Log.d("FavoriteContacts", "Successfully removed $phoneNumber from favorites")
                // UI sẽ tự động cập nhật thông qua setupFavoriteContactsObserver()
            },
            onError = { errorMessage ->
                Log.e(
                    "FavoriteContacts",
                    "Error removing $phoneNumber from favorites: $errorMessage"
                )
                // Có thể thêm logic hiển thị thông báo lỗi cho user nếu cần
            }
        )
    }

    fun callHandle(number: String) {
        _uiState.update {
            it.copy(
                showCallUiHandle = true,
                phoneNumber = number
            )
        }
        Log.d("aa", _uiState.value.showCallUiHandle.toString())
    }

    fun onCallUiHandleDismiss() {
        _uiState.update { it.copy(showCallUiHandle = false) }
    }

    fun showSetDefaultSim() {
        _uiState.update {
            it.copy(
                showSetDefaultSim = true,
            )
        }
    }

    fun onSetDefaultSimDismiss() {
        _uiState.update { it.copy(showSetDefaultSim = false) }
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
        onError: (String) -> Unit,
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
//    private fun initializeContactsSync() {
//        initializeContactsManager.initializeContactsSync(viewModelScope)
//    }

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

    fun mergeCallWithProfile(
        call: RecentCall,
        profileData: ProfileEntity,
    ): RecentCall {
        return call.copy(
            name = if (profileData.givenName?.isNotEmpty() == true) {
                profileData.givenName.toString()
            } else {
                profileData.name.toString()
            },
            photoUri = if (call.photoUri.isBlank()) {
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

                var mergedCount = 0

                val updatedAllLogs = currentAllLogs.map { callLogItem ->
                    when (callLogItem) {
                        is RecentCall -> {
                            val profile =
                                profileMap[callLogItem.phoneNumber.toStandardPhoneNumber()]
                            val profile = profileMap[formatPhoneToE164(callLogItem.phoneNumber)]
                            if (profile != null) {
                                // Kiểm tra xem số điện thoại có trong danh bạ không
                                // Nếu có trong danh bạ thì không cần update, nếu không có mới update
                                val isInContacts =
                                    context.isPhoneInContacts(callLogItem.phoneNumber)
                                if (!isInContacts) {
                                    mergedCount++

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
                                    // Số có trong danh bạ hoặc không có profile, không cần update
                                    callLogItem
                                }
                            } else {
                                callLogItem
                            }
                        }

                        else -> callLogItem // CallLogItem.Date không cần update
                    }
                }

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
     * Xóa các cuộc gọi được chọn
     */
    fun deleteSelectedCalls() {
        viewModelScope.launch {
            try {
                Log.d(
                    "PhoneScreenViewModel",
                    "Deleting ${_selectedItems.value.size} selected calls"
                )

                _uiState.update { it.copy(isLoading = true) }

                callLogManager.deleteRecentCalls(_selectedItems.value.toList()) {
                    Log.d("PhoneScreenViewModel", "Successfully deleted selected calls")
                    _uiState.update { it.copy(isLoading = false) }

                    clearSelection()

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

                callLogManager.deleteRecentCalls(_selectedItems.value.toList()) {
                    Log.d("PhoneScreenViewModel", "Successfully deleted selected calls")
                    _uiState.update { it.copy(isLoading = false) }

                    clearSelection()

                }

            } catch (e: Exception) {
                Log.e("PhoneScreenViewModel", "Error deleting all calls", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Load số lượng SIM từ thiết bị
     */
    private fun loadSimCount() {
        viewModelScope.launch {
            try {
                val activeSimCount = context.getSimInfo().size
                _uiState.update { it.copy(simCount = activeSimCount) }
            } catch (e: Exception) {
                _uiState.update { it.copy(simCount = 0) }
            }
        }
    }
}
