package com.f19.view_profile.ui.viewmodel

import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.local.security.DHKeyExchangeUtils
import com.f19.local.security.KeyStoreCrypto
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.view_profile.ui.state.ViewProfileScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ViewProfileScreenViewModel @Inject constructor(
    private val getConfigUseCase: ViewProfileUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ViewProfileScreenState())
    val state = _uiState.asStateFlow()

    init {
        getProfile()
    }

    private fun getProfile(){
        viewModelScope.launch {
            getConfigUseCase.execute("11965175663")
                .onSuccess { response ->
                    _uiState.update { it.copy(dataViewProfile = response.data) }
                }
                .onFailure { ex ->
                    Log.e("KeyFetch", "Failed to fetch server public key, abort initSpamList", ex)
                }
        }
    }
}