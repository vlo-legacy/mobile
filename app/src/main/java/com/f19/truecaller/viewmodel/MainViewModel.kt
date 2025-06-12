package com.f19.truecaller.viewmodel

import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.AppConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getConfigUseCase: GetConfigUseCase,
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel(), DefaultLifecycleObserver {

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    private var loadConfigJob: Job? = null
    private val _hasToken = MutableStateFlow<Boolean?>(null)

    val hasToken: StateFlow<Boolean?> = _hasToken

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
        viewModelScope.launch {
            val userSetting = userSettingRepository.getUserSetting().firstOrNull()
            _hasToken.value = !userSetting?.sessionToken.isNullOrEmpty()
        }
    }


    override fun onPause(owner: LifecycleOwner) {
        loadConfigJob?.cancel()
        super.onPause(owner)
    }
}