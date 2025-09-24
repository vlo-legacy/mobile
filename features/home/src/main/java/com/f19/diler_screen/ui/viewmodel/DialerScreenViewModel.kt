package com.f19.diler_screen.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.CallUtils
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.diler_screen.ui.state.DialerScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class DialerScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(DialerScreenState())
    val state = _uiState.asStateFlow()

    init {
        getContacts()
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


//    fun callHandle(number: String){
//        if (number.isNotEmpty()) {
//            if (context.areMultipleSIMsAvailable()&&context.baseConfig.useMainSIM.isNotEmpty()){
//                callContactWithSim(number,context.baseConfig.useMainSIM=="0")
//            }else{
//                _uiState.update { it.copy(showSelectSim = !_uiState.value.showSelectSim!!) }
//            }
//        }
//    }

    fun callHandle(number: String) {
//        CallUtils.handleCall(
//            context = context,
//            number = number,
//            onShowSimSelection = { simAccounts, phoneNumber ->
//                _uiState.update {
//                    it.copy(
//                        simAccounts = simAccounts,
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
}