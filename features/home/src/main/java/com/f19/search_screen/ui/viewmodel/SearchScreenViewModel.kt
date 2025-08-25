package com.f19.search_screen.ui.viewmodel

import android.content.Context
import android.provider.Telephony
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.contacts.Contact
import com.f19.chat.search_message.state.MessageSearchResult
import com.f19.chat.search_message.state.SearchMatchType
import com.f19.domain.usecase.search.GetBankAccountSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetBusinessTaxSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetHotlineSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetPersonalTaxSearchHistoriesUseCase
import com.f19.domain.usecase.search.GetProfileSearchHistoriesUseCase
import com.f19.domain.usecase.search.SearchBankAccountUseCase
import com.f19.domain.usecase.search.SearchBusinessTaxUseCase
import com.f19.domain.usecase.search.SearchHotlineUseCase
import com.f19.domain.usecase.search.SearchPersonalTaxUseCase
import com.f19.domain.usecase.search.SearchPhoneUseCase
import com.f19.model.request.SearchBankAccountRequest
import com.f19.model.request.SearchBusinessTaxRequest
import com.f19.model.request.SearchHistoryRequest
import com.f19.model.request.SearchHotlineRequest
import com.f19.model.request.SearchPersonalTaxRequest
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.PhoneNumberInfo
import com.f19.search_screen.ui.event.SearchScreenEvent
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.state.Seg
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject

