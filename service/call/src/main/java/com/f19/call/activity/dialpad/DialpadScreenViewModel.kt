package com.f19.call.activity.dialpad

import android.content.Context
import androidx.lifecycle.ViewModel
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.CallUtils
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DialpadScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userSettingRepository: UserSettingLocalRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DialpadScreenState())
    val state = _uiState.asStateFlow()

    init {
        getContacts()
        CoroutineScope(Dispatchers.IO).launch {
            checkUserToken()
        }
    }

    fun getContacts() {
        val privateCursor =
            context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            val allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }

            _uiState.update { it.copy(allContacts = allContacts) }

        }
    }

    fun getMatchingContacts(query: String) {
        val cleanedQuery = query.replace(" ", "")
        val matches = if (cleanedQuery.isBlank()) {
            emptyList()
        } else {
            _uiState.value.allContacts.filter { contact ->
                contact.phoneNumbers.any { phone ->
                    phone.value.contains(cleanedQuery)
                }
            }
        }
        _uiState.update { it.copy(matchingContacts = matches) }
    }

    fun updateSearchPhoneNumber(newText: String) {
        _uiState.update { it.copy(searchPhoneNumber = newText) }
        getMatchingContacts(newText)
    }

    fun setPhoneNumber(phoneNumber: String) {
        // Cập nhật số điện thoại trong state trước
        _uiState.update { it.copy(searchPhoneNumber = phoneNumber) }
        
        // Load danh bạ và sau đó tìm kiếm
        val privateCursor =
            context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            val allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }

            // Cập nhật danh bạ trong state
            _uiState.update { it.copy(allContacts = allContacts) }
            
            // Sau khi load xong danh bạ, mới tìm kiếm
            getMatchingContacts(phoneNumber)
        }
    }

    fun callHandle(number: String) {
//        CallUtils.handleCall(
//            context = context,
//            number = number,
//            onShowSimSelection = { simAccounts, phoneNumber ->
//                _uiState.update { it.copy(simAccounts = simAccounts) }
//                _uiState.update {
//                    it.copy(
//                        showSelectSim = true,
//                        phoneCall = phoneNumber
//                    )
//                }
//            },
//            defaultSimIndex = context.baseConfig.useMainSIM
//        )
        _uiState.update {
            it.copy(
                showCallUiHandle = true,
                phoneCall = number
            )
        }
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showCallUiHandle = false) }
    }

    fun onSimChosen(simIndex: Int, setDefault: Boolean, pendingNumber: String) {
        CallUtils.onSimChosen(
            context = context,
            simIndex = simIndex,
            setDefault = setDefault,
            pendingNumber = pendingNumber,
            onSaveDefault = { simIndexString ->
                context.baseConfig.useMainSIM = simIndexString
            },
            onDismiss = { onDialogDismiss() }
        )
    }

    private suspend fun checkUserToken() {
        userSettingRepository.getUserSetting().collect { userSetting ->
            val hasToken = userSetting?.sessionToken?.isNotBlank() == true
            _uiState.update { it.copy(hasValidToken = hasToken) }
        }
    }

    suspend fun checkTokenSync(): Boolean {
        return userSettingRepository.getUserSetting().firstOrNull()?.sessionToken?.isNotBlank() == true
    }
}