package com.f19.search_phone_detail.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Telephony
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.CallUtils
import com.f19.call.model.Events
import com.f19.chat.create_message.viewmodel.NewConversationHelper
import com.f19.domain.usecase.call.GetProfileByUserIdUseCase
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.domain.usecase.contact.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.GetPhoneReportCountUseCase
import com.f19.domain.usecase.contact.RemoveFavoriteContactUseCase
import com.f19.domain.usecase.search.AcceptContactRequestUseCase
import com.f19.domain.usecase.search.CancelContactRequestUseCase
import com.f19.domain.usecase.search.CreateSearchHistoryUseCase
import com.f19.domain.usecase.search.SendContactRequestUseCase
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.model.ContactLocal
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
import com.f19.model.request.SearchHistoryRequestHelper
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.search_phone_detail.ui.state.SearchPhoneDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus

@HiltViewModel
class SearchPhoneDetailViewModel @Inject constructor(
    private val createSearchHistoryUseCase: CreateSearchHistoryUseCase,
    private val getProfileByUserIdUseCase: GetProfileByUserIdUseCase,
    private val sendContactRequestUseCase: SendContactRequestUseCase,
    private val cancelContactRequestUseCase: CancelContactRequestUseCase,
    private val viewProfileUseCase: ViewProfileUseCase,
    private val removeFavoriteContactUseCase:RemoveFavoriteContactUseCase,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val getPhoneReportCountUseCase: GetPhoneReportCountUseCase,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchPhoneDetailState())
    val state = _uiState.asStateFlow()

    fun init(phoneInfo: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity?) {
        phoneInfo?.let { info ->
            _uiState.update { it.copy(phoneInfo = info) }
            if(info.number.isBlank()) {
                getProfileByUserId(info.user_id)
            }
            else{
                savePhoneNumberToHistory(info)
                getProfile(info.number!!)
                getReportCount(info.number!!)
            }
        }
    }

    private fun getProfile(phone: String) {
//        val isInContacts = context.isPhoneInContacts(phone)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true,) }

            viewProfileUseCase.execute(phone,true)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            dataViewProfile = response.data,
                            isLoading = false,
                            successMessage = response.message
                        )
                    }
                }
                .onFailure { ex ->
                    Log.e("ViewProfile", "Failed to fetch profile for phone: $phone", ex)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = ex.message ?: "Failed to load profile"
                        )
                    }
                }
        }
    }

    private fun getProfileByUserId(userId: String){
        viewModelScope.launch {
            _uiState.update { it.copy( errorMessage = null, successMessage = null) }

            getProfileByUserIdUseCase.execute(userId)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            ukPhoneInfo = response.data,
                            successMessage = "Lấy thông tin profile thành công"
                        ) 
                    }
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            errorMessage = exception.message ?: "Có lỗi xảy ra khi lấy thông tin profile"
                        ) 
                    }
                }
        }
    }

    private fun savePhoneNumberToHistory(phoneNumberInfo: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null, successMessage = null) }

            try {
                val request = SearchHistoryRequestHelper.createPhoneNumberHistory(
                    phoneNumberInfo = phoneNumberInfo
                )

                val result = createSearchHistoryUseCase.execute(request)
                result.fold(
                    onSuccess = { response ->
                        _uiState.update { 
                            it.copy(
                                successMessage = "Đã lưu vào lịch sử tìm kiếm"
                            )
                        }
                        EventBus.getDefault().post(Events.RefreshSearchProfileHistory)
                    },
                    onFailure = { exception ->
                        _uiState.update { 
                            it.copy(
                                errorMessage = exception.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        errorMessage = e.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun sendContactRequest(targetId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            
            sendContactRequestUseCase.execute(targetId)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Gửi yêu cầu liên lạc thành công"
                        ) 
                    }
                    // Refresh profile data sau khi gửi yêu cầu
                    getProfileByUserId(targetId)
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Có lỗi xảy ra khi gửi yêu cầu liên lạc"
                        ) 
                    }
                }
        }
    }

    fun cancelContactRequest(targetId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            
            cancelContactRequestUseCase.execute(targetId)
                .onSuccess { response ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Hủy yêu cầu liên lạc thành công"
                        ) 
                    }
                    // Refresh profile data sau khi hủy yêu cầu
                    getProfileByUserId(targetId)
                }
                .onFailure { exception ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Có lỗi xảy ra khi hủy yêu cầu liên lạc"
                        ) 
                    }
                }
        }
    }

    fun callHandle(number: String) {
        CallUtils.handleCall(
            context = context,
            number = number,
            onShowSimSelection = { simAccounts, phoneNumber ->
                _uiState.update { it.copy(simAccounts = simAccounts) }
                _uiState.update {
                    it.copy(
                        showSelectSim = true,
                    )
                }
            },
            defaultSimIndex = context.baseConfig.useMainSIM
        )
    }

    fun navigateToConversationWithCallback(
        phoneNumber: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            android.util.Log.d("ViewProfileScreenViewModel", "Handling navigation with callback for phone: $phoneNumber")

            // Kiểm tra quyền truy cập SMS
            if (!hasSmsPermission()) {
                android.util.Log.e("ViewProfileScreenViewModel", "No SMS permission")
                onError("Cần quyền truy cập SMS để gửi tin nhắn")
                return@launch
            }

            val threadId = getOrCreateThreadId(phoneNumber)
            if (threadId != 0L) {
                android.util.Log.d("ViewProfileScreenViewModel", "Successfully got threadId: $threadId")
                // Lưu phoneNumber để MessageViewModel có thể sử dụng cho cuộc trò chuyện mới
                NewConversationHelper.setPhoneNumberForThread(threadId, phoneNumber)

                // Gọi callback thành công
                onSuccess(threadId)
            } else {
                android.util.Log.e("ViewProfileScreenViewModel", "Failed to get threadId for $phoneNumber")
                onError("Không thể tạo cuộc trò chuyện cho số điện thoại này")
            }
        }
    }

    fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun getOrCreateThreadId(phoneNumber: String): Long {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("ViewProfileScreenViewModel", "Getting or creating threadId for phone: $phoneNumber")
                val threadId = Telephony.Threads.getOrCreateThreadId(context, phoneNumber)
                android.util.Log.d("ViewProfileScreenViewModel", "Successfully got threadId: $threadId")
                threadId
            } catch (e: Exception) {
                android.util.Log.e("ViewProfileScreenViewModel", "Failed to get threadId for $phoneNumber", e)
                0L
            }
        }
    }

    fun removeFavoriteVloContact(phone: String? = null,){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {

                removeFavoriteContactUseCase.execute(phone.toString()).onSuccess { response ->


                    favoriteContactLocalRepository.removeFavoriteContactByPhone(phone.toString().toStandardPhoneNumberWithPlus())

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isFavourite = !_uiState.value.isFavourite,
                            successMessage = response.message
                        )
                    }
                }.onFailure { ex ->
                    Log.e("createFavoriteContact", "Failed to create favorite contact", ex)
                    _uiState.update { it.copy(isLoading = false, errorMessage = ex.message) }
                }
            } catch (e: Exception) {
                Log.e("createFavoriteContact", "Exception creating favorite contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun createFavoriteVloContact(
        phone: String? = null,
        fileAs: String? = null,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val request = CreateContactRequest(
                    contactId = phone,
                    primaryPhone = phone,
                    fileAs = fileAs,
                )

                createFavoriteContactUseCase.execute(request).onSuccess { response ->
                    Log.d(
                        "createFavoriteContact",
                        "Successfully created favorite contact: ${response.data.name}"
                    )

                    val favorite=ContactLocal(
                        id = response.data.id ?: "",
                        name = response.data.name ?: "",
                        phoneNumbers = response.data.phone?.toStandardPhoneNumberWithPlus().toString(),
                        photoUri = null,
                        starred = 1,
                        lookupKey = null,
                        contactId = 0
                    )

                    // Refresh danh sách favorite contacts từ local DB
                    favoriteContactLocalRepository.insertFavoriteContact(favorite)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isFavourite = !_uiState.value.isFavourite,
                            successMessage = response.message
                        )
                    }
                }.onFailure { ex ->
                    Log.e("createFavoriteContact", "Failed to create favorite contact", ex)
                    _uiState.update { it.copy(isLoading = false, errorMessage = ex.message) }
                }
            } catch (e: Exception) {
                Log.e("createFavoriteContact", "Exception creating favorite contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun removeBlockedContact(phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                getBlockedContactsUseCase.removeBlockedContact(phone).onSuccess { response ->
                    Log.d("removeBlockedContact", "Successfully removed blocked contact: $phone")


                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isBlock = !it.isBlock,
                            successMessage = response.message// Trigger UI update
                        )
                    }
                }.onFailure { ex ->
                    Log.e("removeBlockedContact", "Failed to remove blocked contact: $phone", ex)
                    _uiState.update { it.copy(isLoading = false, errorMessage = ex.message) }
                }
            } catch (e: Exception) {
                Log.e("removeBlockedContact", "Exception removing blocked contact: $phone", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun createBlockedVloContact(
        name: String? = null,
        phone: String? = null,
        address: String? = null,
        company: String? = null,
        birthday: String? = null,
        email: String? = null,
        note: String? = null,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val request = CreateBlockContactRequest(
                    primaryPhone = phone?.toStandardPhoneNumber(),
                    fileAs = name
                )

                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->
                    Log.d(
                        "createBlockedContact",
                        "Successfully created blocked contact: ${response.data.fileAs}"
                    )

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isBlock = !_uiState.value.isBlock,
                            successMessage = response.message
                        )
                    }
                }.onFailure { ex ->
                    Log.e("createBlockedContact", "Failed to create blocked contact", ex)
                    _uiState.update { it.copy(isLoading = false, errorMessage = ex.message) }
                }
            } catch (e: Exception) {
                Log.e("createBlockedContact", "Exception creating blocked contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun getReportCount(phone: String) {
        viewModelScope.launch {
            getPhoneReportCountUseCase.execute(phone)
                .onSuccess { res ->
                    val count = res.data?.content ?: 0
                    _uiState.update { it.copy(reportCount = count) }
                }
                .onFailure { ex ->
                    Log.e("ViewProfile", "Failed to fetch report count for $phone", ex)
                }
        }
    }

    /**
     * Tìm kiếm số điện thoại trên web
     */
    fun searchPhoneOnWeb() {
        val phoneNumber = _uiState.value.dataViewProfile?.phoneNumber ?: ""
        val name = _uiState.value.dataViewProfile?.phoneNumber ?: ""
        
        if (phoneNumber.isBlank()) {
            _uiState.update { 
                it.copy(errorMessage = "Không có số điện thoại để tìm kiếm") 
            }
            return
        }

        try {
            // Tạo query tìm kiếm với số điện thoại và tên (nếu có)
            val searchQuery = if (!name.isNullOrBlank()) {
                "$name $phoneNumber"
            } else {
                phoneNumber
            }
            
            // Encode query để sử dụng trong URL
            val encodedQuery = Uri.encode(searchQuery)
            val searchUrl = "https://www.google.com/search?q=$encodedQuery"
            
            // Tạo Intent để mở trình duyệt
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            
            // Kiểm tra xem có app nào có thể xử lý intent này không
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                _uiState.update { 
                    it.copy(successMessage = "Đang mở tìm kiếm trên web...") 
                }
            } else {
                _uiState.update { 
                    it.copy(errorMessage = "Không tìm thấy trình duyệt web") 
                }
            }
        } catch (e: Exception) {
            Log.e("SearchPhoneDetailViewModel", "Error searching on web", e)
            _uiState.update { 
                it.copy(errorMessage = "Có lỗi xảy ra khi tìm kiếm trên web") 
            }
        }
    }

    /**
     * Chia sẻ số điện thoại
     */
    fun sharePhoneNumber() {
        val phoneNumber = _uiState.value.dataViewProfile?.phoneNumber ?: ""
        val name = _uiState.value.dataViewProfile?.phoneNumber ?: ""
        
        if (phoneNumber.isBlank()) {
            _uiState.update { 
                it.copy(errorMessage = "Không có số điện thoại để chia sẻ") 
            }
            return
        }

        try {
            // Tạo nội dung chia sẻ
            val shareText = if (name.isNotBlank()) {
                "Số điện thoại của $name: $phoneNumber"
            } else {
                "Số điện thoại: $phoneNumber"
            }
            
            // Tạo Intent chia sẻ
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
                putExtra(Intent.EXTRA_SUBJECT, "Chia sẻ số điện thoại")
            }
            
            // Kiểm tra xem có app nào có thể xử lý intent này không
            if (shareIntent.resolveActivity(context.packageManager) != null) {
                // Tạo chooser để user chọn app chia sẻ
                val chooserIntent = Intent.createChooser(shareIntent, "Chia sẻ số điện thoại")
                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooserIntent)
                
                _uiState.update { 
                    it.copy(successMessage = "Đang mở tùy chọn chia sẻ...") 
                }
            } else {
                _uiState.update { 
                    it.copy(errorMessage = "Không tìm thấy ứng dụng chia sẻ") 
                }
            }
        } catch (e: Exception) {
            Log.e("SearchPhoneDetailViewModel", "Error sharing phone number", e)
            _uiState.update { 
                it.copy(errorMessage = "Có lỗi xảy ra khi chia sẻ số điện thoại") 
            }
        }
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showSelectSim = false) }
    }

    fun onSimChosen(simIndex: Int, setDefault: Boolean, pendingNumber: String) {
        CallUtils.onSimChosen(
            context = context,
            simIndex = simIndex,
            setDefault = setDefault,
            pendingNumber = pendingNumber,
            onSaveDefault = { simIndexString ->
                context.baseConfig.useMainSIM = simIndexString
            },
            onDismiss = { onDialogDismiss() }
        )
    }
}