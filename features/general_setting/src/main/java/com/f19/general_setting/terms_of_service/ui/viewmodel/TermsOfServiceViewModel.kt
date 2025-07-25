package com.f19.general_setting.terms_of_service.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.GetAboutUseCase
import com.f19.general_setting.terms_of_service.ui.event.TermsOfServiceEvent
import com.f19.general_setting.terms_of_service.ui.state.TermsOfServiceState
import com.f19.model.response.InputAbout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TermsOfServiceViewModel @Inject constructor(
    private val getAboutUseCase: GetAboutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TermsOfServiceState())
    val state = _state.asStateFlow()

    init {
        loadTermsOfService()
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
            try {
                _state.update { it.copy(isLoading = true) }

                // Call GetAboutUseCase with TOF enum
                val result = getAboutUseCase.execute(InputAbout.TOF)
                
                result.fold(
                    onSuccess = { content ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                termsContent = content
                            )
                        }
                        Log.d("TermsOfServiceViewModel", "Terms of service loaded successfully from API")
                    },
                    onFailure = { throwable ->
                        Log.e("TermsOfServiceViewModel", "Error loading terms of service from API: $throwable")
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi tải điều khoản sử dụng: ${throwable.message}"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e("TermsOfServiceViewModel", "Error loading terms of service: $e")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Lỗi tải điều khoản sử dụng: ${e.message}"
                    )
                }
            }
        }
    }
} 