package com.f19.message.presentation.search

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.f19.domain.usecase.search.SearchSmsUseCase
import com.f19.model.message.ConversationDomainEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchMessageViewModel @Inject constructor(
    searchMessageUseCase: SearchSmsUseCase,
) : ViewModel() {
    private val _searchText = MutableStateFlow(TextFieldValue())
    val searchText = _searchText.asStateFlow()

    val paginatedThread: Flow<PagingData<ConversationDomainEntity>> =
        searchText
            .filterNotNull()
            .debounce(SEARCH_TEXT_INPUT_DEBOUNCE)
            .map { it.text.trim() }
            .distinctUntilChanged()
            .flatMapLatest {
                if (it.isBlank()) flow { emit(PagingData.empty()) }
                else {
                    searchMessageUseCase.searchSmsPaginated(it)
                }
            }.cachedIn(viewModelScope)

    fun onSearchTextChange(text: TextFieldValue) {
        _searchText.update { text }
    }

    companion object {
        private const val SEARCH_TEXT_INPUT_DEBOUNCE = 300L
    }
}