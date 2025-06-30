package com.f19.home_container.ui.viewmodel

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.home_container.ui.event.UIEvent
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.model.AppConfig
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetServerPublicKeyResponse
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
    private val getGetServerPublicKeyUseCase: GetServerPublicKeyUseCase,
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
        getSpamList()
    }


    fun onAcceptClicked() = viewModelScope.launch {
        _uiEvent.send(UIEvent.RequestPermissions)
    }


    fun onPermissionsResult(allGranted: Boolean, permanentlyDenied: Boolean) = viewModelScope.launch {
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

    fun getSpamList(){
        val keyLocalGen=DHKeyExchangeUtils().generateKeyPair()
        val request =GetServerPublicKeyRequest(
            appVersion = "1.0.0",
            platform = "ANDROID",
            clientPublicKey = keyLocalGen.publicKeyBase64.toString()
        )
        viewModelScope.launch {
            getGetServerPublicKeyUseCase.execute(request).onSuccess { response: GetServerPublicKeyResponse ->
                Log.e("fetchFavoriteContacts", response.toString())
                val serverPublicKey = DHKeyExchangeUtils().base64ToBigInteger(response.data.serverPublicKey)
                val sharedSecretBytes: ByteArray = DHKeyExchangeUtils().computeSharedSecret(keyLocalGen.privateKey, serverPublicKey)
                val aesKey: String? = DHKeyExchangeUtils().generateAESKeyFromSharedSecret(sharedSecretBytes)
                Log.e("fetchFavoriteContacts", "ok $aesKey", )
            }.onFailure { ex ->
                Log.e("fetchFavoriteContacts", "Failed to fetch countries", ex)

            }
        }
    }
}