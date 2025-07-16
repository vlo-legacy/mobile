package com.f19.truecaller.viewmodel

import android.content.Context
import android.os.Build
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.user.CheckTokenUseCase
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.AppConfig
import com.f19.model.response.CheckTokenParam
import com.f19.network.api.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
        CHECKING,       // Đang kiểm tra token
        AUTHENTICATED,  // Token hợp lệ (API trả về 200)
        UNAUTHENTICATED // Không có token hoặc token không hợp lệ (API trả về 401)
    }

    private val _authState = MutableStateFlow(AuthState.CHECKING)
    val authState: StateFlow<AuthState> = _authState

    // Giữ lại hasToken cho tương thích ngược
    private val _hasToken = MutableStateFlow(false)
    val hasToken: StateFlow<Boolean> = _hasToken

    init {
        loadConfig()
        validateTokenWithAPI()
    }

    private fun loadConfig() {
        loadConfigJob?.cancel()
        loadConfigJob = viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }
    }

    private fun validateTokenWithAPI() {
        viewModelScope.launch {
            _authState.value = AuthState.CHECKING

            // Kiểm tra xem có token không
            val userSetting = try {
                userSettingRepository.getUserSetting().firstOrNull()
            } catch (e: Exception) {
                null
            }

            val sessionToken = userSetting?.sessionToken
            _hasToken.value = !sessionToken.isNullOrEmpty()

            if (sessionToken.isNullOrEmpty()) {
                // Không có token -> chuyển đến Auth
                _authState.value = AuthState.UNAUTHENTICATED
                return@launch
            }

            // Có token -> validate bằng API checkToken
            try {
                val checkTokenParam = createCheckTokenParam()
                val result = checkTokenUseCase.execute(checkTokenParam)

                result.fold(
                    onSuccess = { response ->
                        // API thành công -> token hợp lệ -> vào Home
                        _authState.value = AuthState.AUTHENTICATED
                    },
                    onFailure = { throwable ->
                        // Kiểm tra xem có phải lỗi 401 không
                        if (throwable.message?.contains("401") == true) {
                            // Token hết hạn hoặc không hợp lệ -> vào Auth
                            _authState.value = AuthState.UNAUTHENTICATED
                            clearInvalidToken()
                        } else {
                            // Lỗi khác (network, v.v.) -> vẫn cho vào Home để không block user
                            _authState.value = AuthState.AUTHENTICATED
                        }
                    }
                )
            } catch (e: Exception) {
                // Exception -> Có thể là network error -> cho vào Home để không block user
                _authState.value = AuthState.AUTHENTICATED
            }
        }
    }

    private fun createCheckTokenParam(): CheckTokenParam {
        return CheckTokenParam(
            actionType = 1, // Có thể cần adjust value này
            appVersion = getAppVersion(),
            deviceModel = Build.MODEL,
            osName = "Android",
            osVersion = Build.VERSION.RELEASE,
            language = null, // hoặc lấy từ system locale
            timezone = null, // hoặc lấy từ system
            networkType = null, // có thể detect thực tế
            carrier = null // có thể detect thực tế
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

    private fun clearInvalidToken() {
        viewModelScope.launch {
            try {
                userSettingRepository.clearUserSetting()
                _hasToken.value = false
            } catch (e: Exception) {
                // Log error nhưng vẫn tiếp tục
            }
        }
    }

    // Method để retry validation (có thể gọi từ UI nếu cần)
    fun retryTokenValidation() {
        validateTokenWithAPI()
    }

    override fun onPause(owner: LifecycleOwner) {
        loadConfigJob?.cancel()
        super.onPause(owner)
    }
}