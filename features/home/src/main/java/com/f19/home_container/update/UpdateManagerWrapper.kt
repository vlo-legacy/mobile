package com.f19.home_container.update

import android.app.Activity
import android.content.Context
import android.content.IntentSender
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class UpdateManagerWrapper @Inject constructor(
    context: Context
) {
    private val updateManager = AppUpdateManagerFactory.create(context)

    private val _installStatus = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val installStatus: StateFlow<UpdateState> = _installStatus

    private var updateLauncher: ActivityResultLauncher<IntentSenderRequest>? = null

    private var installStateListener: InstallStateUpdatedListener? = null
    private var listenerRegistered = false
    private var currentUpdateInfo: AppUpdateInfo? = null

    // Nhận ActivityResultLauncher từ bên ngoài thay vì tự đăng ký
    fun setUpdateLauncher(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        updateLauncher = launcher
    }

    fun checkForUpdates() {
        _installStatus.value = UpdateState.Checking

        updateManager.appUpdateInfo.addOnSuccessListener { info ->
            val staleness = info.clientVersionStalenessDays()
            val priority = info.updatePriority()
            val isUpdateAvailable = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE

            if (isUpdateAvailable) {
                when {
                    info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) && priority >= 4 -> {
                        _installStatus.value = UpdateState.UpdateAvailable(true, staleness, priority)
                        startUpdate(info, AppUpdateType.IMMEDIATE)
                    }

                    info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                        _installStatus.value = UpdateState.UpdateAvailable(false, staleness, priority)
                        // Lưu thông tin update để sử dụng sau
                        currentUpdateInfo = info
                        observeFlexibleUpdates()
                    }

                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        _installStatus.value = UpdateState.Downloaded
                    }

                    else -> {
                        _installStatus.value = UpdateState.Idle
                    }
                }
            } else {
                _installStatus.value = UpdateState.Idle
            }
        }.addOnFailureListener {
            _installStatus.value = UpdateState.Failed
            Log.d("In-App-Update-Log", "failed message ${it.message}")
        }
    }

    private fun startUpdate(info: AppUpdateInfo, type: Int) {
        val options = AppUpdateOptions.newBuilder(type)
            .setAllowAssetPackDeletion(true)
            .build()
        try {
            if (type == AppUpdateType.IMMEDIATE) {
                updateLauncher?.let { launcher ->
                    updateManager.startUpdateFlowForResult(
                        info,
                        launcher,
                        options
                    )
                }
            } else {
                // Cho flexible update, chúng ta cần activity context
                // Nhưng không thể truy cập trực tiếp từ đây
                // Sẽ xử lý trong ViewModel
            }
        } catch (e: IntentSender.SendIntentException) {
            e.printStackTrace()
            _installStatus.value = UpdateState.Failed
        } catch (e: Exception) {
            e.printStackTrace()
            _installStatus.value = UpdateState.Failed
        }
    }

    private fun observeFlexibleUpdates() {
        if (listenerRegistered) return

        installStateListener = InstallStateUpdatedListener { state ->
            when (state.installStatus()) {
                InstallStatus.DOWNLOADED -> _installStatus.value = UpdateState.Downloaded
                InstallStatus.INSTALLING -> _installStatus.value = UpdateState.Installing
                InstallStatus.INSTALLED -> _installStatus.value = UpdateState.Completed
                InstallStatus.DOWNLOADING -> {
                    val bytesDownloaded = state.bytesDownloaded()
                    val totalBytesToDownload = state.totalBytesToDownload()

                    _installStatus.value = UpdateState.Downloading(
                        bytesDownloaded = bytesDownloaded,
                        totalBytes = totalBytesToDownload
                    )
                }

                else -> {} // no-op
            }
        }
        installStateListener?.let {
            updateManager.registerListener(it)
            listenerRegistered = true
        }
    }

    fun checkForDownloadedUpdateOnResume() {
        updateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                    // If an in-app update is already running, resume the update.
                    updateLauncher?.let { launcher ->
                        updateManager.startUpdateFlowForResult(
                            info,
                            launcher,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                        )
                    }
                }
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    _installStatus.value = UpdateState.Downloaded
                }
            }
    }

    fun completeUpdate() {
        updateManager.completeUpdate()
    }

    fun unregisterListener() {
        installStateListener?.let {
            updateManager.unregisterListener(it)
            listenerRegistered = false
            installStateListener = null
        }
    }

    // Thêm method để xử lý flexible update với activity context
    fun startFlexibleUpdate(activity: ComponentActivity) {
        currentUpdateInfo?.let { info ->
            val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE)
                .setAllowAssetPackDeletion(true)
                .build()
            try {
                updateManager.startUpdateFlow(
                    info,
                    activity,
                    options
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _installStatus.value = UpdateState.Failed
            }
        }
    }
} 