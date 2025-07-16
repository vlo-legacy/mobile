package com.f19.general_setting.change_language.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.general_setting.change_language.ui.event.ChangeLanguageEvent
import com.f19.general_setting.change_language.ui.state.ChangeLanguageState
import com.f19.domain.usecase.settings.GetConfigUseCase
import com.f19.domain.usecase.settings.SetConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangeLanguageViewModel @Inject constructor(
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ChangeLanguageState())
    val state = _state.asStateFlow()

    init {
        loadCurrentLanguage()
    }

    fun onEvent(event: ChangeLanguageEvent) {
        when (event) {
            is ChangeLanguageEvent.SelectLanguage -> {
                _state.update {
                    it.copy(selectedLanguage = event.languageCode)
                }
            }

            is ChangeLanguageEvent.SaveLanguage -> {
                saveLanguage()
            }

            is ChangeLanguageEvent.ClearMessage -> {
                _state.update {
                    it.copy(error = null, successMessage = null)
                }
            }
        }
    }

    private fun loadCurrentLanguage() {
        viewModelScope.launch {
            try {
                getConfigUseCase.getAppConfig().collectLatest { appConfig ->
                    val currentLanguage = appConfig.language ?: "vi"
                    _state.update {
                        it.copy(selectedLanguage = currentLanguage)
                    }
                    Log.d("ChangeLanguageViewModel", "Current language: $currentLanguage")
                }
            } catch (e: Exception) {
                Log.e("ChangeLanguageViewModel", "Error loading current language: $e")
                _state.update {
                    it.copy(error = "Lỗi tải ngôn ngữ hiện tại: ${e.message}")
                }
            }
        }
    }

    private fun saveLanguage() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                val selectedLanguage = _state.value.selectedLanguage
                setConfigUseCase.updateLanguage(selectedLanguage)

                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Thay đổi ngôn ngữ thành công"
                    )
                }

                Log.d("ChangeLanguageViewModel", "Language saved: $selectedLanguage")
            } catch (e: Exception) {
                Log.e("ChangeLanguageViewModel", "Error saving language: $e")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Lỗi lưu ngôn ngữ: ${e.message}"
                    )
                }
            }
        }
    }
}