package com.f19.home_container.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.db_auto.manager.SpamImportManager
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.domain.usecase.user.CheckTokenUseCase
import com.f19.home_container.ui.event.UIEvent
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.AppConfig
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.CheckTokenParam
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Base64
import android.os.Build
import com.f19.call.db_auto.scheduler.SpamSyncScheduler
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.foregroundStartService
import com.f19.call.extensions.phoneNumberStandardization
import com.f19.call.handler.ImportSpamForegroundService
import com.f19.call.helpers.SpamHelper
import com.f19.common.utils.HashUtils
import com.f19.domain.usecase.user.NotificationUseCase
import com.f19.local.model.BlockContactEntity
import com.f19.model.BlockContact
import com.f19.phone.ui.state.PhoneScreenState
//import com.f19.scheduler.SpamSyncScheduler
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.model.response.FCMParam
import com.f19.model.response.FCMResponse
import java.util.UUID

@HiltViewModel
class HomeContainerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase,
    private val getGetServerPublicKeyUseCase: GetServerPublicKeyUseCase,
    private val getSpamListUseCase: GetSpamListUseCase,
    private val userSettingRepository: UserSettingLocalRepository,
    private val checkTokenUseCase: CheckTokenUseCase,
    private val notificationUseCase: NotificationUseCase
) : ViewModel(), DefaultLifecycleObserver {

    private val _uiState = MutableStateFlow(PhoneScreenState())
    val state = _uiState.asStateFlow()

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    // chỉ để emit các side‐effect (request permission / open settings)
    private val _uiEvent = Channel<UIEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    // SharedPreferences cho spam list cache
//    private val spamPrefs: SharedPreferences by lazy {
//        context.getSharedPreferences("spam_list_cache", Context.MODE_PRIVATE)
//    }

    // Cache constants
//    private companion object {
//        const val PREF_SPAM_LIST_LAST_FETCHED = "spam_list_last_fetched"
//        const val PREF_SPAM_LIST_CACHED = "spam_list_cached"
//        const val CACHE_DURATION_MS = 24 * 60 * 60 * 1000L // 24 giờ
//    }

    // Enum để quản lý trạng thái spam loading
    private enum class SpamLoadingState {
        IDLE,           // Chưa bắt đầu
        LOADING,        // Đang tải
        SUCCESS,        // Thành công
        FAILED,         // Thất bại
        RETRY_NEEDED,   // Cần retry (key invalid)
        CACHED          // Đã có cache, không cần lấy
    }

    private val _spamLoadingState = MutableStateFlow(SpamLoadingState.IDLE)
    private var keyRetryCount = 0
    private val maxRetryCount = 2

    init {
        viewModelScope.launch {
            addTestPhone()
        }

        viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }

        // Chỉ init spam list nếu đã authenticated và chưa có cache
        checkAuthenticationAndInitSpamList()
        
        // Call notification API with device information
        initNotification()
    }
    
    /**
     * Bắt đầu import spam trong background
     */
    private fun startBackgroundSpamImport() {

        context.foregroundStartService("Start")

//        viewModelScope.launch {
//            try {
//                Log.d("HomeContainerViewModel", "Starting background spam import...")
//
//                // Kiểm tra xem có đang import không hoặc cần resume không
//                val isCurrentlyImporting = spamImportManager.isCurrentlyImporting()
//                val shouldResume = spamImportManager.shouldResumeImport()
//
//                if (!isCurrentlyImporting && shouldResume) {
//                    // Resume import đã bị dừng
//                    spamImportManager.startImport()
//                    Log.d("HomeContainerViewModel", "Background spam import resumed successfully")
//                } else {
//                    spamImportManager.forceStartImport()
//                }
//
//                // Observe progress để log
//                spamImportManager.getProgressStateFlow().collect { progress ->
//                    if (progress.isImporting) {
//                        Log.d("HomeContainerViewModel", "Spam import progress: ${progress.progressPercentage}% - ${progress.importedRecords}/${progress.totalRecords} records")
//                    } else if (progress.progressPercentage >= 100) {
//                        Log.d("HomeContainerViewModel", "Spam import completed successfully!")
//                    }
//                }
//
//            } catch (e: Exception) {
//                Log.e("HomeContainerViewModel", "Error starting background spam import", e)
//            }
//        }
    }

    /**
     * Force start import (cho admin/debug)
     */
