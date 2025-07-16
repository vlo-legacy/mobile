package com.f19.home_container.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.home_container.ui.event.UIEvent
import com.f19.home_container.update.UpdateManager
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.AppConfig
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.model.response.GetSpamListResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Base64
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.phoneNumberStandardization
import com.f19.call.helpers.SpamHelper
import com.f19.model.BlockContact
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltViewModel
class HomeContainerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase,
    private val getGetServerPublicKeyUseCase: GetServerPublicKeyUseCase,
    private val getSpamListUseCase: GetSpamListUseCase,
    private val updateManager: UpdateManager
) : ViewModel(), DefaultLifecycleObserver {

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    // chỉ để emit các side‐effect (request permission / open settings)
    private val _uiEvent = Channel<UIEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()
    private var hasTriedRefreshKey = false

    // Update-related states
    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog

    private val _updateInfo = MutableStateFlow<UpdateManager.UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateManager.UpdateInfo?> = _updateInfo

    init {
        viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }

        initSpamList()
        checkForAppUpdate()
    }

//    fun initSpamList() {
//        try {
//            val aesKeyByte = KeyStoreCrypto.unwrapDH_AESKey(context)
//            val aesKeyBase64 = Base64.encodeToString(aesKeyByte, Base64.NO_WRAP)
//            getSpamList(aesKeyBase64)
//        } catch (e: Exception) {
//            Log.e("KeyCheck", "Key unwrap failed, getting new key", e)
//            getKey()
//        }
//    }

    //    fun getKey() {
