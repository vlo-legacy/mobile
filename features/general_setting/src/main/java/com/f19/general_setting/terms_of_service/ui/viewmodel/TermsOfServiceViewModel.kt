package com.f19.general_setting.terms_of_service.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.user.impl.GetAboutUseCase
import com.f19.general_setting.terms_of_service.ui.event.TermsOfServiceEvent
import com.f19.general_setting.terms_of_service.ui.state.TermsOfServiceState
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.InputAbout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TermsOfServiceViewModel @Inject constructor(
    private val getAboutUseCase: GetAboutUseCase,
    private val getConfigUseCase: GetConfigUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TermsOfServiceState())
    val state = _state.asStateFlow()

    init {
        loadCurrentLanguage()
        loadTermsOfService()
    }

    private fun loadCurrentLanguage() {
        viewModelScope.launch {
            try {
                getConfigUseCase.getAppConfig().collectLatest { appConfig ->
                    val currentLanguage = appConfig.language
                    _state.update {
                        it.copy(selectedLanguage = currentLanguage)
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(error = "Lỗi tải ngôn ngữ hiện tại: ${e.message}")
                }
            }
        }
    }

    fun onEvent(event: TermsOfServiceEvent) {
        when (event) {
            is TermsOfServiceEvent.LoadTermsOfService -> {
                loadTermsOfService()
            }
            is TermsOfServiceEvent.ClearError -> {
                _state.update {
                    it.copy(error = null)
                }
            }
        }
    }

    private fun loadTermsOfService() {
        viewModelScope.launch {
                _state.update { it.copy(isLoading = true) }

                val result = getAboutUseCase.execute(InputAbout.TOF,_state.value.selectedLanguage)
                
                result
                    .onSuccess { content ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                termsContent = content
                            )
                        }
                        Log.d("TermsOfServiceViewModel", "Terms of service loaded successfully from API")
                    }
                    .onError { throwable ->
                        Log.e("TermsOfServiceViewModel", "Errorrr loading terms of service from API: ${throwable}")
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi tải điều khoản sử dụng: ${throwable.message}"
                            )
                        }
                    }
        }
    }
} 