//    fun forceStartSpamImport() {
//        viewModelScope.launch {
//            try {
//                Log.d("HomeContainerViewModel", "Force starting spam import...")
//                spamImportManager.forceStartImport()
//            } catch (e: Exception) {
//                Log.e("HomeContainerViewModel", "Error force starting spam import", e)
//            }
//        }
//    }
    
    /**
     * Stop import (cho admin/debug)
     */
    fun stopSpamImport() {
        viewModelScope.launch {
            try {
                Log.d("HomeContainerViewModel", "Stopping spam import...")
                spamImportManager.stopImport()
            } catch (e: Exception) {
                Log.e("HomeContainerViewModel", "Error stopping spam import", e)
            }
        }
    }
    
    /**
     * Lấy trạng thái import hiện tại
     */
    fun getSpamImportStatus() = spamImportManager.getImportStatus()
    
    /**
     * Kiểm tra có đang import không
     */
    fun isSpamImporting() = spamImportManager.isCurrentlyImporting()

    private suspend fun addTestPhone(){
        try {
            val hashKey = "KeyStoreCrypto.unwrapHashKey(context)"
            val hashphone =HashUtils.generateXXHash64("84946177238", hashKey)

            withContext(Dispatchers.IO) {

                val testPhoneList = listOf(BlockContactEntity(phone = hashphone.toString(),name="test Spam",spamType="WARNING",countryCode="VN"))

                context.blockContactDB.insertAll(testPhoneList)
            }
        } catch (e: Exception) {
            Log.e("SpamList", "Error parsing spam list", e)
            throw e
        }
    }

//    private fun checkAuthenticationAndInitSpamList() {
//        viewModelScope.launch {
//            val isAuthenticated = checkAuthenticationStatus()
//            if (isAuthenticated) {
//                if (shouldRefreshSpamList()) {
//                    Log.d("HomeContainerViewModel", "Need to fetch spam list")
//                    initSpamList()
//                } else {
//                    Log.d("HomeContainerViewModel", "Spam list already cached, skipping")
//                    _spamLoadingState.value = SpamLoadingState.CACHED
//                }
//            } else {
//                Log.d("HomeContainerViewModel", "User not authenticated, skipping spam list initialization")
//                // Clear cache khi không authenticated
//                clearSpamListCache()
//            }
//        }
//    }

    // Kiểm tra có nên refresh spam list không
//    private fun shouldRefreshSpamList(): Boolean {
//        val isCached = spamPrefs.getBoolean(PREF_SPAM_LIST_CACHED, false)
//        val lastFetched = spamPrefs.getLong(PREF_SPAM_LIST_LAST_FETCHED, 0)
//        val currentTime = System.currentTimeMillis()
//
//        return when {
//            !isCached -> {
//                Log.d("HomeContainerViewModel", "Spam list not cached yet")
//                true
//            }
//            (currentTime - lastFetched) > CACHE_DURATION_MS -> {
//                Log.d("HomeContainerViewModel", "Spam list cache expired")
//                true
//            }
//            else -> {
//                Log.d("HomeContainerViewModel", "Spam list cache still valid")
//                false
//            }
//        }
//    }