@HiltViewModel
class SearchScreenViewModel @Inject constructor(
    private val searchPhoneUseCase: SearchPhoneUseCase,
    private val searchBankAccountUseCase: SearchBankAccountUseCase,
    private val searchPersonalTaxUseCase: SearchPersonalTaxUseCase,
    private val searchBusinessTaxUseCase: SearchBusinessTaxUseCase,
    private val searchHotlineUseCase: SearchHotlineUseCase,
//    private val getSearchHistoriesUseCase: GetSearchHistoriesUseCase,
    private val getProfileSearchHistoriesUseCase: GetProfileSearchHistoriesUseCase,
    private val getPersonalTaxSearchHistoriesUseCase: GetPersonalTaxSearchHistoriesUseCase,
    private val getHotlineSearchHistoriesUseCase: GetHotlineSearchHistoriesUseCase,
    private val getBusinessTaxSearchHistoriesUseCase: GetBusinessTaxSearchHistoriesUseCase,
    private val getBankAccountSearchHistoriesUseCase: GetBankAccountSearchHistoriesUseCase,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchScreenState())
    val state = _uiState.asStateFlow()

    init {
        getContacts()
        getSearchHistories()
    }

    fun getSearchHistories() {
        viewModelScope.launch {
            supervisorScope {
                // Gọi tất cả các API song song
                val profileDeferred = async {
                    val request = SearchHistoryRequest(
                        entityType = "profile",
                        page = 0,
                        pageSize = 10
                    )
                    getProfileSearchHistoriesUseCase.execute(request)
                }

                val personalTaxDeferred = async {
                    val request = SearchHistoryRequest(
                        entityType = "personalTaxProfile",
                        page = 0,
                        pageSize = 10
                    )
                    getPersonalTaxSearchHistoriesUseCase.execute(request)
                }

                val businessTaxDeferred = async {
                    val request = SearchHistoryRequest(
                        entityType = "businessTaxProfile",
                        page = 0,
                        pageSize = 10
                    )
                    getBusinessTaxSearchHistoriesUseCase.execute(request)
                }

                val bankAccountDeferred = async {
                    val request = SearchHistoryRequest(
                        entityType = "bankAccount",
                        page = 0,
                        pageSize = 10
                    )
                    getBankAccountSearchHistoriesUseCase.execute(request)
                }

                val hotlineDeferred = async {
                    val request = SearchHistoryRequest(
                        entityType = "hotline",
                        page = 0,
                        pageSize = 10
                    )
                    getHotlineSearchHistoriesUseCase.execute(request)
                }

                // Xử lý kết quả profile
                profileDeferred.await()
                    .onSuccess { response ->
                        _uiState.update {
                            it.copy(
                                profileHistories = response.data?.content ?: emptyList()
                            )
                        }
                    }
                    .onFailure { error ->
                        Log.e(
                            "SearchViewModel",
                            "Error getting profile search histories: ${error.message}",
                            error
                        )
                    }

                // Xử lý kết quả personal tax
                personalTaxDeferred.await()
                    .onSuccess { response ->
                        _uiState.update {
                            it.copy(
                                personalTaxHistories = response.data?.content ?: emptyList()
                            )
                        }
                    }
                    .onFailure { error ->
                        Log.e(
                            "SearchViewModel",
                            "Error getting personal tax search histories: ${error.message}",
                            error
                        )
                    }

                // Xử lý kết quả business tax
                businessTaxDeferred.await()
                    .onSuccess { response ->
                        _uiState.update {
                            it.copy(
                                businessTaxHistories = response.data?.content ?: emptyList()
                            )
                        }
                    }
                    .onFailure { error ->
                        Log.e(
                            "SearchViewModel",
                            "Error getting business tax search histories: ${error.message}",
                            error
                        )
                    }

                // Xử lý kết quả bank account
                bankAccountDeferred.await()
                    .onSuccess { response ->
                        _uiState.update {
                            it.copy(
                                bankAccountHistories = response.data?.content ?: emptyList()
                            )
                        }
                    }
                    .onFailure { error ->
                        Log.e(
                            "SearchViewModel",
                            "Error getting bank account search histories: ${error.message}",
                            error
                        )
                    }

                // Xử lý kết quả hotline
                hotlineDeferred.await()
                    .onSuccess { response ->
                        _uiState.update {
                            it.copy(
                                hotlineHistories = response.data?.content ?: emptyList()
                            )
                        }
                    }
                    .onFailure { error ->
                        Log.e(
                            "SearchViewModel",
                            "Error getting hotline search histories: ${error.message}",
                            error
                        )
                    }
            }
        }
    }

    // Lấy lịch sử tìm kiếm số điện thoại
    fun getPhoneSearchHistories(page: Int = 0, pageSize: Int = 10) {
        viewModelScope.launch {
            val request = SearchHistoryRequest(
                entityType = "profile",
                page = page,
                pageSize = pageSize
            )

            getProfileSearchHistoriesUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            profileHistories = response.data?.content ?: emptyList()
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(
                        "SearchViewModel",
                        "Error getting phone search histories: ${error.message}",
                        error
                    )
                    _uiState.update {
                        it.copy(errorMessage = "Lỗi khi tải lịch sử số điện thoại")
                    }
                }
        }
    }

    // Lấy lịch sử tìm kiếm tài khoản ngân hàng
    fun getBankAccountSearchHistories(page: Int = 0, pageSize: Int = 10) {
        viewModelScope.launch {
            val request = SearchHistoryRequest(
                entityType = "bankAccount",
                page = page,
                pageSize = pageSize
            )

            getBankAccountSearchHistoriesUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            bankAccountHistories = response.data?.content ?: emptyList()
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(
                        "SearchViewModel",
                        "Error getting bank account search histories: ${error.message}",
                        error
                    )
                    _uiState.update {
                        it.copy(errorMessage = "Lỗi khi tải lịch sử tài khoản ngân hàng")
                    }
                }
        }
    }

    // Lấy lịch sử tìm kiếm hotline
    fun getHotlineSearchHistories(page: Int = 0, pageSize: Int = 10) {
        viewModelScope.launch {
            val request = SearchHistoryRequest(
                entityType = "hotline",
                page = page,
                pageSize = pageSize
            )

            getHotlineSearchHistoriesUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            hotlineHistories = response.data?.content ?: emptyList()
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(
                        "SearchViewModel",
                        "Error getting hotline search histories: ${error.message}",
                        error
                    )
                    _uiState.update {
                        it.copy(errorMessage = "Lỗi khi tải lịch sử hotline")
                    }
                }
        }
    }

    // Lấy lịch sử tìm kiếm MST cá nhân
    fun getPersonalTaxSearchHistories(page: Int = 0, pageSize: Int = 10) {
        viewModelScope.launch {
            val request = SearchHistoryRequest(
                entityType = "personalTaxProfile",
                page = page,
                pageSize = pageSize
            )

            getPersonalTaxSearchHistoriesUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            personalTaxHistories = response.data?.content ?: emptyList()
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(
                        "SearchViewModel",
                        "Error getting personal tax search histories: ${error.message}",
                        error
                    )
                    _uiState.update {
                        it.copy(errorMessage = "Lỗi khi tải lịch sử MST cá nhân")
                    }
                }
        }
    }

    // Lấy lịch sử tìm kiếm MST doanh nghiệp
    fun getBusinessTaxSearchHistories(page: Int = 0, pageSize: Int = 10) {
        viewModelScope.launch {
            val request = SearchHistoryRequest(
                entityType = "businessTaxProfile",
                page = page,
                pageSize = pageSize
            )

            getBusinessTaxSearchHistoriesUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            businessTaxHistories = response.data?.content ?: emptyList()
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(
                        "SearchViewModel",
                        "Error getting business tax search histories: ${error.message}",
                        error
                    )
                    _uiState.update {
                        it.copy(errorMessage = "Lỗi khi tải lịch sử MST doanh nghiệp")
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
        val cleanedQuery = query.replace(" ", "").lowercase()
        val matches = if (cleanedQuery.isBlank()) {
            emptyList()
        } else {
            _uiState.value.allContacts.filter { contact ->
                // Tìm kiếm theo tên (không phân biệt hoa thường)
                val nameMatches = contact.name?.lowercase()?.contains(cleanedQuery) == true

                // Tìm kiếm theo số điện thoại
                val phoneMatches = contact.phoneNumbers.any { phone ->
                    phone.value.replace(" ", "").contains(cleanedQuery)
                }

                // Trả về true nếu tìm thấy theo tên HOẶC số điện thoại
                nameMatches || phoneMatches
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
                        searchBusinessTaxResults = emptyList(), // Xóa kết quả MST doanh nghiệp cũ
                        searchMessageResults = emptyList(), // Xóa kết quả tin nhắn cũ
                        searchHotlineResults = emptyList() // Xóa kết quả hotline cũ
                    )
                }
                if (_uiState.value.selectedSegment == Seg.PHONE_NUMBER) {
                    getMatchingContacts(event.query)
                } else if (_uiState.value.selectedSegment == Seg.SMS) {
                    searchMessagesInDatabase(event.query)
                } else if (_uiState.value.selectedSegment == Seg.ALL) {
                    searchAllOptimized()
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

            is SearchScreenEvent.OnSearchSMS -> {
                searchMessagesInDatabase(_uiState.value.searchQuery)
            }

            is SearchScreenEvent.OnSearchHotline -> {
                searchHotlines()
            }

            is SearchScreenEvent.OnSearchAll -> {
                searchAllOptimized()
            }

            is SearchScreenEvent.OnSearchAllVLo -> {
                searchAllVloOptimized()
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

            val request = if (currentState.searchQuery.all { it.isDigit() } || currentState.searchQuery.startsWith("+")) {
                val formattedPhoneNumber = formatPhoneNumber(currentState.searchQuery)
                SearchPhoneNumberRequest(phoneNumber = formattedPhoneNumber)
            } else {
                SearchPhoneNumberRequest(name = currentState.searchQuery)
            }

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

    private fun searchMessagesInDatabase(query: String) {
        if (query.isBlank()) {
            _uiState.update { it.copy(searchMessageResults = emptyList()) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val results = mutableListOf<MessageSearchResult>()
                val cleanedQuery = query.trim().lowercase()

                // 1. Tìm kiếm theo nội dung tin nhắn
                val messageResults = searchByMessageContent(cleanedQuery)
                results.addAll(messageResults)

                // 2. Tìm kiếm theo tên liên hệ (chỉ lấy tin nhắn mới nhất của mỗi liên hệ)
                val contactNameResults = searchByContactName(cleanedQuery)
                results.addAll(contactNameResults)

                // 3. Tìm kiếm theo số điện thoại (chỉ lấy tin nhắn mới nhất của mỗi số)
                val phoneNumberResults = searchByPhoneNumber(cleanedQuery)
                results.addAll(phoneNumberResults)

                // Loại bỏ trùng lặp và sắp xếp theo thời gian
                val finalResults = results.distinctBy { it.messageId }
                    .sortedByDescending { it.timestamp }
                    .take(100) // Giới hạn 100 kết quả

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        searchMessageResults = finalResults,
                        errorMessage = null
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        searchMessageResults = emptyList(),
                        errorMessage = error.message ?: "Đã xảy ra lỗi khi tìm kiếm tin nhắn"
                    )
                }
            }
        }
    }

    private fun findContactNameByPhoneNumber(phoneNumber: String): String? {
        val cleanedQuery =
            phoneNumber.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")

        return state.value.allContacts.find { contact ->
            contact.phoneNumbers.any { phone ->
                val cleanedPhone =
                    phone.value.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
                cleanedPhone.contains(cleanedQuery) || cleanedQuery.contains(cleanedPhone)
            }
        }?.name
    }

    private fun searchByMessageContent(query: String): List<MessageSearchResult> {
        val results = mutableListOf<MessageSearchResult>()

        val cursor = context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE,
                Telephony.Sms.THREAD_ID
            ),
            "${Telephony.Sms.BODY} LIKE ?",
            arrayOf("%$query%"),
            "${Telephony.Sms.DATE} DESC"
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(Telephony.Sms._ID)
            val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
            val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)
            val threadIdIndex = it.getColumnIndex(Telephony.Sms.THREAD_ID)

            while (it.moveToNext()) {
                val messageId = it.getString(idIndex) ?: ""
                val phoneNumber = it.getString(addressIndex) ?: ""
                val messageBody = it.getString(bodyIndex) ?: ""
                val timestamp = it.getLong(dateIndex)
                val type = it.getInt(typeIndex)
                val threadId = it.getLong(threadIdIndex)
                val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT

                val contactName = findContactNameByPhoneNumber(phoneNumber)

                results.add(
                    MessageSearchResult(
                        messageId = messageId,
                        messageBody = messageBody,
                        phoneNumber = phoneNumber,
                        contactName = contactName,
                        timestamp = timestamp,
                        threadId = threadId,
                        isSent = isSent,
                        searchMatchType = SearchMatchType.MESSAGE_CONTENT
                    )
                )
            }
        }

        return results
    }

    private fun searchByContactName(query: String): List<MessageSearchResult> {
        val results = mutableListOf<MessageSearchResult>()

        // Tìm các liên hệ có tên chứa query
        val matchingContacts = _uiState.value.allContacts.filter { contact ->
            contact.name.lowercase().contains(query)
        }

        // Với mỗi liên hệ tìm thấy, chỉ lấy tin nhắn MỚI NHẤT (không lặp lại)
        matchingContacts.forEach { contact ->
            // Tìm tin nhắn mới nhất của liên hệ này
            val cursor = context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(
                    Telephony.Sms._ID,
                    Telephony.Sms.ADDRESS,
                    Telephony.Sms.BODY,
                    Telephony.Sms.DATE,
                    Telephony.Sms.TYPE,
                    Telephony.Sms.THREAD_ID
                ),
                "${Telephony.Sms.ADDRESS} IN (${contact.phoneNumbers.joinToString(",") { "'${it.value}'" }})",
                null,
                "${Telephony.Sms.DATE} DESC"
            )

            cursor?.use {
                val idIndex = it.getColumnIndex(Telephony.Sms._ID)
                val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
                val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
                val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)
                val threadIdIndex = it.getColumnIndex(Telephony.Sms.THREAD_ID)

                // Chỉ lấy tin nhắn đầu tiên (mới nhất) của mỗi liên hệ
                if (it.moveToFirst()) {
                    val messageId = it.getString(idIndex) ?: ""
                    val phoneNumber = it.getString(addressIndex) ?: ""
                    val messageBody = it.getString(bodyIndex) ?: ""
                    val timestamp = it.getLong(dateIndex)
                    val type = it.getInt(typeIndex)
                    val threadId = it.getLong(threadIdIndex)
                    val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT

                    results.add(
                        MessageSearchResult(
                            messageId = messageId,
                            messageBody = messageBody,
                            phoneNumber = phoneNumber,
                            contactName = contact.name,
                            timestamp = timestamp,
                            threadId = threadId,
                            isSent = isSent,
                            searchMatchType = SearchMatchType.CONTACT_NAME
                        )
                    )
                }
            }
        }

        return results
    }

    private fun searchByPhoneNumber(query: String): List<MessageSearchResult> {
        val results = mutableListOf<MessageSearchResult>()

        // Tìm kiếm theo số điện thoại (chính xác hoặc một phần)
        val cursor = context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE,
                Telephony.Sms.THREAD_ID
            ),
            "${Telephony.Sms.ADDRESS} LIKE ?",
            arrayOf("%$query%"),
            "${Telephony.Sms.DATE} DESC"
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(Telephony.Sms._ID)
            val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)
            val typeIndex = it.getColumnIndex(Telephony.Sms.TYPE)
            val threadIdIndex = it.getColumnIndex(Telephony.Sms.THREAD_ID)

            // Sử dụng Set để theo dõi số điện thoại đã xử lý
            val processedPhoneNumbers = mutableSetOf<String>()

            while (it.moveToNext()) {
                val phoneNumber = it.getString(addressIndex) ?: ""

                // Chỉ xử lý số điện thoại chưa được xử lý (tránh trùng lặp)
                if (!processedPhoneNumbers.contains(phoneNumber)) {
                    processedPhoneNumbers.add(phoneNumber)

                    val messageId = it.getString(idIndex) ?: ""
                    val messageBody = it.getString(bodyIndex) ?: ""
                    val timestamp = it.getLong(dateIndex)
                    val type = it.getInt(typeIndex)
                    val threadId = it.getLong(threadIdIndex)
                    val isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT

                    val contactName = findContactNameByPhoneNumber(phoneNumber)

                    results.add(
                        MessageSearchResult(
                            messageId = messageId,
                            messageBody = messageBody,
                            phoneNumber = phoneNumber,
                            contactName = contactName,
                            timestamp = timestamp,
                            threadId = threadId,
                            isSent = isSent,
                            searchMatchType = SearchMatchType.PHONE_NUMBER
                        )
                    )
                }
            }
        }

        return results
    }

    private fun searchHotlines() {
        val currentState = _uiState.value
        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Kiểm tra xem searchQuery là chuỗi số hay chuỗi ký tự
            val isNumeric =
                currentState.searchQuery.all { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }

            val request = if (isNumeric) {
                // Nếu là chuỗi số (có thể chứa ký tự đặc biệt của số điện thoại)
                SearchHotlineRequest(
                    phoneNumber = currentState.searchQuery,
                    page = 0,
                    pageSize = 10
                )
            } else {
                // Nếu là chuỗi ký tự (tên hotline)
                SearchHotlineRequest(
                    name = currentState.searchQuery,
                    page = 0,
                    pageSize = 10
                )
            }

            searchHotlineUseCase.execute(request)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            searchHotlineResults = response.data?.content ?: emptyList(),
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            searchHotlineResults = emptyList(),
                            errorMessage = error.message ?: "Đã xảy ra lỗi"
                        )
                    }
                }
        }
    }

    // Data class để lưu kết quả tất cả API calls
    private data class SearchAllResultsOffline(
        val matchingContacts: Result<List<Contact>>,
        val messageResult: Result<List<MessageSearchResult>>,
//        val hotlineResult: Result<List<com.f19.model.response.HotlineInfo>>,
//        val stkResult: Result<List<com.f19.model.response.BankAccountInfo>>,
//        val personalTaxResult: Result<List<com.f19.model.response.TaxInfo>>,
//        val businessTaxResult: Result<List<com.f19.model.response.BusinessTaxInfo>>
    )

    private data class SearchAllResultsOnline(
//        val matchingContacts: Result<List<Contact>>,
//        val messageResult: Result<List<MessageSearchResult>>,
        val phoneResult: Result<List<PhoneNumberInfo>>,
        val hotlineResult: Result<List<com.f19.model.response.HotlineInfo>>,
        val stkResult: Result<List<com.f19.model.response.BankAccountInfo>>,
        val personalTaxResult: Result<List<com.f19.model.response.TaxInfo>>,
        val businessTaxResult: Result<List<com.f19.model.response.BusinessTaxInfo>>,
    )

    private fun searchAllVloOptimized() {
        val currentState = _uiState.value
        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                // Chạy tất cả API calls song song
                val results = coroutineScope {
                    val phoneNumber = async { searchPhoneNumbersAsync() }
                    val hotlineDeferred = async { searchHotlinesAsync() }
                    val stkDeferred = async { searchSTKAsync() }
                    val personalTaxDeferred = async { searchPersonalTaxIdentificationNumberAsync() }
                    val businessTaxDeferred = async { searchBusinessTaxIdentificationNumberAsync() }

                    SearchAllResultsOnline(
                        phoneResult = phoneNumber.await(),
                        hotlineResult = hotlineDeferred.await(),
                        stkResult = stkDeferred.await(),
                        personalTaxResult = personalTaxDeferred.await(),
                        businessTaxResult = businessTaxDeferred.await()
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        searchPhoneResults = results.phoneResult.getOrNull() ?: emptyList(),
                        searchHotlineResults = results.hotlineResult.getOrNull() ?: emptyList(),
                        searchBankAccountResults = results.stkResult.getOrNull() ?: emptyList(),
                        searchPersonalTaxResults = results.personalTaxResult.getOrNull() ?: emptyList(),
                        searchBusinessTaxResults = results.businessTaxResult.getOrNull() ?: emptyList(),
                        errorMessage = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Có lỗi xảy ra khi tìm kiếm"
                    )
                }
            }
        }
    }

    // Hàm tối ưu hóa search all - chạy tất cả API calls song song
    private fun searchAllOptimized() {
        val currentState = _uiState.value
        if (currentState.searchQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                // Chạy tất cả API calls song song
                val results = coroutineScope {
                    val phoneDeferred = async { getMatchingContactsAsync() }
                    val messageDeferred = async { searchMessagesInDatabaseAsync(currentState.searchQuery) }
//                    val hotlineDeferred = async { searchHotlinesAsync() }
//                    val stkDeferred = async { searchSTKAsync() }
//                    val personalTaxDeferred = async { searchPersonalTaxIdentificationNumberAsync() }
//                    val businessTaxDeferred = async { searchBusinessTaxIdentificationNumberAsync() }

                    // Đợi tất cả hoàn thành
                    SearchAllResultsOffline(
                        matchingContacts = phoneDeferred.await(),
                        messageResult = messageDeferred.await(),
//                        hotlineResult = hotlineDeferred.await(),
//                        stkResult = stkDeferred.await(),
//                        personalTaxResult = personalTaxDeferred.await(),
//                        businessTaxResult = businessTaxDeferred.await()
                    )
                }

                // Cập nhật state với tất cả kết quả
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        matchingContacts = results.matchingContacts.getOrNull() ?: emptyList(),
                        searchMessageResults = results.messageResult.getOrNull() ?: emptyList(),
//                        searchHotlineResults = results.hotlineResult.getOrNull() ?: emptyList(),
//                        searchBankAccountResults = results.stkResult.getOrNull() ?: emptyList(),
//                        searchPersonalTaxResults = results.personalTaxResult.getOrNull() ?: emptyList(),
//                        searchBusinessTaxResults = results.businessTaxResult.getOrNull() ?: emptyList(),
                        errorMessage = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Có lỗi xảy ra khi tìm kiếm"
                    )
                }
            }
        }
    }

    private suspend fun getMatchingContactsAsync(): Result<List<Contact>> {
        return try {
            val searchQuery = _uiState.value.searchQuery
            val cleanedQuery = searchQuery.replace(" ", "").lowercase()

            val matches = if (cleanedQuery.isBlank()) {
                emptyList()
            } else {
                _uiState.value.allContacts
                    .mapNotNull { contact ->
                        val nameMatch = contact.name?.lowercase()?.let { name ->
                            when {
                                name.startsWith(cleanedQuery) -> 3 // Khớp từ đầu tên - ưu tiên cao nhất
                                name.contains(" $cleanedQuery") -> 2 // Khớp từ đầu của từ trong tên
                                name.contains(cleanedQuery) -> 1 // Khớp bất kỳ đâu trong tên
                                else -> 0
                            }
                        } ?: 0

                        val phoneMatch = contact.phoneNumbers.maxOfOrNull { phone ->
                            val cleanPhone = phone.value.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
                            when {
                                cleanPhone.startsWith(cleanedQuery) -> 2 // Khớp từ đầu số - ưu tiên cao
                                cleanPhone.contains(cleanedQuery) -> 1 // Khớp bất kỳ đâu trong số
                                else -> 0
                            }
                        } ?: 0

                        val maxScore = maxOf(nameMatch, phoneMatch)
                        if (maxScore > 0) {
                            Pair(contact, maxScore)
                        } else null
                    }
                    .sortedByDescending { it.second } // Sắp xếp theo điểm khớp giảm dần
                    .take(5) // Lấy 5 kết quả đầu tiên
                    .map { it.first } // Chỉ lấy contact, bỏ điểm
            }
            Result.success(matches)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Các hàm async riêng biệt cho từng loại search
    private suspend fun searchPhoneNumbersAsync(): Result<List<PhoneNumberInfo>> {
        return try {
            val currentState = _uiState.value
            val request = SearchPhoneNumberRequest(phoneNumber = currentState.searchQuery)
            val response = searchPhoneUseCase.execute(request)
            response.map { it.data?.content ?: emptyList() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun searchMessagesInDatabaseAsync(query: String): Result<List<MessageSearchResult>> {
        return try {
            val results = mutableListOf<Pair<MessageSearchResult, Int>>()
            val cleanedQuery = query.lowercase()

            val cursor = context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(
                    Telephony.Sms._ID,
                    Telephony.Sms.ADDRESS,
                    Telephony.Sms.BODY,
                    Telephony.Sms.DATE,
                    Telephony.Sms.THREAD_ID,
                    Telephony.Sms.TYPE
                ),
                "${Telephony.Sms.BODY} LIKE ? OR ${Telephony.Sms.ADDRESS} LIKE ?",
                arrayOf("%$query%", "%$query%"),
                "${Telephony.Sms.DATE} DESC LIMIT 50"
            )

            cursor?.use { c ->
                val idIndex = c.getColumnIndex(Telephony.Sms._ID)
                val bodyIndex = c.getColumnIndex(Telephony.Sms.BODY)
                val addressIndex = c.getColumnIndex(Telephony.Sms.ADDRESS)
                val dateIndex = c.getColumnIndex(Telephony.Sms.DATE)
                val threadIdIndex = c.getColumnIndex(Telephony.Sms.THREAD_ID)
                val typeIndex = c.getColumnIndex(Telephony.Sms.TYPE)

                // Kiểm tra các index hợp lệ
                if (idIndex >= 0 && bodyIndex >= 0 && addressIndex >= 0 &&
                    dateIndex >= 0 && threadIdIndex >= 0 && typeIndex >= 0
                ) {

                    while (c.moveToNext()) {
                        val messageId = c.getLong(idIndex).toString()
                        val body = c.getString(bodyIndex) ?: ""
                        val address = c.getString(addressIndex) ?: ""
                        val date = c.getLong(dateIndex)
                        val threadId = c.getLong(threadIdIndex)
                        val type = c.getInt(typeIndex)

                        // Tính điểm khớp cho nội dung tin nhắn
                        val bodyLower = body.lowercase()
                        val contentScore = when {
                            bodyLower.startsWith(cleanedQuery) -> 4 // Khớp từ đầu nội dung - ưu tiên cao nhất
                            bodyLower.contains(" $cleanedQuery ") -> 3 // Khớp từ hoàn chỉnh trong nội dung
                            bodyLower.contains(" $cleanedQuery") || bodyLower.contains("$cleanedQuery ") -> 2 // Khớp từ đầu/cuối từ
                            bodyLower.contains(cleanedQuery) -> 1 // Khớp bất kỳ đâu trong nội dung
                            else -> 0
                        }

                        // Tính điểm khớp cho số điện thoại
                        val phoneScore = when {
                            address.replace(" ", "").replace("-", "").contains(cleanedQuery.replace(" ", "")) -> 2
                            else -> 0
                        }

                        val totalScore = contentScore + phoneScore

                        if (totalScore > 0) {
                            val searchMatchType = when {
                                contentScore > phoneScore -> SearchMatchType.MESSAGE_CONTENT
                                phoneScore > 0 -> SearchMatchType.PHONE_NUMBER
                                else -> SearchMatchType.MESSAGE_CONTENT
                            }

                            val messageResult = MessageSearchResult(
                                messageId = messageId,
                                messageBody = body,
                                phoneNumber = address,
                                contactName = null, // Có thể lookup từ contacts sau
                                timestamp = date,
                                threadId = threadId,
                                isSent = type == Telephony.Sms.MESSAGE_TYPE_SENT,
                                searchMatchType = searchMatchType
                            )

                            results.add(Pair(messageResult, totalScore))
                        }
                    }
                }
            }

            // Sắp xếp theo điểm khớp giảm dần, sau đó theo thời gian mới nhất, và lấy 5 kết quả đầu tiên
            val sortedResults = results
                .sortedWith(compareByDescending<Pair<MessageSearchResult, Int>> { it.second }
                    .thenByDescending { it.first.timestamp })
                .take(5)
                .map { it.first }

            Result.success(sortedResults)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun searchHotlinesAsync(): Result<List<com.f19.model.response.HotlineInfo>> {
        return try {
            val currentState = _uiState.value
            val isNumeric =
                currentState.searchQuery.all { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }
            val request = if (isNumeric) {
                // Nếu là chuỗi số (có thể chứa ký tự đặc biệt của số điện thoại)
                SearchHotlineRequest(
                    phoneNumber = currentState.searchQuery,
                    page = 0,
                    pageSize = 10
                )
            } else {
                // Nếu là chuỗi ký tự (tên hotline)
                SearchHotlineRequest(
                    name = currentState.searchQuery,
                    page = 0,
                    pageSize = 10
                )
            }
            val response = searchHotlineUseCase.execute(request)
            response.map { it.data?.content ?: emptyList() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun searchSTKAsync(): Result<List<com.f19.model.response.BankAccountInfo>> {
        return try {
            val currentState = _uiState.value
            val request = SearchBankAccountRequest(accountNumber = currentState.searchQuery)
            val response = searchBankAccountUseCase.execute(request)
            response.map { it.data?.content ?: emptyList() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun searchPersonalTaxIdentificationNumberAsync(): Result<List<com.f19.model.response.TaxInfo>> {
        return try {
            val currentState = _uiState.value
            val request = SearchPersonalTaxRequest(keySearch = currentState.searchQuery)
            val response = searchPersonalTaxUseCase.execute(request)
            response.map { it.data?.content ?: emptyList() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun searchBusinessTaxIdentificationNumberAsync(): Result<List<com.f19.model.response.BusinessTaxInfo>> {
        return try {
            val currentState = _uiState.value
            val request = SearchBusinessTaxRequest(keySearch = currentState.searchQuery)
            val response = searchBusinessTaxUseCase.execute(request)
            response.map { it.data?.content ?: emptyList() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}