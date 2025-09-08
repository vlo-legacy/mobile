package com.f19.general_setting.contact_request_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.search.impl.AcceptContactRequestUseCase
import com.f19.domain.usecase.search.impl.GetContactHistoryRequestUseCase
import com.f19.domain.usecase.search.impl.GetContactRequestUseCase
import com.f19.domain.usecase.search.impl.RejectContactRequestUseCase
import com.f19.general_setting.contact_request_detail.ui.event.ContactRequestDetailEvent
import com.f19.general_setting.contact_request_detail.ui.state.ContactRequestDetailState
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactRequestDetailViewModel @Inject constructor(
    private val getContactRequestUseCase: GetContactRequestUseCase,
    private val acceptContactRequestUseCase: AcceptContactRequestUseCase,
    private val rejectContactRequestUseCase: RejectContactRequestUseCase,
    private val getContactHistoryRequestUseCase: GetContactHistoryRequestUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ContactRequestDetailState())
    val state = _state.asStateFlow()

    init {
        refreshData()
    }

    fun onEvent(event: ContactRequestDetailEvent) {
        when (event) {
            is ContactRequestDetailEvent.Refresh -> {
                refreshData()
            }

            is ContactRequestDetailEvent.LoadMore -> {
                loadMore()
            }

            is ContactRequestDetailEvent.AcceptContactRequest -> {
                acceptContactRequest(event.requestId)
            }

            is ContactRequestDetailEvent.RejectContactRequest -> {
                rejectContactRequest(event.requestId)
            }

            is ContactRequestDetailEvent.LoadHistory -> {
                loadHistoryData()
            }

            is ContactRequestDetailEvent.LoadMoreHistory -> {
                loadMoreHistory()
            }
        }
    }

    private fun refreshData() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    page = 0,
                    hasMore = true,
                    contactRequestResponse = null,
                    error = null,
                )
            }

            // Minimum loading time để tránh flickering
            val startTime = System.currentTimeMillis()

            try {
                getContactRequestUseCase(page = 0, size = 10)
                    .onSuccess { response ->
                        // Đảm bảo loading hiển thị ít nhất 800ms
                        val elapsedTime = System.currentTimeMillis() - startTime
                        if (elapsedTime < 800) {
                            delay(800 - elapsedTime)
                        }

                        _state.update {
                            it.copy(
                                contactRequestResponse = response,
                                isLoading = false,
                                page = 0,
                                hasMore = response.content.size >= 10,
                                error = null,
                            )
                        }
                    }
                    .onError { exception ->
                        // Đảm bảo loading hiển thị ít nhất 500ms ngay cả khi lỗi
                        val elapsedTime = System.currentTimeMillis() - startTime
                        if (elapsedTime < 500) {
                            delay(500 - elapsedTime)
                        }

                        _state.update {
                            it.copy(
                                error = exception.message ?: "Có lỗi xảy ra khi lấy danh sách yêu cầu liên lạc",
                                isLoading = false,
                            )
                        }
                    }
            } catch (e: Exception) {
                val elapsedTime = System.currentTimeMillis() - startTime
                if (elapsedTime < 500) {
                    delay(500 - elapsedTime)
                }

                _state.update {
                    it.copy(
                        error = e.message ?: "Có lỗi xảy ra khi lấy danh sách yêu cầu liên lạc",
                        isLoading = false,
                    )
                }
            }
        }
    }

    private fun loadMore() {
        if (!_state.value.hasMore) return

        _state.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            try {
                getContactRequestUseCase(_state.value.page + 1, size = 10)
                    .onSuccess { response ->
                        _state.update { currentState ->
                            val newContent = (currentState.contactRequestResponse?.content ?: emptyList()) +
                                    response.content

                            currentState.copy(
                                contactRequestResponse = response.copy(content = newContent.distinctBy { it.id }),
                                isLoadingMore = false,
                                page = _state.value.page + 1,
                                hasMore = response.content.size >= 10,
                            )
                        }
                    }
                    .onError { exception ->
                        _state.update {
                            it.copy(
                                error = exception.error?.errorMsg ?: "Có lỗi xảy ra khi tải thêm dữ liệu",
                                isLoadingMore = false,
                            )
                        }
                    }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "Có lỗi xảy ra khi tải thêm dữ liệu",
                        isLoadingMore = false,
                    )
                }
            }
        }
    }

    private fun loadHistoryData() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoadingHistory = true,
                    historyPage = 0,
                    hasMoreHistory = true,
                    contactHistoryResponse = null,
                    error = null,
                )
            }

            // Minimum loading time cho history
            val startTime = System.currentTimeMillis()

            try {
                getContactHistoryRequestUseCase(page = 0, size = 10)
                    .onSuccess { response ->
                        // Đảm bảo loading hiển thị ít nhất 600ms
                        val elapsedTime = System.currentTimeMillis() - startTime
                        if (elapsedTime < 600) {
                            delay(600 - elapsedTime)
                        }

                        _state.update {
                            it.copy(
                                contactHistoryResponse = response,
                                isLoadingHistory = false,
                                historyPage = 0,
                                hasMoreHistory = response.content.size >= 10,
                                error = null,
                            )
                        }
                    }
                    .onError { exception ->
                        val elapsedTime = System.currentTimeMillis() - startTime
                        if (elapsedTime < 400) {
                            delay(400 - elapsedTime)
                        }

                        _state.update {
                            it.copy(
                                error = exception.error?.errorMsg ?: "Có lỗi xảy ra khi lấy lịch sử yêu cầu liên lạc",
                                isLoadingHistory = false,
                            )
                        }
                    }
            } catch (e: Exception) {
                val elapsedTime = System.currentTimeMillis() - startTime
                if (elapsedTime < 400) {
                    delay(400 - elapsedTime)
                }

                _state.update {
                    it.copy(
                        error = e.message ?: "Có lỗi xảy ra khi lấy lịch sử yêu cầu liên lạc",
                        isLoadingHistory = false,
                    )
                }
            }
        }
    }

    private fun loadMoreHistory() {
        if (!_state.value.hasMoreHistory) return

        _state.update { it.copy(isLoadingMoreHistory = true) }
        viewModelScope.launch {
            try {
                getContactHistoryRequestUseCase(_state.value.historyPage + 1, size = 10)
                    .onSuccess { response ->
                        _state.update { currentState ->
                            val newContent = (currentState.contactHistoryResponse?.content ?: emptyList()) +
                                    response.content

                            currentState.copy(
                                contactHistoryResponse = response.copy(content = newContent.distinctBy { it.id }),
                                isLoadingMoreHistory = false,
                                historyPage = _state.value.historyPage + 1,
                                hasMoreHistory = response.content.size >= 10,
                            )
                        }
                    }
                    .onError { exception ->
                        _state.update {
                            it.copy(
                                error = exception.error?.errorMsg ?: "Có lỗi xảy ra khi tải thêm lịch sử",
                                isLoadingMoreHistory = false,
                            )
                        }
                    }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "Có lỗi xảy ra khi tải thêm lịch sử",
                        isLoadingMoreHistory = false,
                    )
                }
            }
        }
    }

    private fun acceptContactRequest(requestId: String) {
        viewModelScope.launch {
            // KHÔNG set isLoading = true để UI không thay đổi gì trong lúc call API
            // _state.update { it.copy(isLoading = true, error = null) }

            acceptContactRequestUseCase(requestId)
                .onSuccess { response ->
                    _state.update { currentState ->
                        // Xóa item đã accept khỏi list đang chờ
                        val updatedContent = currentState.contactRequestResponse?.content?.filter { it.id != requestId } ?: emptyList()
                        val updatedResponse = currentState.contactRequestResponse?.copy(content = updatedContent)

                        currentState.copy(
                            successMessage = "Chấp nhận yêu cầu liên lạc thành công",
                            contactRequestResponse = updatedResponse
                        )
                    }

                    // Gọi loadHistoryData() để refresh tab lịch sử
                    loadHistoryData()
                }
                .onError { exception ->
                    _state.update {
                        it.copy(
                            error = exception.message ?: "Có lỗi xảy ra khi chấp nhận yêu cầu liên lạc"
                        )
                    }
                }
        }
    }

    private fun rejectContactRequest(requestId: String) {
        viewModelScope.launch {
            // KHÔNG set isLoading = true để UI không thay đổi gì trong lúc call API
            // _state.update { it.copy(isLoading = true, error = null) }

            rejectContactRequestUseCase(requestId)
                .onSuccess { response ->
                    _state.update { currentState ->
                        // Xóa item đã reject khỏi list đang chờ
                        val updatedContent = currentState.contactRequestResponse?.content?.filter { it.id != requestId } ?: emptyList()
                        val updatedResponse = currentState.contactRequestResponse?.copy(content = updatedContent)

                        currentState.copy(
                            successMessage = "Từ chối yêu cầu liên lạc thành công",
                            contactRequestResponse = updatedResponse
                        )
                    }

                    // Gọi loadHistoryData() để refresh tab lịch sử
                    loadHistoryData()
                }
                .onError { exception ->
                    _state.update {
                        it.copy(
                            error = exception.message ?: "Có lỗi xảy ra khi từ chối yêu cầu liên lạc"
                        )
                    }
                }
        }
    }
}
