package com.f19.truecaller.viewmodel

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.edit
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.user.impl.CheckTokenUseCase
import com.f19.local.key.AppKey
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.AppConfig
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.CheckTokenParam
import com.f19.network.api.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val checkTokenUseCase: CheckTokenUseCase,
    private val getConfigUseCase: GetConfigUseCase,
    private val userSettingRepository: UserSettingLocalRepository,
    @ApplicationContext private val context: Context
) : ViewModel(), DefaultLifecycleObserver {

    val tokenExpiredFlow = SessionManager.tokenExpiredFlow

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    private var loadConfigJob: Job? = null

    // Enum để quản lý trạng thái xác thực
    enum class AuthState {
        AUTHENTICATED,  // Có token local -> vào Home ngay
        UNAUTHENTICATED // Không có token -> vào Auth
    }

    private val _pendingIntent = MutableStateFlow<Intent?>(null)
    val pendingIntent: StateFlow<Intent?> = _pendingIntent.asStateFlow()

    private val _contactFromOtherApp = MutableStateFlow("")
    val contactFromOtherApp = _contactFromOtherApp.asStateFlow()

    private val _authState = MutableStateFlow<AuthState?>(null)
    val authState: StateFlow<AuthState?> = _authState

    // Giữ lại hasToken cho tương thích ngược
    private val _hasToken = MutableStateFlow(false)
    val hasToken: StateFlow<Boolean> = _hasToken

    // Thêm flow để notify khi cần force logout (401)
    private val _shouldLogout = MutableStateFlow(false)
    val shouldLogout: StateFlow<Boolean> = _shouldLogout

    init {
        loadConfig()
        checkInitialAuthState()
    }
    fun setPendingIntent(intent: Intent?) {
        _pendingIntent.value = intent
    }
    fun setContactFromOtherApp(number: String) {
        _contactFromOtherApp.value = number
    }

    private fun loadConfig() {
        loadConfigJob?.cancel()
        loadConfigJob = viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }
    }

    private fun checkInitialAuthState() {
        viewModelScope.launch {
            // Kiểm tra token local ngay lập tức
            val userSetting = try {
                userSettingRepository.getUserSetting().firstOrNull()
            } catch (e: Exception) {
                null
            }

            val sessionToken = userSetting?.sessionToken
            _hasToken.value = !sessionToken.isNullOrEmpty()

            if (sessionToken.isNullOrEmpty()) {
                // Không có token -> vào Auth
                _authState.value = AuthState.UNAUTHENTICATED
            } else {
                // Có token -> vào Home ngay, validate token ở background
                _authState.value = AuthState.AUTHENTICATED
                validateTokenInBackground()
            }
        }
    }

    private fun validateTokenInBackground() {
        viewModelScope.launch {
                val checkTokenParam = createCheckTokenParam()
                val result = checkTokenUseCase.execute(checkTokenParam)

                result
                    .onSuccess {
                    }
                    .onError {
                        if (it.error?.statusCode == 401) {
                            forceLogout()
                        }
                    }
        }
    }

    fun forceLogout() {
        viewModelScope.launch {
            try {
                userSettingRepository.clearSessionToken()
                _hasToken.value = false
                _authState.value = AuthState.UNAUTHENTICATED
                _shouldLogout.value = true
                clearCache()
            } catch (e: Exception) {
                // Log error
            }
        }
    }
    private suspend fun clearCache(){
        context.blockBySerialDB.deleteAll()
        context.blockByCountryDB.deleteAll()
        context.contactVloBlockDB.deleteAll()
        context.baseConfig.isBlockForeignNumbersVlo=false
        context.baseConfig.isBlockUnknownNumbersVlo=false
        context.baseConfig.blockStatusVlo=null
        val prefs = context.getSharedPreferences(AppKey.Key, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(AppKey.NOTIFICATION_FCM, false) }
    }

    // Method để reset logout flag sau khi đã navigate
    fun onLogoutHandled() {
        _shouldLogout.value = false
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

    // Method để retry validation (có thể gọi từ UI nếu cần)
    fun retryTokenValidation() {
        if (_authState.value == AuthState.AUTHENTICATED) {
            validateTokenInBackground()
        }
    }

    override fun onPause(owner: LifecycleOwner) {
        loadConfigJob?.cancel()
        super.onPause(owner)
    }
}