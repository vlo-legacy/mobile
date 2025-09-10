package com.f19.general_setting.user_guide.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.user.impl.GetAboutUseCase
import com.f19.general_setting.user_guide.ui.event.UserGuideEvent
import com.f19.general_setting.user_guide.ui.state.UserGuideState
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
class UserGuideViewModel @Inject constructor(
    private val getConfigUseCase: GetConfigUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(UserGuideState())
    val state = _state.asStateFlow()

    init {
        loadCurrentLanguage()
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
} 