package com.f19.search_screen.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.domain.usecase.call.GetFavoriteContactsUseCase
import com.f19.domain.usecase.search.GetSearchHistoriesUseCase
import com.f19.domain.usecase.search.SearchPhoneUseCase
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.search_screen.ui.event.SearchScreenEvent
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.state.Seg
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchScreenViewModel @Inject constructor(
    private val searchPhoneUseCase: SearchPhoneUseCase,
    private val getSearchHistoriesUseCase: GetSearchHistoriesUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchScreenState())
    val state = _uiState.asStateFlow()

    init {
        getContacts()
        getSearchHistories()
    }

    private fun getSearchHistories() {
        val entityTypes = listOf("profile", "bankAccount", "personalTaxProfile", "businessTaxProfile")
        
        viewModelScope.launch {
            entityTypes.forEach { entityType ->
                val request = SearchHistoryRequest(
                    entityType = entityType,
                    page = 0,
                    pageSize = 10
                )
                
                getSearchHistoriesUseCase.execute(request)
                    .onSuccess { response ->
                        android.util.Log.d("SearchViewModel", "Search histories for $entityType: ${response.data?.content?.size ?: 0} items")
                        
                        // Cập nhật state dựa trên entityType
                        when (entityType) {
                            "profile" -> {
                                _uiState.update { 
                                    it.copy(profileHistories = response.data?.content ?: emptyList())
                                }
                            }
                            "bankAccount" -> {
                                _uiState.update { 
                                    it.copy(bankAccountHistories = response.data?.content ?: emptyList())
                                }
                            }
                            "personalTaxProfile" -> {
                                _uiState.update { 
                                    it.copy(personalTaxHistories = response.data?.content ?: emptyList())
                                }
                            }
                            "businessTaxProfile" -> {
                                _uiState.update { 
                                    it.copy(businessTaxHistories = response.data?.content ?: emptyList())
                                }
                            }
                        }
                    }
                    .onFailure { error ->
                        android.util.Log.e("SearchViewModel", "Error getting search histories for $entityType: ${error.message}", error)
                    }
            }
        }
    }

    fun getContacts() {
        val privateCursor =
            context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            val allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }

            _uiState.update { it.copy(allContacts = allContacts) }

        }
    }

    fun getMatchingContacts(query: String) {
        val cleanedQuery = query.replace(" ", "")
        val matches = if (cleanedQuery.isBlank()) {
            emptyList()
        } else {
            _uiState.value.allContacts.filter { contact ->
                contact.phoneNumbers.any { phone ->
                    phone.value.contains(cleanedQuery)
                }
            }
        }
        _uiState.update { it.copy(matchingContacts = matches) }
    }

    fun onEvent(event: SearchScreenEvent) {
        when (event) {
            is SearchScreenEvent.NavigateToSearch -> {

            }
            is SearchScreenEvent.NavigateBack -> {

            }
            is SearchScreenEvent.OnSegmentSelected -> {
                _uiState.update { it.copy(selectedSegment = event.seg) }
            }
            is SearchScreenEvent.OnSearchQueryChange -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                if(_uiState.value.selectedSegment==Seg.PHONE_NUMBER){
                    getMatchingContacts(event.query)
                }
            }
            is SearchScreenEvent.OnSearchPhone -> {
                searchPhoneNumbers()
            }
        }
    }

    private fun searchPhoneNumbers() {
        val currentState = _uiState.value
//        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            
            val request = SearchPhoneNumberRequest(
                phoneNumber = currentState.searchQuery
            )
            
            searchPhoneUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            searchResults = response.data?.content ?: emptyList(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            searchResults = emptyList(),
                            errorMessage = error.message ?: "Đã xảy ra lỗi"
                        )
                    }
                }
        }
    }
}