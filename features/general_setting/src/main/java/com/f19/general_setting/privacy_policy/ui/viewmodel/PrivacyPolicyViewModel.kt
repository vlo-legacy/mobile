package com.f19.general_setting.privacy_policy.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.GetAboutUseCase
import com.f19.general_setting.privacy_policy.ui.event.PrivacyPolicyEvent
import com.f19.general_setting.privacy_policy.ui.state.PrivacyPolicyState
import com.f19.model.response.InputAbout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrivacyPolicyViewModel @Inject constructor(
    private val getAboutUseCase: GetAboutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PrivacyPolicyState())
    val state = _state.asStateFlow()

    init {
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

    private fun loadPrivacyPolicy() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                // Call GetAboutUseCase with PRIVACY_POLICY enum
                val result = getAboutUseCase.execute(InputAbout.PRIVACY_POLICY)
                
                result.fold(
                    onSuccess = { content ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                privacyPolicyContent = content
                            )
                        }
                        Log.d("PrivacyPolicyViewModel", "Privacy policy loaded successfully from API")
                    },
                    onFailure = { throwable ->
                        Log.e("PrivacyPolicyViewModel", "Error loading privacy policy from API: $throwable")
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi tải chính sách bảo mật: ${throwable.message}"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e("PrivacyPolicyViewModel", "Error loading privacy policy: $e")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Lỗi tải chính sách bảo mật: ${e.message}"
                    )
                }
            }
        }
    }
} 