//        val keyLocalGen = DHKeyExchangeUtils.generateKeyPair()
//        val request = GetServerPublicKeyRequest(
//            appVersion = "1.0.0",
//            platform = "ANDROID",
//            clientPublicKey = keyLocalGen.publicKeyBase64.toString()
//        )
//        viewModelScope.launch {
//            getGetServerPublicKeyUseCase.execute(request)
//                .onSuccess { response: GetServerPublicKeyResponse ->
//                    Log.e("fetchFavoriteContacts", response.toString())
//                    val serverPublicKey =
//                        DHKeyExchangeUtils.base64ToBigInteger(response.data.serverPublicKey)
//                    val sharedSecretBytes: ByteArray = DHKeyExchangeUtils.computeSharedSecret(
//                        keyLocalGen.privateKey,
//                        serverPublicKey
//                    )
//                    val aesKey: String? =
//                        DHKeyExchangeUtils.generateAESKeyFromSharedSecret(sharedSecretBytes)
//                    val aesKeyBytes = Base64.decode(aesKey, Base64.DEFAULT)
//                    KeyStoreCrypto.wrapAndStoreDH_AESKey(context, aesKeyBytes)
//
////                val aesKeyByte= KeyStoreCrypto.unwrapDH_AESKey(context)
////                val aesKeyBase64 = Base64.encodeToString(aesKeyByte, Base64.NO_WRAP)
//                    initSpamList()
//                }.onFailure { ex ->
//                Log.e("fetchFavoriteContacts", "Failed to fetch countries", ex)
//
//            }
//        }
//    }
//
//    fun getSpamList(aesKey: String) {
//        viewModelScope.launch {
//            val result = getSpamListUseCase.execute()
//
//            result.onSuccess { response ->
//                try {
//                    val decrypted = DHKeyExchangeUtils.decryptWithUserKey(
//                        response.data.data[0].encryptedData,
//                        aesKey
//                    )
//                    Log.d("SpamList", decrypted)
//
//
//                    val type = object : TypeToken<List<BlockContact>>() {}.type
//                    val rawBlockContactList: List<BlockContact> = Gson().fromJson(decrypted, type)
//
//                    // Chuyển list mới với phone đã chuẩn hoá
//                    val blockContactList: List<BlockContact> = rawBlockContactList.map { contact ->
//                        contact.copy(
//                            phone = contact.phone.phoneNumberStandardization(contact.phone, contact.countryCode)
//                                .toString()
//                        )
//                    }
//
//
//                    viewModelScope.launch(Dispatchers.IO) {
////                        context.blockContactDB.insertAll(blockContactList)
//                        getSpamListUseCase.saveSpamList(blockContactList)
//
//                        val result3 = getSpamListUseCase.getSpamList()
//                        result3.onSuccess { response ->
//                            Log.e("SpamAPI", response.toString())
//                        }
//                    }
//                } catch (e: Exception) {
//                    Log.e("Decrypt", "Decrypt failed, getting new key", e)
//                    getKey()
//                }
//            }.onFailure { ex ->
//                Log.e("SpamAPI", "API call failed", ex)
//            }
//        }
//    }

    fun initSpamList() {
        try {
            // Thử unwrap key đã lưu
            val aesKeyByte = KeyStoreCrypto.unwrapDH_AESKey(context)
            val aesKeyBase64 = Base64.encodeToString(aesKeyByte, Base64.NO_WRAP)
            getSpamList(aesKeyBase64)
        } catch (e: Exception) {
            Log.e("KeyCheck", "Key unwrap failed", e)
            if (!hasTriedRefreshKey) {
                hasTriedRefreshKey = true
                getKey()  // chỉ retry 1 lần
            } else {
                Log.e("SpamManager", "Key unwrap retry already used, abort initSpamList")
            }
        }
    }

    private fun getKey() {
        val keyLocalGen = DHKeyExchangeUtils.generateKeyPair()
        val request = GetServerPublicKeyRequest(
            appVersion   = "1.0.0",
            platform     = "ANDROID",
            clientPublicKey = keyLocalGen.publicKeyBase64.toString()
        )

        viewModelScope.launch {
            getGetServerPublicKeyUseCase.execute(request)
                .onSuccess { response ->
                    val serverPublicKey = DHKeyExchangeUtils.base64ToBigInteger(response.data.serverPublicKey)
                    val sharedSecretBytes = DHKeyExchangeUtils.computeSharedSecret(
                        keyLocalGen.privateKey, serverPublicKey
                    )
                    val aesKey = DHKeyExchangeUtils.generateAESKeyFromSharedSecret(sharedSecretBytes)
                    val aesKeyBytes = Base64.decode(aesKey, Base64.DEFAULT)
                    KeyStoreCrypto.wrapAndStoreDH_AESKey(context, aesKeyBytes)

                    // Sau khi lấy thành công key mới, tiếp tục initSpamList
                    initSpamList()
                }
                .onFailure { ex ->
                    Log.e("KeyFetch", "Failed to fetch server public key, abort initSpamList", ex)
                }
        }
    }

    private fun getSpamList(aesKey: String) {
        viewModelScope.launch {
            val result = getSpamListUseCase.execute()
            result.onSuccess { response ->
                try {
                    val decrypted = DHKeyExchangeUtils.decryptWithUserKey(
                        response.data.data[0].encryptedData, aesKey
                    )
                    Log.d("SpamList", decrypted)

                    // parse và lưu như cũ...
                    hasTriedRefreshKey = false    // reset retry flag nếu thành công
                } catch (e: Exception) {
                    Log.e("Decrypt", "Decrypt failed, aborting (won't retry)", e)
                }
            }.onFailure { ex ->
                Log.e("SpamAPI", "API call failed, aborting (won't retry)", ex)
                hasTriedRefreshKey = false
                getKey()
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

    // Update related methods
    private fun checkForAppUpdate() {
        viewModelScope.launch {
            try {
                Log.d("HomeContainerViewModel", "Checking for app update...")
                val updateInfo = updateManager.checkForUpdate()
                if (updateInfo != null) {
                    val currentVersion = updateManager.getCurrentAppVersion()
                    val latestVersion = updateInfo.androidVersion
                    
                    Log.d("HomeContainerViewModel", "Current version: $currentVersion, Latest: $latestVersion")
                    
                    if (updateManager.isVersionNewer(latestVersion, currentVersion)) {
                        _updateInfo.value = updateInfo
                        _showUpdateDialog.value = true
                        Log.d("HomeContainerViewModel", "Update available - showing dialog")
                    } else {
                        Log.d("HomeContainerViewModel", "No update needed")
                    }
                } else {
                    Log.d("HomeContainerViewModel", "No update info found")
                }
            } catch (e: Exception) {
                Log.e("HomeContainerViewModel", "Error checking for update: ${e.message}", e)
            }
        }
    }

    fun onUpdateClicked() {
        val info = _updateInfo.value
        if (info != null) {
            updateManager.launchUpdateUrl(info.updateUrlAndroid)
            Log.d("HomeContainerViewModel", "Launching update URL: ${info.updateUrlAndroid}")
        }
    }

    fun onUpdateDialogDismissed() {
        _showUpdateDialog.value = false
        Log.d("HomeContainerViewModel", "Update dialog dismissed")
    }

    fun retryUpdateCheck() {
        Log.d("HomeContainerViewModel", "Retrying update check...")
        checkForAppUpdate()
    }

}