//    // Đánh dấu spam list đã được cache
//    private fun markSpamListCached() {
//        spamPrefs.edit()
//            .putBoolean(PREF_SPAM_LIST_CACHED, true)
//            .putLong(PREF_SPAM_LIST_LAST_FETCHED, System.currentTimeMillis())
//            .apply()
//        Log.d("HomeContainerViewModel", "Marked spam list as cached")
//    }
//
//    // Xóa cache spam list
//    private fun clearSpamListCache() {
//        spamPrefs.edit()
//            .remove(PREF_SPAM_LIST_CACHED)
//            .remove(PREF_SPAM_LIST_LAST_FETCHED)
//            .apply()
//        Log.d("HomeContainerViewModel", "Cleared spam list cache")
//    }
//
//    private suspend fun checkAuthenticationStatus(): Boolean {
//        return try {
//            // Kiểm tra xem có token không
//            val userSetting = userSettingRepository.getUserSetting().firstOrNull()
//            val sessionToken = userSetting?.sessionToken
//
//            if (sessionToken.isNullOrEmpty()) {
//                Log.d("HomeContainerViewModel", "No session token found")
//                return false
//            }
//
//            // Validate token bằng API checkToken
//            val checkTokenParam = createCheckTokenParam()
//            val result = checkTokenUseCase.execute(checkTokenParam)
//
//            result.fold(
//                onSuccess = { response ->
//                    Log.d("HomeContainerViewModel", "Token validation successful")
//                    true
//                },
//                onFailure = { throwable ->
//                    Log.e("HomeContainerViewModel", "Token validation failed: ${throwable.message}")
//                    // Nếu token invalid, clear nó và clear cache
//                    if (throwable.message?.contains("401") == true) {
//                        clearInvalidToken()
//                        clearSpamListCache()
//                    }
//                    false
//                }
//            )
//        } catch (e: Exception) {
//            Log.e("HomeContainerViewModel", "Error checking authentication status", e)
//            false
//        }
//    }
//
//    private fun createCheckTokenParam(): CheckTokenParam {
//        return CheckTokenParam(
//            actionType = 1,
//            appVersion = getAppVersion(),
//            deviceModel = Build.MODEL,
//            osName = "Android",
//            osVersion = Build.VERSION.RELEASE,
//            language = null,
//            timezone = null,
//            networkType = null,
//            carrier = null
//        )
//    }
//
//    private fun getAppVersion(): String {
//        return try {
//            val packageManager = context.packageManager
//            val packageName = context.packageName
//            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                packageManager.getPackageInfo(packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
//            } else {
//                packageManager.getPackageInfo(packageName, 0)
//            }
//            packageInfo.versionName ?: "1.0.0"
//        } catch (e: Exception) {
//            "1.0.0"
//        }
//    }
//
//    private fun clearInvalidToken() {
//        viewModelScope.launch {
//            try {
//                userSettingRepository.clearUserSetting()
//                Log.d("HomeContainerViewModel", "Cleared invalid token")
//            } catch (e: Exception) {
//                Log.e("HomeContainerViewModel", "Error clearing invalid token", e)
//            }
//        }
//    }
//
//    fun initSpamList() {
//        // Kiểm tra nếu đang loading hoặc đã thành công thì không làm gì
//        if (_spamLoadingState.value == SpamLoadingState.LOADING ||
//            _spamLoadingState.value == SpamLoadingState.SUCCESS) {
//            return
//        }
//
//        _spamLoadingState.value = SpamLoadingState.LOADING
//
//        viewModelScope.launch {
//            try {
//
//                // Kiểm tra authentication trước khi tiếp tục
//                if (!checkAuthenticationStatus()) {
//                    Log.d("HomeContainerViewModel", "User not authenticated, aborting spam list initialization")
//                    _spamLoadingState.value = SpamLoadingState.FAILED
//                    return@launch
//                }
//
//                // Thử unwrap key đã lưu
//                val aesKeyByte = KeyStoreCrypto.unwrapDH_AESKey(context)
//                val aesKeyBase64 = Base64.encodeToString(aesKeyByte, Base64.NO_WRAP)
//                getSpamList(aesKeyBase64)
//            } catch (e: Exception) {
//                Log.e("KeyCheck", "Key unwrap failed", e)
//
//                // Nếu chưa retry quá giới hạn thì thử lấy key mới
//                if (keyRetryCount < maxRetryCount) {
//                    keyRetryCount++
//                    _spamLoadingState.value = SpamLoadingState.RETRY_NEEDED
//                    getKey()
//                } else {
//                    Log.e("SpamManager", "Max retry attempts reached, aborting spam list initialization")
//                    _spamLoadingState.value = SpamLoadingState.FAILED
//                }
//            }
//        }
//    }
//
//    private fun getKey() {
//        if (_spamLoadingState.value == SpamLoadingState.LOADING) return
//
//        _spamLoadingState.value = SpamLoadingState.LOADING
//
//        val keyLocalGen = DHKeyExchangeUtils.generateKeyPair()
//        val request = GetServerPublicKeyRequest(
//            appVersion   = "1.0.0",
//            platform     = "ANDROID",
//            clientPublicKey = keyLocalGen.publicKeyBase64.toString()
//        )
//
//        viewModelScope.launch {
//            getGetServerPublicKeyUseCase.execute(request)
//                .onSuccess { response ->
//                    try {
//                        val serverPublicKey = DHKeyExchangeUtils.base64ToBigInteger(response.data.serverPublicKey)
//                        val sharedSecretBytes = DHKeyExchangeUtils.computeSharedSecret(
//                            keyLocalGen.privateKey, serverPublicKey
//                        )
//                        val aesKey = DHKeyExchangeUtils.generateAESKeyFromSharedSecret(sharedSecretBytes)
//                        val aesKeyBytes = Base64.decode(aesKey, Base64.DEFAULT)
//                        KeyStoreCrypto.wrapAndStoreDH_AESKey(context, aesKeyBytes)
//
//                        Log.d("SpamManager", "Successfully generated and stored new key")
//
//                        // Sau khi lấy thành công key mới, thử lại getSpamList
//                        val aesKeyBase64 = Base64.encodeToString(aesKeyBytes, Base64.NO_WRAP)
//                        getSpamList(aesKeyBase64)
//                    } catch (e: Exception) {
//                        Log.e("KeyGeneration", "Error generating new key", e)
//                        _spamLoadingState.value = SpamLoadingState.FAILED
//                    }
//                }
//                .onFailure { ex ->
//                    Log.e("KeyFetch", "Failed to fetch server public key", ex)
//                    _spamLoadingState.value = SpamLoadingState.FAILED
//                }
//        }
//    }
//
//    private fun getSpamList(aesKey: String) {
//        viewModelScope.launch {
//            try {
//                val startTime = System.currentTimeMillis()
//                Log.d("SpamInit", "Start initSpamList at $startTime")
//                _spamLoadingState.value = SpamLoadingState.LOADING
//
//                // Bước 1: Lấy thông tin pagination từ page đầu tiên
//                val paginationInfo = getPaginationInfo()
//                if (paginationInfo == null) {
//                    _spamLoadingState.value = SpamLoadingState.FAILED
//                    return@launch
//                }
//
//                val (totalCount, pageSize, totalPages) = paginationInfo
//                Log.d("SpamList", "Starting pagination: Total=$totalCount, PageSize=$pageSize, TotalPages=$totalPages")
//
//                // Bước 2: Fetch tất cả pages
//                val allSpamData = fetchAllPagesWithProgress(aesKey, totalPages, pageSize)
//                if (allSpamData.isEmpty()) {
//                    _spamLoadingState.value = SpamLoadingState.FAILED
//                    return@launch
//                }
//
//                // Bước 3: Xử lý và lưu data
//                processAndSaveSpamData(aesKey, allSpamData)
//                val endTime = System.currentTimeMillis()
//                val duration = endTime - startTime
//                Log.d("SpamInit", "End initSpamList at $endTime (Duration: ${duration}ms)")
//            } catch (e: Exception) {
//                Log.e("SpamList", "Error in getSpamList", e)
//                _spamLoadingState.value = SpamLoadingState.FAILED
//            }
//        }
//    }
//
//    /**
//     * Lấy thông tin pagination từ page đầu tiên
//     */
//    private suspend fun getPaginationInfo(): Triple<Long, Int, Int>? {
//        return try {
//            val result = getSpamListUseCase.execute(
//                version = "1.0",
//                appVersion = "1.0.0",
//                page = 0,
//                size = 10000
//            )
//
//            result.fold(
//                onSuccess = { response ->
//                    val totalCount = response.data.totalCount
//                    val pageSize = response.data.size.toInt()
//                    val totalPages = response.data.totalPages.toInt()
//
//                    Log.d("SpamList", "Pagination info: Total=$totalCount, PageSize=$pageSize, TotalPages=$totalPages")
//                    Triple(totalCount, pageSize, totalPages)
//                },
//                onFailure = { ex ->
//                    Log.e("SpamList", "Failed to get pagination info", ex)
//                    null
//                }
//            )
//        } catch (e: Exception) {
//            Log.e("SpamList", "Exception getting pagination info", e)
//            null
//        }
//    }
//
//    /**
//     * Fetch tất cả pages với progress tracking
//     */
//    private suspend fun fetchAllPagesWithProgress(aesKey: String, totalPages: Int, pageSize: Int): List<String> {
//        val allDecryptedData = mutableListOf<String>()
//        var currentPage = 0
//        var successCount = 0
//
//        Log.d("SpamList", "Starting to fetch $totalPages pages with pageSize=$pageSize")
//
//        while (currentPage < totalPages) {
//            try {
//                Log.d("SpamList", "Fetching page $currentPage/$totalPages")
//
//                val result = getSpamListUseCase.execute(
//                    version = "1.0",
//                    appVersion = "1.0.0",
//                    page = currentPage,
//                    size = pageSize
//                )
//
//                result.fold(
//                    onSuccess = { response ->
//                        val recordsCount = response.data.data.size
//                        Log.d("SpamList", "Page $currentPage: received $recordsCount records")
//
//                        if (recordsCount > 0) {
//                            // Decrypt data cho page hiện tại
//                            val decryptedData = DHKeyExchangeUtils.decryptWithUserKey(
//                                response.data.data[0].encryptedData, aesKey
//                            )
//                            allDecryptedData.add(decryptedData)
//                            successCount++
//                        }
//
//                        currentPage++
//
//                        // Update progress
//                        val progress = (currentPage.toFloat() / totalPages * 100).toInt()
//                        Log.d("SpamList", "Progress: $progress% ($currentPage/$totalPages)")
//
//                        // Thêm delay nhỏ giữa các request để tránh rate limiting
//                        delay(50)
//                    },
//                    onFailure = { ex ->
//                        Log.e("SpamList", "Failed to fetch page $currentPage", ex)
//
//                        // Retry logic
//                        if (keyRetryCount < maxRetryCount) {
//                            keyRetryCount++
//                            Log.d("SpamList", "Retrying page $currentPage (attempt $keyRetryCount)")
//                            _spamLoadingState.value = SpamLoadingState.RETRY_NEEDED
//                            delay(1000) // Delay trước khi retry
//                        } else {
//                            Log.e("SpamList", "Max retry attempts reached for page $currentPage")
//                            return emptyList()
//                        }
//                    }
//                )
//
//            } catch (e: Exception) {
//                Log.e("SpamList", "Exception on page $currentPage", e)
//                return emptyList()
//            }
//        }
//
//        Log.d("SpamList", "Successfully fetched $successCount pages")
//        return allDecryptedData
//    }
//
//    /**
//     * Xử lý và lưu spam data
//     */
//    private suspend fun processAndSaveSpamData(aesKey: String, allSpamData: List<String>) {
//        try {
//            Log.d("SpamList", "Processing ${allSpamData.size} pages of spam data")
//
//            // Merge tất cả data
//            val mergedData = mergeAllSpamData(allSpamData)
//
//            // Parse và lưu spam list
//            parseAndSaveSpamList(mergedData)
//
//            // Lưu hash key từ page đầu tiên
//            saveHashKey(aesKey)
//
//            // Đánh dấu thành công
//            _spamLoadingState.value = SpamLoadingState.SUCCESS
//            keyRetryCount = 0
//            markSpamListCached()
//
//            Log.d("SpamList", "Successfully processed and saved spam data")
//
//        } catch (e: Exception) {
//            Log.e("SpamList", "Error processing spam data", e)
//            _spamLoadingState.value = SpamLoadingState.FAILED
//        }
//    }
//
//    /**
//     * Merge tất cả spam data từ các pages
//     */
//    private fun mergeAllSpamData(allSpamData: List<String>): String {
//        return try {
//            if (allSpamData.isEmpty()) return ""
//            if (allSpamData.size == 1) return allSpamData[0]
//
//            Log.d("SpamList", "Merging ${allSpamData.size} pages of data")
//
//            val gson = Gson()
//            val listType = object : TypeToken<List<BlockContact>>() {}.type
//            val allContacts = mutableListOf<BlockContact>()
//
//            allSpamData.forEachIndexed { index, jsonData ->
//                try {
//                    val contacts: List<BlockContact> = gson.fromJson(jsonData, listType)
//                    allContacts.addAll(contacts)
//                    Log.d("SpamList", "Page $index: added ${contacts.size} contacts")
//                } catch (e: Exception) {
//                    Log.e("SpamList", "Error parsing page $index", e)
//                }
//            }
//
//            val mergedJson = gson.toJson(allContacts)
//            Log.d("SpamList", "Successfully merged ${allContacts.size} total contacts")
//            mergedJson
//
//        } catch (e: Exception) {
//            Log.e("SpamList", "Error merging all spam data", e)
//            ""
//        }
//    }
//
//    /**
//     * Lưu hash key vào keystore
//     */
//    private suspend fun saveHashKey(aesKey: String) {
//        try {
//            val result = getSpamListUseCase.execute(
//                version = "1.0",
//                appVersion = "1.0.0",
//                page = 0,
//                size = 1
//            )
//
//            result.fold(
//                onSuccess = { response ->
//                    if (response.data.data.size > 1) {
//                        val decryptedHashKey = DHKeyExchangeUtils.decryptWithUserKey(
//                            response.data.data[1].encryptedData, aesKey
//                        )
//                        KeyStoreCrypto.wrapAndStoreHashKey(context, decryptedHashKey)
//                        Log.d("HashKey", "Successfully stored hash key in keystore")
//                    }
//                },
//                onFailure = { ex ->
//                    Log.e("HashKey", "Failed to get hash key", ex)
//                }
//            )
//        } catch (e: Exception) {
//            Log.e("HashKey", "Error saving hash key", e)
//        }
//    }
//
//    fun BlockContact.toEntity() = BlockContactEntity(
//        phone = phone,
//        name = name,
//        spamType = spamType,
//        countryCode = countryCode
//    )
//
//    private suspend fun parseAndSaveSpamList(decrypted: String) {
//        try {
//            val gson = Gson()
//            val listType = object : TypeToken<List<BlockContact>>() {}.type
//            val blockContactList: List<BlockContact> = gson.fromJson(decrypted, listType)
//
//            // Chuyển sang background thread để lưu vào database
//            withContext(Dispatchers.IO) {
//                // map sang entity
//                val blockContactEntities = blockContactList.map { it.toEntity() }
//
//                // lưu vào database
//                context.blockContactDB.insertAll(blockContactEntities)
//            }
//
//            Log.d("SpamList", "Successfully parsed and saved ${blockContactList.size} spam contacts")
//        } catch (e: Exception) {
//            Log.e("SpamList", "Error parsing spam list", e)
//            throw e
//        }
//    }

