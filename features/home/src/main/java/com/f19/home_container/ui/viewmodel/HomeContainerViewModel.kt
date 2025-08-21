package com.f19.home_container.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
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
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.foregroundStartService
import com.f19.call.handler.ImportSpamForegroundService
import com.f19.common.utils.HashUtils
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.domain.usecase.user.NotificationUseCase
import com.f19.local.model.BlockContactEntity
import com.f19.local.repository.BlockContactRepository
import com.f19.model.response.FCMParam
import com.f19.phone.ui.state.PhoneScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

@HiltViewModel
class HomeContainerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase,
    private val getServerPublicKeyUseCase:GetServerPublicKeyUseCase,
    private val blockContactRepository: BlockContactRepository,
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

    init {
        viewModelScope.launch {
//            addTestPhone()
//            getTestPhone()
        }

        viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }

        startBackgroundSpamImport()

        initNotification()
    }

    private fun startBackgroundSpamImport() {
        val currentTime = System.currentTimeMillis()
        val lastImportTime = context.baseConfig.lastImportTime
        val twentyFourHoursInMillis = 24 * 60 * 60 * 1000L // 24 giờ tính bằng milliseconds

        // Kiểm tra xem đã qua 24h kể từ lần import cuối cùng chưa
        if (currentTime - lastImportTime >= twentyFourHoursInMillis) {
            context.foregroundStartService("Start")
            context.baseConfig.lastImportTime = currentTime
        }
    }

    private fun createCheckTokenParam(): CheckTokenParam {
        return CheckTokenParam(
            actionType = 1,
            appVersion = getAppVersion(),
            deviceModel = Build.MODEL,
            osName = "Android",
            osVersion = Build.VERSION.RELEASE,
            language = null,
            timezone = null,
            networkType = null,
            carrier = null
        )
    }

    private fun getAppVersion(): String {
        return try {
            val packageManager = context.packageManager
            val packageName = context.packageName
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
            } else {
                packageManager.getPackageInfo(packageName, 0)
            }
            packageInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    private suspend fun checkAuthenticationStatus(): Boolean {
        return try {
            // Kiểm tra xem có token không
            val userSetting = userSettingRepository.getUserSetting().firstOrNull()
            val sessionToken = userSetting?.sessionToken

            if (sessionToken.isNullOrEmpty()) {
                Log.d("HomeContainerViewModel", "No session token found")
                return false
            }

            // Validate token bằng API checkToken
            val checkTokenParam = createCheckTokenParam()
            val result = checkTokenUseCase.execute(checkTokenParam)

            result.fold(
                onSuccess = { response ->
                    Log.d("HomeContainerViewModel", "Token validation successful")
                    true
                },
                onFailure = { throwable ->
                    Log.e("HomeContainerViewModel", "Token validation failed: ${throwable.message}")
                    // Nếu token invalid, clear nó và clear cache
                    if (throwable.message?.contains("401") == true) {
                        clearInvalidToken()
//                        clearSpamListCache()
                    }
                    false
                }
            )
        } catch (e: Exception) {
            Log.e("HomeContainerViewModel", "Error checking authentication status", e)
            false
        }
    }

    private fun clearInvalidToken() {
        viewModelScope.launch {
            try {
                userSettingRepository.clearSessionToken()
                Log.d("HomeContainerViewModel", "Cleared invalid token")
            } catch (e: Exception) {
                Log.e("HomeContainerViewModel", "Error clearing invalid token", e)
            }
        }
    }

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
                // Only run once per install
                val prefs = context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
                val alreadyInitialized = prefs.getBoolean("notification_initialized", false)
                if (alreadyInitialized) {
                    Log.d("HomeContainerViewModel", "Notification already initialized, skipping")
                    return@launch
                }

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
                        // Mark as initialized so we won't call it again until app reinstall
                        prefs.edit().putBoolean("notification_initialized", true).apply()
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