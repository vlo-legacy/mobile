package com.f19.truecaller.viewmodel

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.AppConfig
import com.f19.network.api.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getConfigUseCase: GetConfigUseCase,
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel(), DefaultLifecycleObserver {

    val tokenExpiredFlow = SessionManager.tokenExpiredFlow

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    private var loadConfigJob: Job? = null
    private val _hasToken = MutableStateFlow(false) // Khởi tạo mặc định là false
    val hasToken: StateFlow<Boolean> = _hasToken

    init {
        loadConfig()
        checkSessionToken()
    }

    private fun loadConfig() {
        loadConfigJob?.cancel()
        loadConfigJob = viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }
    }

    private fun checkSessionToken() {
        // Thử lấy userSetting đồng bộ bằng runBlocking
        val userSetting = runBlocking {
            runCatching {
                userSettingRepository.getUserSetting().firstOrNull()
            }.getOrNull()
        }
        _hasToken.value = !userSetting?.sessionToken.isNullOrEmpty()

        // Kiểm tra bất đồng bộ như dự phòng
//        viewModelScope.launch {
//            val asyncUserSetting = userSettingRepository.getUserSetting().firstOrNull()
//            _hasToken.value = !asyncUserSetting?.sessionToken.isNullOrEmpty()
//        }
    }

    override fun onPause(owner: LifecycleOwner) {
        loadConfigJob?.cancel()
        super.onPause(owner)
    }
}