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

// Thêm imports cần thiết
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@HiltViewModel
class ChangeLanguageViewModel @Inject constructor(
    private val getConfigUseCase: GetConfigUseCase,
    private val setConfigUseCase: SetConfigUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ChangeLanguageState())
    val state = _state.asStateFlow()
    
    // Thêm biến để ngăn chặn việc chuyển ngôn ngữ liên tục
    private var isLanguageChanging = false

    init {
        loadCurrentLanguage()
    }

    fun onEvent(event: ChangeLanguageEvent) {
        when (event) {
            is ChangeLanguageEvent.SelectLanguage -> {
                // Kiểm tra xem có đang trong quá trình chuyển ngôn ngữ không
                if (isLanguageChanging) {
                    Log.w("LanguageChange", "Language change already in progress, ignoring request")
                    return
                }
                
                _state.update {
                    it.copy(selectedLanguage = event.languageCode)
                }
                saveLanguage()
            }

            is ChangeLanguageEvent.SaveLanguage -> {
                if (isLanguageChanging) {
                    Log.w("LanguageChange", "Language change already in progress, ignoring save request")
                    return
                }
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

    private fun saveLanguage() {
        viewModelScope.launch {
            try {
                isLanguageChanging = true
                _state.update { it.copy(isLoading = true) }

                val selectedLanguage = _state.value.selectedLanguage
                
                // 1. Lưu ngôn ngữ vào config trước
                setConfigUseCase.updateLanguage(selectedLanguage)
                
                // 2. Đợi một chút để đảm bảo DataStore đã được cập nhật
                kotlinx.coroutines.delay(2000)
                
                // 3. Áp dụng ngôn ngữ mới
                applyLanguageChange(selectedLanguage)

                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Thay đổi ngôn ngữ thành công"
                    )
                }

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Lỗi lưu ngôn ngữ: ${e.message}"
                    )
                }
            } finally {
                // Reset flag sau khi hoàn thành
                isLanguageChanging = false
            }
        }
    }
    
    // Thêm function này để áp dụng ngôn ngữ mới
    private suspend fun applyLanguageChange(languageCode: String) {
        withContext(Dispatchers.Main) {
            try {
                if (languageCode.isNotEmpty()) {
                    val locale = Locale(languageCode)
                    val localeList = LocaleListCompat.forLanguageTags(locale.toLanguageTag())
                    AppCompatDelegate.setApplicationLocales(localeList)
                    Log.d("LanguageChange", "Language applied successfully: $languageCode")
                } else {
                    Log.w("LanguageChange", "Empty language code provided")
                }
            } catch (e: Exception) {
                Log.e("LanguageChange", "Failed to apply language: $languageCode", e)
                throw e
            }
        }
    }
}