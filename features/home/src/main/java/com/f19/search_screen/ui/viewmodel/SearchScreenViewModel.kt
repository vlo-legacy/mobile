package com.f19.search_screen.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.domain.usecase.search.GetSearchHistoriesUseCase
import com.f19.domain.usecase.search.SearchBankAccountUseCase
import com.f19.domain.usecase.search.SearchPhoneUseCase
import com.f19.domain.usecase.search.SearchBusinessTaxUseCase
import com.f19.domain.usecase.search.SearchPersonalTaxUseCase
import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchPersonalTaxRequest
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
    private val searchBankAccountUseCase: SearchBankAccountUseCase,
    private val searchPersonalTaxUseCase: SearchPersonalTaxUseCase,
    private val searchBusinessTaxUseCase: SearchBusinessTaxUseCase,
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
        val entityTypes =
            listOf("profile", "bankAccount", "personalTaxProfile", "businessTaxProfile")

        viewModelScope.launch {
            entityTypes.forEach { entityType ->
                val request = SearchHistoryRequest(
                    entityType = entityType,
                    page = 0,
                    pageSize = 10
                )

                getSearchHistoriesUseCase.execute(request)
                    .onSuccess { response ->
                        android.util.Log.d(
                            "SearchViewModel",
                            "Search histories for $entityType: ${response.data?.content?.size ?: 0} items"
                        )


                        when (entityType) {
                            "profile" -> {
                                _uiState.update {
                                    it.copy(
                                        profileHistories = response.data?.content ?: emptyList()
                                    )
                                }
                                Log.d("khoa", _uiState.value.profileHistories.toString())
                            }

                            "bankAccount" -> {
                                _uiState.update {
                                    it.copy(
                                        bankAccountHistories = response.data?.content ?: emptyList()
                                    )
                                }
                            }

                            "personalTaxProfile" -> {
                                _uiState.update {
                                    it.copy(
                                        personalTaxHistories = response.data?.content ?: emptyList()
                                    )
                                }
                            }

                            "businessTaxProfile" -> {
                                _uiState.update {
                                    it.copy(
                                        businessTaxHistories = response.data?.content ?: emptyList()
                                    )
                                }
                            }
                        }
                    }
                    .onFailure { error ->
                        android.util.Log.e(
                            "SearchViewModel",
                            "Error getting search histories for $entityType: ${error.message}",
                            error
                        )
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
                _uiState.update { it.copy(selectedSegment = event.seg, errorMessage = null) }
            }

            is SearchScreenEvent.OnSearchQueryChange -> {
                _uiState.update {
                    it.copy(
                                            searchQuery = event.query,
                    errorMessage = null,
                    searchPhoneResults = emptyList(), // Xóa kết quả tìm kiếm cũ khi thay đổi query
                    searchBankAccountResults = emptyList(), // Xóa kết quả STK cũ
                    searchPersonalTaxResults = emptyList(), // Xóa kết quả MST cá nhân cũ
                    searchBusinessTaxResults = emptyList() // Xóa kết quả MST doanh nghiệp cũ
                    )
                }
                if (_uiState.value.selectedSegment == Seg.PHONE_NUMBER) {
                    getMatchingContacts(event.query)
                }
            }

            is SearchScreenEvent.OnSearchPhone -> {
                searchPhoneNumbers()
            }

            is SearchScreenEvent.OnSearchSTK -> {
                searchSTK()
            }

            is SearchScreenEvent.OnSearchPersonalTaxIdentificationNumber -> {
                searchPersonalTaxIdentificationNumber()
            }

            is SearchScreenEvent.OnSearchBusinessTaxIdentificationNumber -> {
                searchBusinessTaxIdentificationNumber()
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun searchSTK() {
        val currentState = _uiState.value
        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val request = SearchBankAccountRequest(
                accountNumber = currentState.searchQuery
            )

            searchBankAccountUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            searchBankAccountResults = response.data?.content ?: emptyList(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            searchBankAccountResults = emptyList(),
                            errorMessage = error.message ?: "Đã xảy ra lỗi"
                        )
                    }
                }
        }
    }

    private fun searchPersonalTaxIdentificationNumber() {
        val currentState = _uiState.value
        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            
            val request = SearchPersonalTaxRequest(
                keySearch = currentState.searchQuery
            )
            
            searchPersonalTaxUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            searchPersonalTaxResults = response.data?.content ?: emptyList(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            searchPersonalTaxResults = emptyList(),
                            errorMessage = error.message ?: "Đã xảy ra lỗi"
                        )
                    }
                }
        }
    }

    private fun searchBusinessTaxIdentificationNumber() {
        val currentState = _uiState.value
        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            
            val request = SearchBusinessTaxRequest(
                keySearch = currentState.searchQuery
            )
            
            searchBusinessTaxUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            searchBusinessTaxResults = response.data?.content ?: emptyList(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            searchBusinessTaxResults = emptyList(),
                            errorMessage = error.message ?: "Đã xảy ra lỗi"
                        )
                    }
                }
        }
    }

    private fun searchPhoneNumbers() {
        val currentState = _uiState.value
        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Chuyển đổi số điện thoại sang định dạng có mã quốc gia
            val formattedPhoneNumber = formatPhoneNumber(currentState.searchQuery)

            val request = SearchPhoneNumberRequest(
                phoneNumber = formattedPhoneNumber
            )

            searchPhoneUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            searchPhoneResults = response.data?.content ?: emptyList(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            searchPhoneResults = emptyList(),
                            errorMessage = error.message ?: "Đã xảy ra lỗi"
                        )
                    }
                }
        }
    }

    private fun formatPhoneNumber(phoneNumber: String): String {
        val cleanedNumber =
            phoneNumber.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")

        // Nếu số đã có mã quốc gia (+) thì giữ nguyên
        if (cleanedNumber.startsWith("+")) {
            return cleanedNumber
        }

        // Nếu số đã có mã quốc gia (00) thì chuyển thành +
        if (cleanedNumber.startsWith("00")) {
            return "+${cleanedNumber.substring(2)}"
        }

        // Xác định mã quốc gia dựa trên đầu số
        val countryCode = detectCountryCode(cleanedNumber)

        return when {
            countryCode != null -> {
                // Loại bỏ số 0 đầu tiên (nếu có) và thêm mã quốc gia
                val nationalNumber = if (cleanedNumber.startsWith("0")) {
                    cleanedNumber.substring(1)
                } else {
                    cleanedNumber
                }
                "+$countryCode$nationalNumber"
            }
            // Nếu số bắt đầu bằng mã quốc gia nhưng không có dấu +
            cleanedNumber.length >= 10 && isValidCountryCode(cleanedNumber) -> {
                "+$cleanedNumber"
            }

            else -> cleanedNumber
        }
    }

    private fun detectCountryCode(phoneNumber: String): String? {
        // Loại bỏ số 0 đầu tiên để phân tích đầu số
        val numberToAnalyze = if (phoneNumber.startsWith("0")) {
            phoneNumber.substring(1)
        } else {
            phoneNumber
        }

        return when {
            // Việt Nam - đầu số di động
            numberToAnalyze.startsWith("9") || // 09x
                    numberToAnalyze.startsWith("8") || // 08x
                    numberToAnalyze.startsWith("7") || // 07x
                    numberToAnalyze.startsWith("5") || // 05x
                    numberToAnalyze.startsWith("3") || // 03x
                    numberToAnalyze.matches(Regex("^(16|17|18|19).*")) -> "84"

            // Trung Quốc - đầu số di động
            numberToAnalyze.matches(Regex("^(13|14|15|16|17|18|19).*")) && numberToAnalyze.length == 11 -> "86"

            // Hàn Quốc - đầu số di động
            numberToAnalyze.matches(Regex("^(10|11).*")) && numberToAnalyze.length == 10 -> "82"

            // Nhật Bản - đầu số di động
            numberToAnalyze.matches(Regex("^(70|80|90).*")) && numberToAnalyze.length == 10 -> "81"

            // Thái Lan - đầu số di động
            numberToAnalyze.matches(Regex("^(6|8|9).*")) && numberToAnalyze.length == 9 -> "66"

            // Singapore - đầu số di động
            numberToAnalyze.matches(Regex("^(8|9).*")) && numberToAnalyze.length == 8 -> "65"

            // Malaysia - đầu số di động
            numberToAnalyze.matches(Regex("^(10|11|12|13|14|15|16|17|18|19).*")) && numberToAnalyze.length == 9 -> "60"

            // Indonesia - đầu số di động
            numberToAnalyze.matches(Regex("^(8).*")) && numberToAnalyze.length >= 9 -> "62"

            // Philippines - đầu số di động
            numberToAnalyze.matches(Regex("^(9).*")) && numberToAnalyze.length == 10 -> "63"

            // Mỹ/Canada - đầu số di động
            numberToAnalyze.length == 10 && numberToAnalyze.matches(Regex("^[2-9].*")) -> "1"

            else -> null
        }
    }

    private fun isValidCountryCode(phoneNumber: String): Boolean {
        // Kiểm tra xem số có bắt đầu bằng mã quốc gia hợp lệ không
        val commonCountryCodes = listOf(
            "1",
            "7",
            "20",
            "27",
            "30",
            "31",
            "32",
            "33",
            "34",
            "36",
            "39",
            "40",
            "41",
            "43",
            "44",
            "45",
            "46",
            "47",
            "48",
            "49",
            "51",
            "52",
            "53",
            "54",
            "55",
            "56",
            "57",
            "58",
            "60",
            "61",
            "62",
            "63",
            "64",
            "65",
            "66",
            "81",
            "82",
            "84",
            "86",
            "90",
            "91",
            "92",
            "93",
            "94",
            "95",
            "98"
        )

        return commonCountryCodes.any { code ->
            phoneNumber.startsWith(code) && phoneNumber.length >= code.length + 7
        }
    }
}