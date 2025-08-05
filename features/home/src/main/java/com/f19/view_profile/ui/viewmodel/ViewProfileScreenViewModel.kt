package com.f19.view_profile.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.isPhoneInContacts
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.local.model.CallLogEntry
import com.f19.local.repository.CallLogRepository
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.view_profile.ui.state.ViewProfileScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ViewProfileScreenViewModel @Inject constructor(
    private val getConfigUseCase: ViewProfileUseCase,
    private val callLogRepository: CallLogRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ViewProfileScreenState())
    val state = _uiState.asStateFlow()

    private var phoneNumber: String = ""

    fun setPhoneNumber(phone: String) {
        phoneNumber = phone
        val isInContacts = context.isPhoneInContacts(phoneNumber)
        _uiState.update { it.copy(isInContacts = isInContacts) }
        if (phone.isNotEmpty()) {
            getProfile(phone)
            if (hasCallLogPermission()) {
                getCallHistory(phone)
            }
        } else {
            // Nếu không có phone number, sử dụng default hoặc hiển thị lỗi
            _uiState.update { it.copy(error = "Phone number is required") }
        }
    }

    init {
        // Không gọi getProfile() trong init nữa, sẽ được gọi khi có phone number
    }

    private fun hasCallLogPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun getProfile(phone: String){
//        val isInContacts = context.isPhoneInContacts(phone)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getConfigUseCase.execute(phone)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            dataViewProfile = response.data,
                            isLoading = false,
                            error = null
                        ) 
                    }
                }
                .onFailure { ex ->
                    Log.e("ViewProfile", "Failed to fetch profile for phone: $phone", ex)
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = ex.message ?: "Failed to load profile"
                        ) 
                    }
                }
        }
    }

    private fun getCallHistory(phone: String) {
        viewModelScope.launch {
            try {
                val callLogs = callLogRepository.getCallLogsByPhoneNumber(phone, 3)
                _uiState.update { 
                    it.copy(
                        callHistory = callLogs
                    ) 
                }
            } catch (ex: Exception) {
                Log.e("ViewProfile", "Failed to fetch call history for phone: $phone", ex)
                // Không update error state vì call history không quan trọng bằng profile
                }
        }
    }
}