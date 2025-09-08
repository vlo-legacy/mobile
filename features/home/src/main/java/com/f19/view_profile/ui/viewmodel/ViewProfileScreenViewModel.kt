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
import com.f19.call.extensions.contactVloBlockDB
import com.f19.call.extensions.favouriteLocalDB
import com.f19.call.extensions.getContactInfo
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.helpers.CallUtils
import com.f19.chat.create_message.viewmodel.NewConversationHelper
import com.f19.domain.usecase.call.impl.ViewProfileUseCase
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.CreateNotSpamFeedbackUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.impl.GetPhoneReportCountUseCase
import com.f19.domain.usecase.contact.impl.RemoveFavoriteContactUseCase
import com.f19.domain.usecase.contact.impl.SetGivenNameUseCase
import com.f19.local.repository.CallLogRepository
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.model.ContactLocal
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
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
import kotlin.text.ifEmpty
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
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ViewProfileScreenState())
    val state = _uiState.asStateFlow()

    private var phoneNumber: String = ""
    private val blockedContactManager = BlockedContactManager(context, getBlockedContactsUseCase)

    suspend fun setPhoneNumber(phone: String) {
        withContext(Dispatchers.IO) {
            val isInFavorites =
                context.favouriteLocalDB.isPhoneNumberInFavorites(phone.toStandardPhoneNumberWithPlus())
            val isInBlock = context.contactVloBlockDB.isPhoneBlocked(phone)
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
            getReportCount(phone)
        } else {
            // Nếu không có phone number, sử dụng default hoặc hiển thị lỗi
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
//        val isInContacts = context.isPhoneInContacts(phone)
        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true, error = null) }

            viewProfileUseCase(phone, true)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            dataViewProfile = response,
//                            isLoading = false,
                            success = "Profile loaded successfully"
                        )
                    }
                }
                .onError { ex ->
                    Log.e("ViewProfile", "Failed to fetch profile for phone: $phone", ex)
                    _uiState.update {
                        it.copy(
//                            isLoading = false,
                            error = ex.message ?: "Failed to load profile"
                        )
                    }
                }
        }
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

                    val favorite = ContactLocal(
                        id = response.data.id,
                        name = response.data.name,
                        phoneNumbers = (if (response.data.phone.toStandardPhoneNumberWithPlus()
                                .isNotEmpty()
                        ) {
                            response.data.phone.toStandardPhoneNumberWithPlus()
                        } else phone?.toStandardPhoneNumberWithPlus()).toString(),
                        photoUri = response.data.photo,
                        starred = 1,
                        lookupKey = null,
                        contactId = 0
                    )

                    favoriteContactLocalRepository.insertFavoriteContact(favorite)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isFavourite = !it.isFavourite,
                            success = response.message
                        )
                    }
                }.onError { ex ->
                    Log.e("createFavoriteContact", "Failed to create favorite contact", ex)
                    _uiState.update { it.copy(isLoading = false, error = ex.message) }
                }
            } catch (e: Exception) {
                Log.e("createFavoriteContact", "Exception creating favorite contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun removeFavoriteVloContact(phone: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {

                removeFavoriteContactUseCase.execute(phone.toString()).onSuccess { response ->


                    favoriteContactLocalRepository.removeFavoriteContactByPhone(
                        phone.toString().toStandardPhoneNumberWithPlus()
                    )

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isFavourite = !_uiState.value.isFavourite,
                            success = "success"
                        )
                    }
                }.onError { ex ->
                    Log.e("createFavoriteContact", "Failed to create favorite contact", ex)
                    _uiState.update { it.copy(isLoading = false, error = ex.message) }
                }
            } catch (e: Exception) {
                Log.e("createFavoriteContact", "Exception creating favorite contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    //block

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
//                val request = CreateBlockContactRequest(
//                    primaryPhone = phone?.toStandardPhoneNumber(),
//                    fileAs = name
//                )

                blockedContactManager.createBlockedContactFromPhone(
                    phone = phone.toString(),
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

//                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->
//
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            isBlock = context.contactVloBlockDB.isPhoneBlocked(
//                                phone?.toStandardPhoneNumber()
//                                    .toString()
//                            ),
//                            success = response.message
//                        )
//                    }
//                }.onError { ex ->
//                    Log.e("createBlockedContact", "Failed to create blocked contact", ex)
//                    _uiState.update { it.copy(isLoading = false, error = ex.message) }
//                }
            } catch (e: Exception) {
                Log.e("createBlockedContact", "Exception creating blocked contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun removeBlockedContact(phone: String) {
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//
//            try {
//                getBlockedContactsUseCase.removeBlockedContact(phone).onSuccess { response ->
//                    Log.d("removeBlockedContact", "Successfully removed blocked contact: $phone")
//
//
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            isBlock = context.contactVloBlockDB.isPhoneBlocked(phone.toString()),
//                            success = "success"// Trigger UI update
//                        )
//                    }
//                }.onError { ex ->
//                    Log.e("removeBlockedContact", "Failed to remove blocked contact: $phone", ex)
//                    _uiState.update { it.copy(isLoading = false, error = ex.message) }
//                }
//            } catch (e: Exception) {
//                Log.e("removeBlockedContact", "Exception removing blocked contact: $phone", e)
//                _uiState.update { it.copy(isLoading = false) }
//            }
//        }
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
                // Lưu phoneNumber để MessageViewModel có thể sử dụng cho cuộc trò chuyện mới
                NewConversationHelper.setPhoneNumberForThread(threadId, phoneNumber)

                // Gọi callback thành công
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
                val searchUrl = "https://www.google.com/search?q=$currentPhoneNumber"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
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
                val shareText = "Số điện thoại: $currentPhoneNumber\nTên: $contactName"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    putExtra(Intent.EXTRA_SUBJECT, "Chia sẻ thông tin liên hệ")
                }

                val chooser = Intent.createChooser(intent, "Chia sẻ qua")
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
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

                    // Xóa liên hệ khỏi danh bạ
                    val deleted = deleteContactByPhoneNumber(currentPhoneNumber)

                    if (deleted) {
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

    private suspend fun deleteContactByPhoneNumber(phoneNumber: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse("content://com.android.contacts/contacts")
                val selection = "${ContactsContract.CommonDataKinds.Phone.NUMBER} = ?"
                val selectionArgs = arrayOf(phoneNumber)

                // Tìm contact ID dựa trên số điện thoại
                val cursor = context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(ContactsContract.CommonDataKinds.Phone.CONTACT_ID),
                    selection,
                    selectionArgs,
                    null
                )

                cursor?.use { c ->
                    if (c.moveToFirst()) {
                        val contactId =
                            c.getLong(c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID))

                        // Xóa contact
                        val deleteUri = Uri.withAppendedPath(
                            ContactsContract.Contacts.CONTENT_URI,
                            contactId.toString()
                        )

                        val deletedRows = context.contentResolver.delete(deleteUri, null, null)
                        return@withContext deletedRows > 0
                    }
                }

                return@withContext false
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
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            success = "Đặt tên riêng thành công"
                        )
                    }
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
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                success = "Gỡ spam thành công"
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
}