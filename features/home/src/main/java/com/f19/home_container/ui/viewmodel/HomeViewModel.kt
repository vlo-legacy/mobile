package com.f19.home_container.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.helpers.CallLogManager
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.RecentCall
import com.f19.common.utils.formatPhoneToE164
import com.f19.domain.usecase.search.impl.GetProfilesBasicInfoUseCase
import com.f19.home_container.ui.state.HomeState
import com.f19.local.model.ProfileEntity
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.viewmodel.PhoneScreenProfileHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val callLogLocalRepository: CallLogLocalRepository,
    private val profileLocalRepository: ProfileLocalRepository,
    private val getProfilesBasicInfoUseCase: GetProfilesBasicInfoUseCase,
    private val apiPhoneCacheLocalRepository: ApiPhoneCacheLocalRepository,
    ) : ViewModel(){
    private val _uiState = MutableStateFlow(HomeState())
    val state = _uiState.asStateFlow()

    private val callLogManager = CallLogManager(context, callLogLocalRepository)

    private val profileHelper = PhoneScreenProfileHelper(
        context,
        coroutineScope = viewModelScope,
        profileRepository = profileLocalRepository,
        getProfilesBasicInfoUseCase = getProfilesBasicInfoUseCase,
        apiPhoneCacheLocalRepository = apiPhoneCacheLocalRepository
    )

    init {
        initCallLog()
        observeCallLogsFromDatabase()
        setupProfileApiObserver()
        observeProfileDatabase()
        getContacts()
    }

    private fun setupProfileApiObserver() {
        viewModelScope.launch {
            profileHelper.apiResultFlow.collect { result ->
                when (result) {
                    is PhoneScreenProfileHelper.ApiResult.Loading -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.LOADING)
                        Log.d("ProfileAPI", "Loading profile for: ${result.phoneNumber}")
                    }

                    is PhoneScreenProfileHelper.ApiResult.Success -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.SUCCESS)
                        Log.d(
                            "ProfileAPI",
                            "Success profile for: ${result.phoneNumber}, data: ${result.data}"
                        )
                    }

                    is PhoneScreenProfileHelper.ApiResult.Error -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.ERROR)
                        Log.e(
                            "ProfileAPI",
                            "Error profile for: ${result.phoneNumber}, error: ${result.error}"
                        )
                    }

                    is PhoneScreenProfileHelper.ApiResult.Timeout -> {
                        updateProfileLoadingState(result.phoneNumber, ProfileLoadingState.TIMEOUT)
                        Log.w("ProfileAPI", "Timeout profile for: ${result.phoneNumber}")
                    }
                }
            }
        }
    }
    fun getContacts(){
        val privateCursor = context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = false)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = false) { contacts ->
            val allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }

            val contactsWithPhoneNumbers = allContacts.filter {
                it.phoneNumbers.isNotEmpty()
            }

            _uiState.update {
                it.copy(
                    contacts = contactsWithPhoneNumbers.take(3),
                )
            }
        }
    }
    private fun updateProfileLoadingState(phoneNumber: String, state: ProfileLoadingState) {
        _uiState.update { currentState ->
            val updatedStates = currentState.profileLoadingStates.toMutableMap()
            updatedStates[phoneNumber] = state
            currentState.copy(profileLoadingStates = updatedStates)
        }
    }
    private fun observeProfileDatabase() {
        viewModelScope.launch {
            profileLocalRepository.getAllProfiles().collect { profiles ->

                val currentAllLogs = _uiState.value.allLogs
                if (currentAllLogs.isNotEmpty()) {
                    mergeProfileDataWithCallLogs(profiles)
                }
            }
        }
    }


    private fun observeCallLogsFromDatabase() {
        viewModelScope.launch {
            callLogManager.observeRecentCallsFromDatabase()
                .collect { callLogItems ->

                    _uiState.update {
                       it.copy(allLogs = callLogItems)
                    }

                    try {
                        val profiles = profileLocalRepository.getAllProfiles().first()
                        if (profiles.isNotEmpty() && callLogItems.isNotEmpty()) {
                            mergeProfileDataWithCallLogs(profiles)
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileDB", "Error getting profiles for merge", e)
                    }
                }
        }
    }

    private fun mergeProfileDataWithCallLogs(profiles: List<ProfileEntity>) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val currentAllLogs = _uiState.value.allLogs
                if (currentAllLogs.isEmpty()) {
                    return@launch
                }

                val profileMap = profiles.associateBy { it.phoneNumber }

                var mergedCount = 0

                val updatedAllLogs = currentAllLogs.map { callLogItem ->
                    when (callLogItem) {
                        is RecentCall -> {
                            val profile =
                                profileMap[context.formatPhoneToE164(callLogItem.phoneNumber)]
                            if (profile != null) {
                                mergedCount++
                                val isInContacts =
                                    context.isPhoneInContacts(callLogItem.phoneNumber)
                                val updatedCall = mergeCallWithProfile(callLogItem, profile, isInContacts)

                                val updatedGroupedCalls =
                                    updatedCall.groupedCalls?.map { groupedCall ->
                                        if (groupedCall.phoneNumber == callLogItem.phoneNumber) {
                                            mergeCallWithProfile(groupedCall, profile)
                                        } else {
                                            groupedCall
                                        }
                                    }?.toMutableList()

                                updatedCall.copy(groupedCalls = updatedGroupedCalls)
                            } else {
                                callLogItem
                            }
                        }

                        else -> callLogItem
                    }
                }

                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(allLogs = updatedAllLogs )  }
                }
            } catch (e: Exception) {
            }
        }
    }

    fun mergeCallWithProfile(
        call: RecentCall,
        profileData: ProfileEntity,
        isIncontact: Boolean = false
    ): RecentCall {
        return call.copy(
            name = if (isIncontact) call.name else profileData.name.toString(),
            photoUri = call.photoUri.ifBlank {
                profileData.avatarUrl ?: call.photoUri
            },
            profileUri = if (profileData.avatarUrl != null) {
                profileData.avatarUrl
            } else null,
            classification = profileData.classification,
            userId = profileData.userId
        )
    }

    fun initCallLog() {
        callLogManager.initCallLog(
            _uiState.value.allLogs.filterIsInstance<RecentCall>(),
            viewModelScope
        )
    }
}