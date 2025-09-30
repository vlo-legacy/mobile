package com.f19.view_profile.ui.viewmodel

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Telephony
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getContactInfo
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.extensions.openOnGoogleSearch
import com.f19.call.extensions.shareNativeModel
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.helpers.CallLogManager
import com.f19.call.helpers.CallUtils
import com.f19.call.helpers.FavoriteContactManager
import com.f19.call.helpers.ViewProfileManager
import com.f19.common.utils.PhoneUtil.formatPhoneToE164
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.call.impl.GetGivenNameUseCase
import com.f19.domain.usecase.call.impl.GetNotSpamFeedbackUseCase
import com.f19.domain.usecase.call.impl.ViewProfileUseCase
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
import com.f19.model.response.ViewProfileDomainEntity
import com.f19.domain.usecase.contact.impl.CreateNotSpamFeedbackUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.impl.GetMyPhoneReportUseCase
import com.f19.domain.usecase.contact.impl.GetPhoneReportCountUseCase
import com.f19.domain.usecase.contact.impl.RemoveFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.SetGivenNameUseCase
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.repository.CallLogLocalRepository
import com.f19.local.repository.CallLogRepository
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.local.repository.ProfileLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.request.SetGivenNameRequest
import com.f19.view_profile.ui.state.ViewProfileScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.toString


