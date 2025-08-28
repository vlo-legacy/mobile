package com.f19.general_setting.user_guide.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.GetAboutUseCase
import com.f19.general_setting.user_guide.ui.event.UserGuideEvent
import com.f19.general_setting.user_guide.ui.state.UserGuideState
import com.f19.model.response.InputAbout
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserGuideViewModel @Inject constructor(
    private val getAboutUseCase: GetAboutUseCase,
    @JvmSuppressWildcards val baseUrl: String,
) : ViewModel() {

    private val _state = MutableStateFlow(UserGuideState())
    val state = _state.asStateFlow()

    init {
        loadUserGuide()
    }

    fun onEvent(event: UserGuideEvent) {
        when (event) {
            is UserGuideEvent.LoadUserGuide -> {
                loadUserGuide()
            }
            is UserGuideEvent.ClearError -> {
                _state.update {
                    it.copy(error = null)
                }
            }
        }
    }

    private fun loadUserGuide() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                // Call GetAboutUseCase with USER_GUIDE enum
                val result = getAboutUseCase.execute(InputAbout.USER_GUIDE)
                
                result.fold(
                    onSuccess = { content ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                guideContent = content
                            )
                        }
                        Log.d("UserGuideViewModel", "User guide loaded successfully from API")
                    },
                    onFailure = { throwable ->
                        Log.e("UserGuideViewModel", "Error loading user guide from API: $throwable")
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi tải hướng dẫn sử dụng: ${throwable.message}"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e("UserGuideViewModel", "Error loading user guide: $e")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Lỗi tải hướng dẫn sử dụng: ${e.message}"
                    )
                }
            }
        }
    }
} 