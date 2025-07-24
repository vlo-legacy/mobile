package com.f19.diler_screen.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import androidx.lifecycle.ViewModel
import com.f19.call.extensions.areMultipleSIMsAvailable
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getAvailableSIMCardLabels
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.getSimInfo
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.PERMISSION_READ_PHONE_STATE
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.contacts.ui.state.ContactsScreenState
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
        if (number.isBlank()) return

        if (context.areMultipleSIMsAvailable()) {
            // nếu đã có SIM default lưu trong prefs
            context.baseConfig.useMainSIM?.let { simString ->
                val simIndex = simString.toIntOrNull() ?: 0
                // simIndex == 0 -> gọi SIM1; ==1 -> gọi SIM2
                callContactWithSim(number, simIndex == 0)
                return
            }
            _uiState.update { it.copy(simAccounts=context.getSimInfo().sortedBy { it.id }) }
            _uiState.update {
                it.copy(
                    showSelectSim = true,
                    phoneCall = number
                )
            }
        } else {
            // chỉ 1 SIM: gọi ngay SIM mặc định (giả sử là SIM1)
            callContactWithSim(number, /*useSim1=*/true)
        }
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showSelectSim = false) }
    }

    fun onSimChosen(simIndex: Int, setDefault: Boolean, pendingNumber: String) {
        // 1. Thực hiện cuộc gọi
        callContactWithSim(pendingNumber, simIndex == 0)
        // 2. Nếu chọn đặt làm default, lưu prefs
        if (setDefault) {
            context.baseConfig.useMainSIM = simIndex.toString()
        }
        // 3. ẩn dialog
        onDialogDismiss()
    }

    fun callContactWithSim(number: String, useMainSIM: Boolean) {
        val wantedSimIndex = if (useMainSIM) 0 else 1
        val handle =
            context.getAvailableSIMCardLabels().sortedBy { it.id }.getOrNull(wantedSimIndex)?.handle
        launchCallIntent(number, handle)
    }

    fun launchCallIntent(number: String, handle: PhoneAccountHandle? = null) {
        val action = Intent.ACTION_CALL
        val intent = Intent(action).apply {
            data = Uri.fromParts("tel", number, null)

            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            if (handle != null) {
                putExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle)
            }

            if (context.isDefaultDialer()) {
                val packageName = "com.f19.truecaller"
                val className = "com.f19.call.activity.dialer.DialerActivity"
                setClassName(packageName, className)
            }
        }
        context.startActivity(intent)
    }
}