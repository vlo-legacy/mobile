package com.f19.home_container.ui.viewmodel

import com.f19.home_container.ui.state.HomeContainerState
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.foregroundStartService
import com.f19.call.extensions.isDefaultCallScreening
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.domain.usecase.user.impl.CheckTokenUseCase
import com.f19.domain.usecase.user.impl.NotificationUseCase
import com.f19.home_container.ui.event.UIEvent
import com.f19.local.key.AppKey
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.AppConfig
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.CheckTokenParam
import com.f19.model.response.FCMParam
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeContainerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase,
    private val userSettingRepository: UserSettingLocalRepository,
    private val checkTokenUseCase: CheckTokenUseCase,
    private val notificationUseCase: NotificationUseCase,
) : ViewModel(), DefaultLifecycleObserver {

    private val _uiState = MutableStateFlow(HomeContainerState())
    val state = _uiState.asStateFlow()

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    // chỉ để emit các side‐effect (request permission / open settings)
    private val _uiEvent = Channel<UIEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    private val _contact = MutableStateFlow("")
    val contact = _contact.asStateFlow()

    init {
//        EventBus.getDefault().post(Events.InitCallLogIfPermissionGranted)

        isDefaultCallScreening()

        viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }

//        startBackgroundSpamImport()

        initNotification()
    }

    fun setContact(contact: String){
        _contact.value = contact
    }

    fun isDefaultCallScreening() {
        _uiState.update { it.copy(isDefaultCallScreening = context.isDefaultCallScreening()) }
    }

    private fun startBackgroundSpamImport() {
        val currentTime = System.currentTimeMillis()
        val lastImportTime = context.baseConfig.lastImportTime
        val twentyFourHoursInMillis = 24 * 60 * 60 * 1000L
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

        var isAuthenticated = false

        result.onSuccess {
            isAuthenticated = true
        }.onError { throwable ->
            isAuthenticated = false
        }

        return isAuthenticated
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

    fun triggerRequestPermission(mandatoryOnly: Boolean = false) = viewModelScope.launch {
        _uiEvent.send(if (mandatoryOnly) UIEvent.RequestMandatoryPermissions else UIEvent.RequestPermissions)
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

    fun triggerOpenSetting() = viewModelScope.launch {
        _uiEvent.send(UIEvent.OpenSettings)
    }

    private fun initNotification() {
        viewModelScope.launch {
            try {
                // Only run once per install
                val prefs = context.getSharedPreferences(AppKey.Key, Context.MODE_PRIVATE)
                val alreadyInitialized = prefs.getBoolean(AppKey.NOTIFICATION_FCM, false)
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

                result
                    .onSuccess { response ->
                        Log.d("HomeContainerViewModel", "Notification API call successful: ${response}")
                        // Mark as initialized so we won't call it again until app reinstall
                        prefs.edit { putBoolean(AppKey.NOTIFICATION_FCM, true) }
                    }
                    .onError { throwable ->
                        Log.e("HomeContainerViewModel", "Notification API call failed: ${throwable.message}")
                    }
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
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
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