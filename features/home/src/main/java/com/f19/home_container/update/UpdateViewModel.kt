package com.f19.home_container.update

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var updateManagerWrapper: UpdateManagerWrapper? = null

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState

    fun init() {
        if (updateManagerWrapper == null) {
            updateManagerWrapper = UpdateManagerWrapper(context).also {
                observe(it)
            }
        }
    }

    fun setUpdateLauncher(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        updateManagerWrapper?.setUpdateLauncher(launcher)
    }

    private fun observe(wrapper: UpdateManagerWrapper) {
        viewModelScope.launch {
            wrapper.installStatus.collect { state -> _updateState.value = state }
        }
    }

    fun checkForUpdates() = updateManagerWrapper?.checkForUpdates()
    fun completeUpdate() = updateManagerWrapper?.completeUpdate()
    fun unregisterListener() = updateManagerWrapper?.unregisterListener()
    fun checkDownloadedOnResume() = updateManagerWrapper?.checkForDownloadedUpdateOnResume()
    
    // Thêm method để xử lý flexible update
    fun startFlexibleUpdate(activity: ComponentActivity) {
        updateManagerWrapper?.startFlexibleUpdate(activity)
    }
} 