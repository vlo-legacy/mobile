package com.f19.home_container.ui.viewmodel

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.home_container.ui.event.UIEvent
import com.f19.model.AppConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeContainerViewModel @Inject constructor(
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase,
) : ViewModel(), DefaultLifecycleObserver {

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    // chỉ để emit các side‐effect (request permission / open settings)
    private val _uiEvent = Channel<UIEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }
    }

    /** User bấm "Chấp nhận" */
    fun onAcceptClicked() = viewModelScope.launch {
        _uiEvent.send(UIEvent.RequestPermissions)
    }

    /**
     * Sau khi Composable report về kết quả cấp permission:
     * @param allGranted true nếu 3 quyền bắt buộc đã được cấp
     * @param permanentlyDenied true nếu user đã đánh dấu "Never ask again"
     */
    fun onPermissionsResult(allGranted: Boolean, permanentlyDenied: Boolean) = viewModelScope.launch {
        if (allGranted) {
            setConfigUseCase.toggleShowPermission(false)
        }
        if (permanentlyDenied) {
            setConfigUseCase.toggleShowPermission(true)
        }
    }

    /** User bấm "Quản lí cấp quyền" */
    fun onManageClicked() = viewModelScope.launch {
        _uiEvent.send(UIEvent.OpenSettings)
    }
}