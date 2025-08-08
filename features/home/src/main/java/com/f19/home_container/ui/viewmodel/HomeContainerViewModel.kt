package com.f19.home_container.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import com.f19.domain.usecase.user.CheckTokenUseCase
import com.f19.home_container.ui.event.UIEvent
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.AppConfig
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.CheckTokenParam
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Base64
import android.os.Build
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.foregroundStartService
import com.f19.call.handler.ImportSpamForegroundService
import com.f19.common.utils.HashUtils
import com.f19.designsystem.constants.AppConstants.FIREBASE_TOKEN
import com.f19.domain.usecase.user.NotificationUseCase
import com.f19.local.model.BlockContactEntity
import com.f19.local.repository.BlockContactRepository
import com.f19.model.response.FCMParam
import com.f19.phone.ui.state.PhoneScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

@HiltViewModel
class HomeContainerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase,
    private val getServerPublicKeyUseCase:GetServerPublicKeyUseCase,
    private val blockContactRepository: BlockContactRepository,
    private val userSettingRepository: UserSettingLocalRepository,
    private val checkTokenUseCase: CheckTokenUseCase,
    private val notificationUseCase: NotificationUseCase
) : ViewModel(), DefaultLifecycleObserver {

    private val _uiState = MutableStateFlow(PhoneScreenState())
    val state = _uiState.asStateFlow()

    private val _appConfig = MutableStateFlow<AppConfig?>(null)
    val appConfig: StateFlow<AppConfig?> = _appConfig

    // chỉ để emit các side‐effect (request permission / open settings)
    private val _uiEvent = Channel<UIEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        viewModelScope.launch {
//            addTestPhone()
//            getTestPhone()
        }

        viewModelScope.launch {
            getConfigUseCase.getAppConfig().collect {
                _appConfig.value = it
            }
        }

        startBackgroundSpamImport()

        initNotification()
    }

    private fun startBackgroundSpamImport() {
        if(!context.baseConfig.isImportDone){
            context.foregroundStartService("Start")
        }
    }


    private suspend fun addTestPhone(){
        try {
            val hashKey = KeyStoreCrypto.unwrapHashKey(context)
            val hashphone =HashUtils.generateXXHash64("84934598143", hashKey)

            withContext(Dispatchers.IO) {
                context.blockContactDB.insert(BlockContactEntity(phone = hashphone.toString(),name="test Spam",spamType="WARNING",countryCode="VN", score = 0.0))
            }
        } catch (e: Exception) {
            Log.e("SpamList", "Error parsing spam list", e)
            throw e
        }
    }

    private suspend fun getTestPhone(){
        try {
            val phones = listOf(
                "704e5a7bb8133609", "328174593", "984215307", "251830467", "182370495", "782415903", "218307459", "138247509", "583724019", "341879205",
                "948327510", "581347209", "412985730", "791438205", "370249581", "925813740", "140237589", "913805472", "524981703", "850391274",
                "238470915", "473829105", "701438295", "982374105", "152087493", "895237410", "473092185", "920174385", "873094251", "149283570",
                "348172905", "701934825", "845092137", "938027415", "547209381", "274195083", "789253410", "109238475", "283479510", "847502391",
                "527839410", "329748105", "401928573", "294817305", "103984572", "920458173", "579283401", "127983540", "583429710", "701928345",
                "293470581", "194283750", "843027591", "239875410", "104287359", "834017259", "582749301", "302948175", "294870153", "803294571",
                "432089157", "140295837", "523897410", "234789105", "487105329", "173948205", "294580173", "835297410", "392740185", "912438057",
                "104329857", "209384751", "148209357", "473209581", "938471205", "472081395", "302984715", "294813750", "140238957", "894275103",
                "103984527", "501238479", "294785301", "729384105", "139284057", "417239850", "394287510", "901238475", "294781035", "471920385",
                "109237485", "348210957", "194820375", "702948315", "374918205", "820493715", "537821940", "103984752", "298374105", "148302957",
                "249873105", "120984573", "942837510", "504182739", "328471059", "813274905", "847213590", "239485107", "123748950", "987502341",
                "238495170", "849237501", "109237854", "329478510", "849013257", "203948715", "928430715", "148209735", "402983175", "374910285",
                "104827395", "481320957", "290348175", "948572103", "572910348", "239871054", "230984715", "943217805", "374910258", "102984735",
                "298347105", "140298537", "592803417", "903248751", "298347501", "492837105", "104239587", "132948705", "812394057", "293847015",
                "102934875", "394820715", "129038475", "839127045", "392874105", "128397504", "498201357", "394820571", "102984375", "583047219",
                "209348751", "104823975", "294083715", "139284750", "748290135", "193847502", "928473501", "402983715", "349728510", "109283457",
                "109238745", "983241750", "472891305", "128347905", "403294815", "982347501", "283490751", "140298573", "832407915", "123847095",
                "293847105", "128349750", "193847502", "478239510", "140298735", "392874501", "928347105", "847123905", "902834751", "183947205",
                "482391570", "349208571", "294837501", "138472905", "823749510", "402981735", "902847315", "291840735", "104829735", "849230571",
                "482391750", "839172450", "492837105", "128349057", "908472315", "109238475", "239487015", "839472105", "193847250", "948320715",
                "483927105", "329481075", "104293875", "384921750", "298347501", "193840725", "234980715", "947120835", "183092475", "893740215",
                "283947105", "932874501", "109238475", "483921057", "984723105", "394820751", "294830175", "478291305", "832094175", "984230751",
                "947120385", "293840715", "184209375", "483920175", "832490715", "940283751", "293847105", "832407915", "984231075", "390248751",
                "849237501", "103984275", "248391075", "392847105", "120398457", "934820715", "238947105", "128349570", "123984075", "893420715",
                "120938475", "103984752", "402983175", "948723105", "129038745", "294783105", "384792105", "493827105", "123984075", "908472315",
                "384920715", "294837501", "948320175", "123840975", "298347105", "294837105", "894372105", "183940275", "293840751", "478392105",
                "832407915", "482391750", "948273105", "209384715", "394820175", "948327105", "832490175", "293847105", "948320751", "402983751",
                "893472105", "203984715", "932840751", "284930175", "932847501", "483927105", "128349057", "390248175", "129038457", "483921075",
                "947120385", "328471095", "103984572", "392847501", "183947205", "392874501", "103984275", "832407915", "294837501", "948320715",
                "839127405", "390284715", "129083475", "384920751", "948327105", "903284751", "832490715", "294837105", "984231057", "293847105",
                "928347105", "402983175", "948723105", "193840725", "294837501", "948327105", "128349057", "103984572", "839472105", "294837105",
                "402983751", "129083475", "948723105", "948327501", "384792105", "294837501", "948320175", "103984752", "402983751", "948327501",
                "384920715", "832490175", "103984752", "103984275", "948327105", "128349057", "948723105", "948320751", "294837105", "103984572",
                "402983751", "932847105", "948327105", "832407915", "294837105", "948320715", "948320175", "948327105", "128349057", "103984572",
                "948327105", "832407915", "948320751", "948327105", "948723105", "128349057", "948320175", "948320751", "294837501", "103984752",
                "832407915", "948327105", "948320715", "948327105", "948723105", "103984752", "948320175", "948320751", "294837501", "103984752",
                "948327105", "948327501", "948723105", "948320751", "948327105", "832407915", "948320751", "948327105", "948723105", "948320175",
                "948320751", "948327105", "128349057", "103984572", "948327105", "832407915", "948320751", "948327105", "948723105", "948320175"
            )
            viewModelScope.launch {
                val phone = blockContactRepository.getBlockStatusForPhones(phones)
                Log.d("SpamList", phone.toString(),)
            }
        } catch (e: Exception) {
            Log.e("SpamList", "Error parsing spam list", e)
            throw e
        }
    }

    private suspend fun generateNewAESKey(): String {
        try {
            Log.d("SpamListImporter", "Generating new AES key from server...")

            val keyLocalGen = DHKeyExchangeUtils.generateKeyPair()

            val request = GetServerPublicKeyRequest(
                appVersion = "1.0.0",
                platform = "ANDROID",
                clientPublicKey = keyLocalGen.publicKeyBase64.toString()
            )

            val result = getServerPublicKeyUseCase.execute(request)

            return result.fold(
                onSuccess = { response ->
                    try {
                        val serverPublicKey = DHKeyExchangeUtils.base64ToBigInteger(response.data.serverPublicKey)
                        val sharedSecretBytes = DHKeyExchangeUtils.computeSharedSecret(
                            keyLocalGen.privateKey, serverPublicKey
                        )

                        val aesKey = DHKeyExchangeUtils.generateAESKeyFromSharedSecret(sharedSecretBytes)
                        val aesKeyBytes = Base64.decode(aesKey, Base64.DEFAULT)

                        KeyStoreCrypto.wrapAndStoreDH_AESKey(context, aesKeyBytes)

                        Log.d("SpamListImporter", "Successfully generated and stored new AES key")

                        Base64.encodeToString(aesKeyBytes, Base64.NO_WRAP)
                    } catch (e: Exception) {
                        Log.e("SpamListImporter", "Error processing server response", e)
                        throw Exception("Failed to process server response: ${e.message}")
                    }
                },
                onFailure = { exception ->
                    Log.e("SpamListImporter", "Failed to get server public key", exception)
                    throw Exception("Failed to get server public key: ${exception.message}")
                }
            )
        } catch (e: Exception) {
            Log.e("SpamListImporter", "Error generating new AES key", e)
            throw Exception("Failed to generate new AES key: ${e.message}")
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
        return try {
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

            result.fold(
                onSuccess = { response ->
                    Log.d("HomeContainerViewModel", "Token validation successful")
                    true
                },
                onFailure = { throwable ->
                    Log.e("HomeContainerViewModel", "Token validation failed: ${throwable.message}")
                    // Nếu token invalid, clear nó và clear cache
                    if (throwable.message?.contains("401") == true) {
                        clearInvalidToken()
//                        clearSpamListCache()
                    }
                    false
                }
            )
        } catch (e: Exception) {
            Log.e("HomeContainerViewModel", "Error checking authentication status", e)
            false
        }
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

    private fun initNotification() {
        viewModelScope.launch {
            try {
                // Only run once per install
                val prefs = context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
                val alreadyInitialized = prefs.getBoolean("notification_initialized", false)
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
                
                result.fold(
                    onSuccess = { response ->
                        Log.d("HomeContainerViewModel", "Notification API call successful: ${response.message}")
                        // Mark as initialized so we won't call it again until app reinstall
                        prefs.edit().putBoolean("notification_initialized", true).apply()
                    },
                    onFailure = { throwable ->
                        Log.e("HomeContainerViewModel", "Notification API call failed: ${throwable.message}")
                    }
                )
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
        // Generate a unique device ID or use existing one from SharedPreferences
        val prefs = context.getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
        var deviceId = prefs.getString("device_id", null)
        
        if (deviceId == null) {
            deviceId = UUID.randomUUID().toString()
            prefs.edit().putString("device_id", deviceId).apply()
        }
        
        return deviceId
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