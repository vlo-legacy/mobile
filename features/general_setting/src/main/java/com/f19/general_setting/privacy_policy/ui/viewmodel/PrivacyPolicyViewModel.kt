package com.f19.general_setting.privacy_policy.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.user.impl.GetAboutUseCase
import com.f19.general_setting.privacy_policy.ui.event.PrivacyPolicyEvent
import com.f19.general_setting.privacy_policy.ui.state.PrivacyPolicyState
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
class PrivacyPolicyViewModel @Inject constructor(
    private val getAboutUseCase: GetAboutUseCase,
    private val getConfigUseCase: GetConfigUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PrivacyPolicyState())
    val state = _state.asStateFlow()

    init {
        loadCurrentLanguage()
        loadPrivacyPolicy()
    }

    fun onEvent(event: PrivacyPolicyEvent) {
        when (event) {
            is PrivacyPolicyEvent.LoadPrivacyPolicy -> {
                loadPrivacyPolicy()
            }
            is PrivacyPolicyEvent.ClearError -> {
                _state.update {
                    it.copy(error = null)
                }
            }
        }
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

    private fun loadPrivacyPolicy() {
        viewModelScope.launch {
                _state.update { it.copy(isLoading = true) }

                val result = getAboutUseCase.execute(InputAbout.PRIVACY_POLICY,_state.value.selectedLanguage)
                
                result
                    .onSuccess  { content ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                privacyPolicyContent = content
                            )
                        }
                        Log.d("PrivacyPolicyViewModel", "Privacy policy loaded successfully from API")
                    }
                    .onError { throwable ->
                        Log.e("PrivacyPolicyViewModel", "Error loading privacy policy from API: $throwable")
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi tải chính sách bảo mật: ${throwable.message}"
                            )
                        }
                    }
        }
    }
} 