@HiltViewModel
class ViewProfileScreenViewModel @Inject constructor(
    private val viewProfileUseCase: ViewProfileUseCase,
    private val callLogRepository: CallLogRepository,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
    private val removeFavoriteContactUseCase: RemoveFavoriteContactUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val getPhoneReportCountUseCase: GetPhoneReportCountUseCase,
    private val setGivenNameUseCase: SetGivenNameUseCase,
    private val createNotSpamFeedbackUseCase: CreateNotSpamFeedbackUseCase,
//    private val getGivenNameUseCase:GetGivenNameUseCase,
    private val getMyPhoneReportUseCase: GetMyPhoneReportUseCase,
    private val profileLocalRepository: ProfileLocalRepository,
    private val getBlockedCountriesUseCase:GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase:GetBlockedSerialPhoneNumbersUseCase,
    private val callLogLocalRepository: CallLogLocalRepository,
    private val apiPhoneCacheLocalRepository: ApiPhoneCacheLocalRepository,
    private val getNotSpamFeedbackUseCase: GetNotSpamFeedbackUseCase,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ViewProfileScreenState())
    val state = _uiState.asStateFlow()

    private var phoneNumber: String = ""

    private val blockedContactManager = BlockedContactManager(context, getBlockedContactsUseCase,getBlockedCountriesUseCase,getBlockedSerialPhoneNumbersUseCase)
    private val favoriteContactManager = FavoriteContactManager(
        context,
        favoriteContactLocalRepository,
        createFavoriteContactUseCase,
        null,
        null,
        removeFavoriteContactUseCase
    )
    private val viewProfileManager = ViewProfileManager(context, viewProfileUseCase,getMyPhoneReportUseCase,profileLocalRepository, apiPhoneCacheLocalRepository,getNotSpamFeedbackUseCase )

    private val callLogManager = CallLogManager(context, callLogLocalRepository)

    suspend fun setPhoneNumber(phone: String) {
        withContext(Dispatchers.IO) {
            val isInFavorites = favoriteContactManager.isPhoneInFavorite(phone)
            val isInBlock = blockedContactManager.isPhoneInBlock(phone)
            _uiState.update { it.copy(isFavourite = isInFavorites, isBlock = isInBlock) }
        }
        phoneNumber = phone
        val isInContacts = context.isPhoneInContacts(phoneNumber)
        val dataPhoneInContact = context.getContactInfo(phoneNumber)
        _uiState.update { it.copy(isInContacts = isInContacts, dataInContact = dataPhoneInContact) }
        if (phone.isNotEmpty()) {
            getProfile(phone)
            if (hasCallLogPermission()) {
                getCallHistory(phone)
            }
            getReportCount(phone.toStandardPhoneNumber())
            checkMyPhoneReportStatus(phone.toStandardPhoneNumber())
        } else {
            _uiState.update { it.copy(error = "Phone number is required") }
        }
    }


    private fun hasCallLogPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun getProfile(phone: String) {
        viewProfileManager.getProfile(
            phone = phone,
            coroutineScope = viewModelScope,
            callback = object : ViewProfileManager.ViewProfileCallback {
                override fun onSuccess(response: ViewProfileDomainEntity) {
                    _uiState.update {
                        it.copy(
                            dataViewProfile = response,
                        )
                    }
                }

                override fun onError(error: String) {
                    _uiState.update {
                        it.copy(
                            error = "Profile load fail"
                        )
                    }
                }
            }
        )
    }

    private fun refreshProfile(phone: String) {
        viewProfileManager.refreshProfile(
            phone = phone,
            coroutineScope = viewModelScope,
            callback = object : ViewProfileManager.ViewProfileCallback {
                override fun onSuccess(response: ViewProfileDomainEntity) {
                    _uiState.update {
                        it.copy(
                            dataViewProfile = response,
                        )
                    }
                    checkMyPhoneReportStatus(phone.toStandardPhoneNumber())
                }

                override fun onError(error: String) {
                    _uiState.update {
                        it.copy(
                            error = "Profile load fail"
                        )
                    }
                }
            }
        )
    }

    // Method để tạo hoặc tìm threadId cho số điện thoại
    suspend fun getOrCreateThreadId(phoneNumber: String): Long {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d(
                    "ViewProfileScreenViewModel",
                    "Getting or creating threadId for phone: $phoneNumber"
                )
                val threadId = Telephony.Threads.getOrCreateThreadId(context, phoneNumber)
                android.util.Log.d(
                    "ViewProfileScreenViewModel",
                    "Successfully got threadId: $threadId"
                )
                threadId
            } catch (e: Exception) {
                android.util.Log.e(
                    "ViewProfileScreenViewModel",
                    "Failed to get threadId for $phoneNumber",
                    e
                )
                0L
            }
        }
    }

    // Method để kiểm tra quyền truy cập SMS
    fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun callHandle(number: String) {
        _uiState.update {
            it.copy(
                showCallUiHandle = true,
            )
        }
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showSelectSim = false) }
    }

    fun onCallUiHandleDismiss() {
        _uiState.update { it.copy(showCallUiHandle = false) }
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

    //them vao dsach yeu thich
    fun createFavoriteVloContact(
        contactId: Long? = null,
    ) {
        contactId?.let {
            favoriteContactManager.addToFavoritesWithContactId(
                viewModelScope,
                contactId,
                {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isFavourite = !it.isFavourite,
                        )
                    }
                },
                { e ->
                    _uiState.update { it.copy(isLoading = false, error = e) }
                }
            )
        }
    }

    fun removeFavoriteVloContact(phone: String? = null) {

        favoriteContactManager.removeFromFavorites(
            coroutineScope = viewModelScope,
            phoneNumber = phone.toString(),
            onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isFavourite = !_uiState.value.isFavourite,
                            success = "success"
                        )
                    }
            },
            onError = { errorMessage ->
                _uiState.update { it.copy(isLoading = false, error = errorMessage) }
            }
        )
    }

    //block

    fun createBlockedVloContact(
        name: String? = null,
        phone: String = "",
        address: String? = null,
        company: String? = null,
        birthday: String? = null,
        email: String? = null,
        note: String? = null,
    ) {
        blockedContactManager.createBlockedContactFromPhone(
            phone = formatPhoneToE164(phone),
            name = name.toString(),
            coroutineScope = viewModelScope,
            onLoading = {
                _uiState.update { it.copy(isLoading = true) }
            },
            onSuccess = {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isBlock = !it.isBlock,
                    )
                }
            },
            onError = { e ->
                Log.e(
                    "fetchBlockedContactsVlo",
                    "Error in fetchBlockedContactsVlo ${e.toString()}"
                )
                _uiState.update { it.copy(isLoading = false) }
            }
        )
    }

    fun removeBlockedContact(phone: String) {
        blockedContactManager.removeBlockedContact(
            phone = phone,
            coroutineScope = viewModelScope,
            onLoading = {
                _uiState.update { it.copy(isLoading = true) }
            },
            onSuccess = {
                _uiState.update { it.copy(isLoading = false, isBlock = !it.isBlock) }
            },
            onError = { e ->
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo")
                _uiState.update { it.copy(isLoading = false) }
            }
        )
    }

    // Method để điều hướng với callback (cách tốt hơn)
    fun navigateToConversationWithCallback(
        phoneNumber: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            android.util.Log.d(
                "ViewProfileScreenViewModel",
                "Handling navigation with callback for phone: $phoneNumber"
            )

            // Kiểm tra quyền truy cập SMS
            if (!hasSmsPermission()) {
                android.util.Log.e("ViewProfileScreenViewModel", "No SMS permission")
                onError("Cần quyền truy cập SMS để gửi tin nhắn")
                return@launch
            }

            val threadId = getOrCreateThreadId(phoneNumber)
            if (threadId != 0L) {
                android.util.Log.d(
                    "ViewProfileScreenViewModel",
                    "Successfully got threadId: $threadId"
                )
                onSuccess(threadId)
            } else {
                android.util.Log.e(
                    "ViewProfileScreenViewModel",
                    "Failed to get threadId for $phoneNumber"
                )
                onError("Không thể tạo cuộc trò chuyện cho số điện thoại này")
            }
        }
    }

    private fun getCallHistory(phone: String) {
        viewModelScope.launch {
            try {
                val callLogs = callLogRepository.getCallLogsByPhoneNumber(phone, 3)
                _uiState.update {
                    it.copy(
                        callHistory = callLogs
                    )
                }
            } catch (ex: Exception) {
                Log.e("ViewProfile", "Failed to fetch call history for phone: $phone", ex)
                // Không update error state vì call history không quan trọng bằng profile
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
                .onError { ex ->
                    Log.e("ViewProfile", "Failed to fetch report count for $phone", ex)
                }
        }
    }

    fun searchPhoneOnWeb() {
        val currentPhoneNumber = state.value.dataViewProfile?.phoneNumber ?: phoneNumber
        if (currentPhoneNumber.isNotEmpty()) {
            try {
                context.openOnGoogleSearch(currentPhoneNumber)
            } catch (e: Exception) {
                Log.e("ViewProfileViewModel", "Error opening browser: ${e.message}")
            }
        }
    }

    fun sharePhoneNumber() {
        val currentPhoneNumber = state.value.dataViewProfile?.phoneNumber ?: phoneNumber
        val contactName = state.value.dataViewProfile?.name ?: currentPhoneNumber

        if (currentPhoneNumber.isNotEmpty()) {
            try {
                context.shareNativeModel(
                    title = "Chia sẻ thông tin liên hệ",
                    body = "Số điện thoại: $currentPhoneNumber\nTên: $contactName"
                )
            } catch (e: Exception) {
                Log.e("ViewProfileViewModel", "Error sharing phone number: ${e.message}")
            }
        }
    }

    fun copyContactName() {
        val contactName = state.value.dataViewProfile?.name ?: phoneNumber
        if (contactName.isNotEmpty()) {
            try {
                val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Contact Name", contactName)
                clipboard.setPrimaryClip(clip)

                _uiState.update { it.copy(success = "Đã sao chép tên liên hệ") }
            } catch (e: Exception) {
                Log.e("ViewProfileViewModel", "Error copying contact name: ${e.message}")
                _uiState.update { it.copy(error = "Không thể sao chép tên liên hệ") }
            }
        }
    }

    fun copyPhoneNumber() {
        val currentPhoneNumber = state.value.dataViewProfile?.phoneNumber ?: phoneNumber
        if (currentPhoneNumber.isNotEmpty()) {
            try {
                val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Phone Number", currentPhoneNumber)
                clipboard.setPrimaryClip(clip)

                _uiState.update { it.copy(success = "Đã sao chép số điện thoại") }
            } catch (e: Exception) {
                Log.e("ViewProfileViewModel", "Error copying phone number: ${e.message}")
                _uiState.update { it.copy(error = "Không thể sao chép số điện thoại") }
            }
        }
    }

    fun copyContactInfo() {
        val currentPhoneNumber = state.value.dataViewProfile?.phoneNumber ?: phoneNumber
        val contactName = state.value.dataViewProfile?.name ?: currentPhoneNumber

        if (currentPhoneNumber.isNotEmpty()) {
            try {
                val contactInfo = "Tên: $contactName\nSố điện thoại: $currentPhoneNumber"
                val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Contact Info", contactInfo)
                clipboard.setPrimaryClip(clip)

                _uiState.update { it.copy(success = "Đã sao chép thông tin liên hệ") }
            } catch (e: Exception) {
                Log.e("ViewProfileViewModel", "Error copying contact info: ${e.message}")
                _uiState.update { it.copy(error = "Không thể sao chép thông tin liên hệ") }
            }
        }
    }

    fun deleteContactFromPhoneBook() {
        val currentPhoneNumber = state.value.dataViewProfile?.phoneNumber ?: phoneNumber

        if (currentPhoneNumber.isNotEmpty()) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                try {
                    // Kiểm tra quyền truy cập danh bạ
                    if (!hasContactsPermission()) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Cần quyền truy cập danh bạ để xóa liên hệ"
                            )
                        }
                        return@launch
                    }

                    // Kiểm tra xem số có trong danh bạ không
                    if (!context.isPhoneInContacts(currentPhoneNumber)) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Số điện thoại này không có trong danh bạ"
                            )
                        }
                        return@launch
                    }

                    // Xóa liên hệ khỏi danh bạ sử dụng contactId từ state
                    val contactId = state.value.dataInContact?.id
                    val deleted = if (contactId != null) {
                        deleteContactByContactId(contactId)
                    } else {
                        deleteContactByPhoneNumber(currentPhoneNumber)
                    }

                    if (deleted) {

                        callLogManager.updateNameForPhoneNumberWhenDeleteContact(state.value.dataInContact?.phoneNumber?:phoneNumber)
                        // Cập nhật state sau khi xóa thành công
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isInContacts = false,
                                success = "Đã xóa liên hệ khỏi danh bạ"
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Không thể xóa liên hệ khỏi danh bạ"
                            )
                        }
                    }
                } catch (e: Exception) {
                    Log.e("ViewProfileViewModel", "Error deleting contact: ${e.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Lỗi khi xóa liên hệ: ${e.message}"
                        )
                    }
                }
            }
        }
    }

    private fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private suspend fun deleteContactByContactId(contactId: Long): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Xóa contact sử dụng contactId
                val deleteUri = Uri.withAppendedPath(
                    ContactsContract.Contacts.CONTENT_URI,
                    contactId.toString()
                )

                val deletedRows = context.contentResolver.delete(deleteUri, null, null)
                return@withContext deletedRows > 0
            } catch (e: Exception) {
                Log.e("ViewProfileViewModel", "Error in deleteContactByContactId: ${e.message}")
                return@withContext false
            }
        }
    }

    private suspend fun deleteContactByPhoneNumber(phoneNumber: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Lấy contactId từ dataPhoneInContact thay vì query lại
                val dataPhoneInContact = _uiState.value.dataInContact
                val contactId = dataPhoneInContact?.id
                
                if (contactId != null) {
                    return@withContext deleteContactByContactId(contactId)
                } else {
                    return@withContext false
                }
            } catch (e: Exception) {
                Log.e("ViewProfileViewModel", "Error in deleteContactByPhoneNumber: ${e.message}")
                return@withContext false
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null, success = null) }
    }

    fun setGivenName(phoneNumber: String, givenName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, success = null) }
            setGivenNameUseCase.execute(SetGivenNameRequest(phoneNumber, givenName))
                .onSuccess { response ->
                    // Cập nhật tên trong cache
                    viewProfileManager.updateProfileName(phoneNumber, givenName)
                    
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            success = "Đặt tên riêng thành công"
                        )
                    }
                    refreshProfile(phoneNumber)
                }
                .onError { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Đặt tên riêng thất bại"
                        )
                    }
                }
        }
    }

    fun createNotSpamFeedback(phoneNumber: String, reason: String, description: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, success = null) }

            try {
                val request = CreateNotSpamFeedbackRequest(
                    description = description,
                    reason = reason
                )

                createNotSpamFeedbackUseCase.execute(phoneNumber, request)
                    .onSuccess { response ->
                        viewProfileManager.createUserHaveReported(
                            phone = phoneNumber,
                            coroutineScope = viewModelScope
                        ) { userHaveReported ->
                            refreshProfile(phoneNumber)
                        }
                        
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                success = "Gỡ spam thành công",
                                hasRemovedSpam = true
                            )
                        }
                    }
                    .onError { exception ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = exception.message ?: "Gỡ spam thất bại"
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Gỡ spam thất bại"
                    )
                }
            }
        }
    }

    /**
     * Check my phone report status and update state
     */
    private fun checkMyPhoneReportStatus(phone: String) {
        viewProfileManager.checkMyPhoneReportStatus(
            phone = phone,
            coroutineScope = viewModelScope,
            callback = { userHaveReported ->
                _uiState.update { 
                    it.copy(userHaveReported = userHaveReported) 
                }
                Log.d("ViewProfileScreenViewModel", "Updated userHaveReported status: $userHaveReported for phone: $phone")
                
                // Cũng check trạng thái gỡ spam
                checkHasRemovedSpamStatus(phone)
            }
        )
    }
    
    /**
     * Check if user has already removed spam for this phone number
     */
    fun checkHasRemovedSpamStatus(phone: String) {
        viewModelScope.launch {
            try {
                getNotSpamFeedbackUseCase.invoke(phone)
                    .onSuccess { response ->
                        // Nếu content.id không rỗng nghĩa là user đã gỡ spam
                        val hasRemovedSpam = response.content?.id?.isNotEmpty() == true
                        _uiState.update { 
                            it.copy(hasRemovedSpam = hasRemovedSpam) 
                        }
                        Log.d("ViewProfileScreenViewModel", "Updated hasRemovedSpam status: $hasRemovedSpam for phone: $phone")
                    }
                    .onError { ex ->
                        Log.e("ViewProfileScreenViewModel", "Failed to check hasRemovedSpam status for phone: $phone", ex)
                    }
            } catch (e: Exception) {
                Log.e("ViewProfileScreenViewModel", "Exception in checkHasRemovedSpamStatus for phone: $phone", e)
            }
        }
    }
    
    /**
     * Refresh userHaveReported status
     * This should be called when returning from ReportPhone screen
     */
    fun refreshUserHaveReportedStatus(phone: String) {
        if (phone.isNotEmpty()) {
            checkMyPhoneReportStatus(phone)
        }
    }
}