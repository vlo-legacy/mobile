package com.f19.filtered_call_list.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.hasPhonePermissions
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.extensions.getSimInfo
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.extensions.toDayCode
import com.f19.call.helpers.CallLogManager
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.common.utils.formatPhoneToE164
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.domain.usecase.search.impl.GetProfilesBasicInfoUseCase
import com.f19.filtered_call_list.ui.state.FilteredCallListState
import com.f19.local.model.ProfileEntity
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.viewmodel.PhoneScreenProfileHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class FilteredCallListViewModel @Inject constructor(
    private val callLogLocalRepository: CallLogLocalRepository,
    private val profileLocalRepository: ProfileLocalRepository,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val getProfilesBasicInfoUseCase: GetProfilesBasicInfoUseCase,
    private val getBlockedCountriesUseCase: GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase,
    private val apiPhoneCacheLocalRepository: ApiPhoneCacheLocalRepository,
    private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow(FilteredCallListState())
    val state: StateFlow<FilteredCallListState> = _state.asStateFlow()

    private val callLogManager = CallLogManager(context, callLogLocalRepository)
    private val blockedContactManager = BlockedContactManager(context, getBlockedContactsUseCase,getBlockedCountriesUseCase,getBlockedSerialPhoneNumbersUseCase)

    // Profile Helper để quản lý API calls với database integration
    private val profileHelper = PhoneScreenProfileHelper(
        context,
        coroutineScope = viewModelScope,
        profileRepository = profileLocalRepository,
        getProfilesBasicInfoUseCase = getProfilesBasicInfoUseCase,
        apiPhoneCacheLocalRepository=apiPhoneCacheLocalRepository
    )

    init {
        loadAllContacts()
        loadSimAccounts()
        // Khởi tạo CallLogManager nếu có quyền
        if (hasPhonePermissions()) {
            initCallLog()
        }

        // Setup observer cho profile API results
        setupProfileApiObserver()

        // Setup observer cho profile database để đồng bộ data
        observeProfileDatabase()
    }

    fun hasPhonePermissions(): Boolean {
        return context.hasPhonePermissions()
    }

    private fun loadSimAccounts() {
        viewModelScope.launch {
            try {
                val simAccounts = context.getSimInfo().sortedBy { it.id }
                _state.update { it.copy(simAccounts = simAccounts) }
            } catch (e: Exception) {
                Log.e("FilteredCallListViewModel", "Error loading SIM accounts", e)
            }
        }
    }

    /**
     * Khởi tạo call log khi có đủ quyền
     * Có thể gọi từ bên ngoài khi người dùng cấp quyền
     */
    fun initCallLogIfPermissionGranted() {
        Log.d("FilteredCallListViewModel", "initCallLogIfPermissionGranted called")
        Log.d("FilteredCallListViewModel", "hasPhonePermissions: ${hasPhonePermissions()}")
        if (hasPhonePermissions()) {
            Log.d("FilteredCallListViewModel", "Calling initCallLog()")
            initCallLog()
        } else {
            Log.d("FilteredCallListViewModel", "No phone permissions, skipping initCallLog")
        }
    }

    fun setUpPage(page: String) {
        _state.update { it.copy(page = page) }
        // Sử dụng CallLogManager để lấy dữ liệu đã được lọc
        loadFilteredCallLogs(page)
    }

    /**
     * Khởi tạo CallLogManager
     */
    fun initCallLog() {
        callLogManager.initCallLog(_state.value.allRecentCalls, viewModelScope)
    }

    /**
     * Load dữ liệu cuộc gọi đã được lọc theo page
     */
    private fun loadFilteredCallLogs(page: String) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                // Sử dụng CallLogManager để lấy dữ liệu đã được lọc
                val filteredRecentCalls = callLogManager.getRecentCallsFromDatabaseByPage(page)
//                val filteredCalls = convertRecentCallsToCallLogItems(filteredRecentCalls)
                val recentCalls = filteredRecentCalls.filterIsInstance<RecentCall>()
                _state.update {
                    it.copy(
                        allLogs = filteredRecentCalls,
                        allRecentCalls = recentCalls,
                        isLoading = false
                    )
                }

                // Sau khi call logs đã load, trigger merge với profile data
                viewModelScope.launch {
                    try {
                        val profiles = profileLocalRepository.getAllProfiles().first()
                        if (profiles.isNotEmpty() && filteredRecentCalls.isNotEmpty()) {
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

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message,
                        isLoading = false
                    )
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

//    private fun convertRecentCallsToCallLogItems(recentCalls: List<RecentCall>): List<CallLogItem> {
//        if (recentCalls.isEmpty()) return emptyList()
//
//        val result = mutableListOf<CallLogItem>()
//
//        // Nhóm cuộc gọi theo ngày
//        val groupedByDay = recentCalls.groupBy { it.startTS.toDayCode() }
//
//        groupedByDay.forEach { (dayCode, calls) ->
//            // Thêm date header
//            result.add(CallLogItem.Date(calls.first().startTS, dayCode))
//
//            // Thêm các cuộc gọi trong ngày (đã được nhóm theo phone number)
//            calls.forEach { recentCall ->
//                result.add(recentCall)
//            }
//        }
//
//        return result
//    }


    /**
     * Refresh dữ liệu cuộc gọi từ CallLogManager
     */
    fun refreshCallLogData() {
        viewModelScope.launch {
            try {
                // Sử dụng CallLogManager để refresh dữ liệu
                callLogManager.refreshCallLog(true, _state.value.allRecentCalls, viewModelScope)

                // Đợi một chút để CallLogManager hoàn thành việc refresh
                delay(1000)

                // Sau đó load lại dữ liệu đã được lọc
                val currentPage = _state.value.page
                if (currentPage.isNotEmpty()) {
                    loadFilteredCallLogs(currentPage)
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message,
                        isLoading = false
                    )
                }
            }
        }
    }

    // Selection mode methods
    fun toggleSelect(item: RecentCall) {
        val currentState = _state.value
        val currentSelected = currentState.selectedItems.toMutableSet()

        if (currentSelected.contains(item)) {
            currentSelected.remove(item)
        } else {
            currentSelected.add(item)
        }

        _state.update {
            it.copy(
                selectedItems = currentSelected,
                selectionMode = currentSelected.isNotEmpty()
            )
        }
    }

    fun clearSelection() {
        _state.update {
            it.copy(
                selectedItems = emptySet(),
                selectionMode = false
            )
        }
    }

    fun selectAllOrClear() {
        val currentState = _state.value
        val currentLogs = currentState.allLogs.filterIsInstance<RecentCall>()
        val currentSelected = currentState.selectedItems

        if (currentSelected.size == currentLogs.size && currentLogs.isNotEmpty()) {
            // Nếu đã chọn tất cả thì bỏ chọn tất cả
            clearSelection()
        } else {
            // Nếu chưa chọn tất cả thì chọn tất cả
            _state.update {
                it.copy(
                    selectedItems = currentLogs.toSet(),
                    selectionMode = true
                )
            }
        }
    }

    fun callHandle(number: String) {
        _state.update {
            it.copy(
                showCallUiHandle = true,
                phoneNumber = number
            )
        }
    }

    fun onCallUiHandleDismiss() {
        _state.update { it.copy(showCallUiHandle = false) }
    }

    fun onSetDefaultSimDismiss() {
        _state.update { it.copy(showSetDefaultSim = false) }
    }

    fun blockSelected() {
        Log.d("FilteredCallListViewModel", "Blocking ${_state.value.selectedItems.size} selected calls")

        val currentPage = _state.value.page
        var completedCount = 0
        val totalCount = _state.value.selectedItems.size

        _state.value.selectedItems.forEach { recentCall ->
            blockedContactManager.createBlockedContactFromPhone(
                phone = context.formatPhoneToE164(recentCall.phoneNumber),
                name = recentCall.name.ifEmpty { recentCall.phoneNumber },
                coroutineScope = viewModelScope,
                onLoading = {
                    _state.update { it.copy(isLoading = true) }
                },
                onSuccess = {
                    completedCount++
                    if (completedCount == totalCount) {
                        _state.update { it.copy(isLoading = false) }
                        clearSelection()
                        // Reload dữ liệu sau khi block thành công
                        loadFilteredCallLogs(currentPage)
                    }
                },
                onError = { e ->
                    Log.e("FilteredCallListViewModel", "Error blocking contact ${recentCall.phoneNumber}: ${e.toString()}")
                    completedCount++
                    if (completedCount == totalCount) {
                        _state.update { it.copy(isLoading = false) }
                        clearSelection()
                        // Reload dữ liệu sau khi block thành công
                        loadFilteredCallLogs(currentPage)
                    }
                }
            )
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            try {
                Log.d("FilteredCallListViewModel", "Deleting ${_state.value.selectedItems.size} selected calls")

                callLogManager.deleteRecentCalls(_state.value.selectedItems.toList()) {
                    Log.d("PhoneScreenViewModel", "Successfully deleted selected calls")
                    _state.update { it.copy(isLoading = false) }

                    clearSelection()
                    loadFilteredCallLogs(_state.value.page)
                }

            } catch (e: Exception) {
                Log.e("FilteredCallListViewModel", "Error deleting selected calls", e)
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun deleteAllCalls() {
        viewModelScope.launch {
            try {
                Log.d("FilteredCallListViewModel", "Deleting all calls for page: ${_state.value.page}")

                _state.update { it.copy(isLoading = true) }

                val currentPage = _state.value.page

                // Sử dụng CallLogManager để xóa tất cả cuộc gọi theo page
                callLogManager.deleteAllCallsByPage(_state.value.page) {
                    Log.d("FilteredCallListViewModel", "Successfully deleted all calls for page: ${_state.value.page}")
                    _state.update { it.copy(isLoading = false) }

                    // Force refresh dữ liệu sau khi xóa thành công
                    forceRefreshFilteredCallLogs(currentPage)
                }

            } catch (e: Exception) {
                Log.e("FilteredCallListViewModel", "Error deleting all calls", e)
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun showDefaultSimSelection() {
        _state.update {
            it.copy(
                showSetDefaultSim = true,
            )
        }
    }

    // Dial Pad functions
    fun updateSearchPhoneNumber(newNumber: String) {
        _state.update { it.copy(searchPhoneNumber = newNumber) }
        // Tìm kiếm contact khi số điện thoại thay đổi
        searchContacts(newNumber)
    }

    fun clearSearchPhoneNumber() {
        _state.update { it.copy(searchPhoneNumber = "") }
        searchContacts("")
    }

    fun onDialPadCall() {
        val phoneNumber = _state.value.searchPhoneNumber
        if (phoneNumber.isNotEmpty()) {
            callHandle(phoneNumber)
        }
    }

    fun searchContacts(query: String) {
        val cleanedQuery = query.replace(" ", "")
        val matches = if (cleanedQuery.isBlank()) {
            emptyList()
        } else {
            _state.value.allContacts.filter { contact ->
                contact.phoneNumbers.any { phone ->
                    phone.value.contains(cleanedQuery)
                }
            }
        }
        _state.update { it.copy(matchingContacts = matches) }
    }

    fun loadAllContacts() {
        val privateCursor =
            context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            val allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }

            _state.update { it.copy(allContacts = allContacts) }

        }
    }

    /**
     * Xử lý khi call log item được hiển thị - trigger profile loading
     */
    fun onCallLogItemVisible(phoneNumber: String) {
        // Sử dụng ProfileHelper để load profile data từ server
        profileHelper.addPhoneNumberToQueue(phoneNumber)
    }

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

    private fun updateProfileLoadingState(phoneNumber: String, state: ProfileLoadingState) {
        _state.update { currentState ->
            val updatedStates = currentState.profileLoadingStates.toMutableMap()
            updatedStates[phoneNumber] = state
            currentState.copy(profileLoadingStates = updatedStates)
        }
    }

    /**
     * Merge profile data với call logs để cập nhật thông tin hiển thị
     */
    private fun mergeProfileDataWithCallLogs(profiles: List<ProfileEntity>) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val currentAllLogs = _state.value.allLogs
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
                                    profileData: ProfileEntity,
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
                    _state.update { currentState ->
                        val updatedRecentCalls = updatedAllLogs.filterIsInstance<RecentCall>()
                        currentState.copy(
                            allLogs = updatedAllLogs,
                            allRecentCalls = updatedRecentCalls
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
     * Observe profile database để đồng bộ data
     */
    private fun observeProfileDatabase() {
        viewModelScope.launch {
            profileLocalRepository.getAllProfiles().collect { profiles ->
                Log.d("ProfileDB", "Profile database changed: ${profiles.size} profiles")

                // Chỉ merge nếu đã có call logs để tránh merge với empty list
                val currentAllLogs = _state.value.allLogs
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
     * Force refresh dữ liệu từ database cho filtered call logs
     */
    private fun forceRefreshFilteredCallLogs(page: String) {
        viewModelScope.launch {
            try {
                Log.d("FilteredCallListViewModel", "Force refreshing filtered call logs for page: $page")

                // Thêm delay nhỏ để đảm bảo database transaction hoàn thành
                delay(200)

                // Load lại dữ liệu từ database
                loadFilteredCallLogs(page)

            } catch (e: Exception) {
                Log.e("FilteredCallListViewModel", "Error force refreshing filtered call logs", e)

                // Retry sau 1 giây nếu có lỗi
                delay(1000)
                Log.d("FilteredCallListViewModel", "Retrying force refresh after error")
                forceRefreshFilteredCallLogs(page)
            }
        }
    }
} 