//    // Public method để manual trigger từ UI nếu cần
//    fun retrySpamListInitialization() {
//        if (_spamLoadingState.value == SpamLoadingState.FAILED) {
//            keyRetryCount = 0
//            _spamLoadingState.value = SpamLoadingState.IDLE
//            initSpamList()
//        }
//    }
//
//    // Public method để force refresh spam list (ignore cache)
//    fun forceRefreshSpamList() {
//        Log.d("HomeContainerViewModel", "Force refreshing spam list")
//        clearSpamListCache()
//        keyRetryCount = 0
//        _spamLoadingState.value = SpamLoadingState.IDLE
//        initSpamList()
//    }
//
//    // Public method để clear cache khi logout
//    fun onLogout() {
//        Log.d("HomeContainerViewModel", "User logged out, clearing spam list cache")
//        clearSpamListCache()
//        _spamLoadingState.value = SpamLoadingState.IDLE
//    }

    fun onAcceptClicked() = viewModelScope.launch {
        _uiEvent.send(UIEvent.RequestPermissions)
    }

    fun onPermissionsResult(allGranted: Boolean, permanentlyDenied: Boolean) =
        viewModelScope.launch {
            if (allGranted) {
                setConfigUseCase.toggleShowPermission(false)
            }
            if (permanentlyDenied) {
                setConfigUseCase.toggleShowPermission(true)
            }
        }

    fun onManageClicked() = viewModelScope.launch {
        _uiEvent.send(UIEvent.OpenSettings)
    }

    private fun initNotification() {
        viewModelScope.launch {
            try {
                // Kiểm tra authentication trước khi gọi notification API
                if (!checkAuthenticationStatus()) {
                    Log.d("HomeContainerViewModel", "User not authenticated, skipping notification initialization")
                    return@launch
                }

                val fcmParam = createFCMParam()
                val result = notificationUseCase.execute(fcmParam)
                
                result.fold(
                    onSuccess = { response ->
                        Log.d("HomeContainerViewModel", "Notification API call successful: ${response.message}")
                    },
                    onFailure = { throwable ->
                        Log.e("HomeContainerViewModel", "Notification API call failed: ${throwable.message}")
                    }
                )
            } catch (e: Exception) {
                Log.e("HomeContainerViewModel", "Error calling notification API", e)
            }
        }
    }

    private fun createFCMParam(): FCMParam {
        return FCMParam(
            deviceId = getDeviceId(),
            deviceName = Build.MODEL,
            osVersion = "Android ${Build.VERSION.RELEASE}",
            sessionId = getSessionId(),
            deviceType = "phone",
            deviceModel = Build.MODEL,
            appVersion = getAppVersion(),
            fcmToken = FIREBASE_TOKEN.ifEmpty { "fcm_token_placeholder" },
            platform = "ANDROID"
        )
    }

    private fun getDeviceId(): String {
        // Generate a unique device ID or use existing one from SharedPreferences
        val prefs = context.getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
        var deviceId = prefs.getString("device_id", null)
        
        if (deviceId == null) {
            deviceId = UUID.randomUUID().toString()
            prefs.edit().putString("device_id", deviceId).apply()
        }
        
        return deviceId
    }

    private fun getSessionId(): String {
        // Generate a session ID for this app session
        val prefs = context.getSharedPreferences("session_prefs", Context.MODE_PRIVATE)
        var sessionId = prefs.getString("session_id", null)
        
        if (sessionId == null) {
            sessionId = "session_${System.currentTimeMillis()}"
            prefs.edit().putString("session_id", sessionId).apply()
        }
        
        return sessionId
    }
}