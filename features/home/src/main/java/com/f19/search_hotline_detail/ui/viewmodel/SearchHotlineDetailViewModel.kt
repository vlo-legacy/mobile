package com.f19.search_hotline_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.Events
import com.f19.domain.usecase.search.CreateSearchHistoryUseCase
import com.f19.model.request.SearchHistoryRequestHelper
import com.f19.model.response.HotlineInfo
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.search_hotline_detail.ui.state.SearchHotlineDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

@HiltViewModel
class SearchHotlineDetailViewModel @Inject constructor(
    private val createSearchHistoryUseCase: CreateSearchHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchHotlineDetailState())
    val state = _uiState.asStateFlow()

    fun init(hotlineInfo: SearchHotlineDomainEntity.HotlineInfoDomainEntity?) {
        hotlineInfo?.let { info ->
            _uiState.update { it.copy(hotlineInfo = info) }
            saveHotlineToHistory(info)
        }
    }

    private fun saveHotlineToHistory(hotlineInfo: SearchHotlineDomainEntity.HotlineInfoDomainEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingHistory = true, errorMessage = null, successMessage = null) }

            try {
                val request = SearchHistoryRequestHelper.createHotlineHistory(
                    hotlineInfo = hotlineInfo
                )

                val result = createSearchHistoryUseCase.execute(request)
                result.fold(
                    onSuccess = { response ->
                        _uiState.update { 
                            it.copy(
                                isSavingHistory = false,
                                successMessage = "Đã lưu vào lịch sử tìm kiếm"
                            )
                        }
                        EventBus.getDefault().post(Events.RefreshSearchHotlineHistory)
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                isSavingHistory = false,
                                errorMessage = exception.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSavingHistory = false,
                        errorMessage = e.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}