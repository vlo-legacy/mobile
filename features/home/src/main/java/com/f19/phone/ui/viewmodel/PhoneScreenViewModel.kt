package com.f19.phone.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.addBlockedNumber
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.extensions.deleteBlockedNumber
import com.f19.call.extensions.getBlockedNumbers
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.RecentsHelper
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.BlockedNumber
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.common.utils.HashUtils
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.GetFavoriteContactsUseCase
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.request.CreateBlockedContactRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
//import com.f19.phone.data.CallLogRepository
//import com.f19.phone.ui.view.CallLogEntry
//import com.f19.phone.ui.view.CallType
//import com.f19.phone.ui.view.Seg
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.favorite_contacts.ItemData
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.burnoutcrew.reorderable.ItemPosition
import javax.inject.Inject
import kotlin.collections.firstOrNull
import kotlin.collections.map

@HiltViewModel
class PhoneScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
) : ViewModel() {


    private val _uiState = MutableStateFlow(PhoneScreenState())
    val state = _uiState.asStateFlow()

    private val _favoriteContacts = mutableStateListOf<Contact>()

    private val recentsHelper = RecentsHelper(context)

    var dragFavoriteList by mutableStateOf(emptyList<ItemData>())

    private val _selectedItems = MutableStateFlow<Set<RecentCall>>(emptySet())
    val selectedItems = _selectedItems.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode = _selectionMode.asStateFlow()

    init {
        refreshCallLog()
        getFavoriteContacts()
        fetchFavoriteContactsVlo()
        fetchBlockedContactsVlo()
    }


    fun unblockPhone(){
        removeBlockedContactFromContact(_uiState.value.selectBlockedNumber)
        _uiState.update { it.copy(unblockSuccess =!_uiState.value.unblockSuccess) }

    }

    fun blockSelected(){
        _uiState.value.recentCallsToBlock.map { it.phoneNumber }.forEach { number ->
//            context.addBlockedNumber(number)
            createBlockedContactFromPhone(number)
        }
        _uiState.update { it.copy(blockSuccess=!_uiState.value.blockSuccess) }
        clearSelection()
    }

    fun selectBlock(blockedNumber:BlockedContact){
        _uiState.update { it.copy(selectBlockedNumber=blockedNumber) }
    }

    fun toggleSelect(call: RecentCall) {
        // 1) Cập nhật set các RecentCall được chọn
        val current = _selectedItems.value
        // Nếu đã chọn rồi thì bỏ, ngược lại thêm mới
        val next = if (current.any { it.id == call.id }) {
            current.filterNot { it.id == call.id }.toSet()
        } else {
            current + call
        }
        _selectedItems.value = next

        // 2) Bật/tắt chế độ selection mode
        _selectionMode.value = next.isNotEmpty()

        // 3) Đồng bộ lên UI state nếu bạn vẫn cần recentCallsToBlock
        _uiState.update { state ->
            state.copy(recentCallsToBlock = next.toList())
        }
    }

    fun selectAllOrClear() {
        // 1) Lấy toàn bộ RecentCall từ allLogs
        val allCalls = _uiState.value.allLogs
            .filterIsInstance<RecentCall>()
            .toSet()

        // 2) Nếu đã chọn hết rồi, clear; ngược lại chọn tất cả
        if (_selectedItems.value.size == allCalls.size) {
            _selectedItems.value = emptySet()
        } else {
            _selectedItems.value = allCalls
            _selectionMode.value = allCalls.isNotEmpty()
        }

        // 3) Đồng bộ lên recentCallsToBlock nếu cần
        _uiState.update { it.copy(
            recentCallsToBlock = _selectedItems.value
                .distinctBy { it.phoneNumber }       // loại trùng RecentCall cùng id
                .toList()
        ) }

        Log.d("KHOATEST",_uiState.value.recentCallsToBlock.toString())
    }

    fun clearSelection() {
        _selectedItems.value = emptySet()
        _selectionMode.value = false
    }

    fun refreshCallLog(loadAll: Boolean = true) {
        val queryCount = if (loadAll) Int.MAX_VALUE else RecentsHelper.QUERY_LIMIT
        val existingRecentCalls = _uiState.value.allLogs.filterIsInstance<RecentCall>()

        if (context.config.groupSubsequentCalls) {
            recentsHelper.getGroupedRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLog(it)
            }
        } else {
            recentsHelper.getRecentCalls(existingRecentCalls, queryCount) {
                prepareCallLog(it)
            }
        }
    }

    private fun prepareCallLog(calls: List<RecentCall>) {
        if (calls.isEmpty()) {
            _uiState.value.allLogs = emptyList()
            return
        }

        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            viewModelScope.launch(Dispatchers.Default) {
                val privateContacts = getPrivateContacts()
                val updatedCalls = updateNamesIfEmpty(
                    maybeFilterPrivateCalls(calls, privateContacts),
                    contacts,
                    privateContacts
                )
                Log.d("KHOaCheck " ,"${calls.first()}")
                _uiState.update { it.copy(recentCalls = calls, allLogs = groupCallsByDate(updatedCalls)) }
            }
        }
    }

    private fun getPrivateContacts(): ArrayList<Contact> {
        val cursor = context.getMyContactsCursor(false, true)
        return MyContactsContentProvider.getContacts(context, cursor)
    }

    private fun maybeFilterPrivateCalls(calls: List<RecentCall>, privateContacts: List<Contact>): List<RecentCall> {
        return if (SMT_PRIVATE in context.baseConfig.ignoredContactSources) {
            val privateNumbers = privateContacts.flatMap { it.phoneNumbers }.map { it.value }
            calls.filterNot { it.phoneNumber in privateNumbers }
        } else {
            calls
        }
    }

    private fun updateNamesIfEmpty(
        calls: List<RecentCall>,
        contacts: List<Contact>,
        privateContacts: List<Contact>
    ): List<RecentCall> {
        val contactsWithNumbers = contacts.filter { it.phoneNumbers.isNotEmpty() }
        return calls.map { call ->
            if (call.phoneNumber == call.name) {
                val name = privateContacts.firstOrNull { it.doesContainPhoneNumber(call.phoneNumber) }?.getNameToDisplay()
                    ?: contactsWithNumbers.firstOrNull { it.phoneNumbers.first().normalizedNumber == call.phoneNumber }?.getNameToDisplay()
                    ?: call.name
                call.copy(name = name)
            } else call
        }
    }

    private fun groupCallsByDate(recentCalls: List<RecentCall>): List<CallLogItem> {
        val callLog = mutableListOf<CallLogItem>()
        var lastDayCode = ""
        for (call in recentCalls) {
            val currentDayCode = call.getDayCode()
            if (currentDayCode != lastDayCode) {
                callLog += CallLogItem.Date(timestamp = call.startTS, dayCode = currentDayCode)
                lastDayCode = currentDayCode
            }
            callLog += call
        }
        return callLog
    }

    fun refresh() = refreshCallLog()


    fun onSegmentChange(seg: Seg) {
        _uiState.update { it.copy(selectedSegment = seg) }
    }

    private fun fetchFavoriteContactsVlo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getFavoriteContactsUseCase.execute().onSuccess { response: GetFavoriteContactsResponse ->
                Log.e("fetchFavoriteContacts", "Ok")
            }.onFailure { ex ->
                Log.e("fetchFavoriteContacts", "Failed to fetch countries", ex)

            }
        }
    }

    private fun fetchBlockedContactsVlo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getBlockedContactsUseCase.execute().onSuccess { response: GetBlockedContactsResponse ->
                Log.d("fetchBlockedContactsVlo", "API call successful: ${response.data.content.size} contacts")
                
                // Hash phone numbers và lưu data vào database
                if (response.data.content.isNotEmpty()) {
                    val hashedContacts = response.data.content.map { contact ->
                        val hashedPhone = hashPhoneNumber(contact.phone?: "")
                        contact.copy(
                            phone = hashedPhone,
                            birthday = contact.birthday ?: ""
                        )
                    }
                    getBlockedContactsUseCase.saveBlockedContacts(hashedContacts)
                    Log.d("fetchBlockedContactsVlo", "Saved ${hashedContacts.size} blocked contacts with hashed phones to database")
                }

                _uiState.update { it.copy(isLoading = false, blockContactsVlo = response.data.content) }
            }.onFailure { ex ->
                Log.e("fetchBlockedContactsVlo", "Failed to fetch blocked contacts", ex)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
    
    /**
     * Hash phone number theo logic: bỏ dấu + và hash với key từ keystore
     */
    private fun hashPhoneNumber(phoneNumber: String): String {
        return try {
            // Bỏ dấu + ở đầu nếu có
            val cleanPhone = if (phoneNumber.startsWith("+")) {
                phoneNumber.substring(1)
            } else {
                phoneNumber
            }
            
            // Hash với key từ keystore
            val hashKey = KeyStoreCrypto.unwrapHashKey(context)
            HashUtils.generateXXHash64(cleanPhone, hashKey) ?: cleanPhone
        } catch (e: Exception) {
            Log.e("PhoneScreenViewModel", "Failed to hash phone number: $phoneNumber", e)
            // Fallback về phone gốc nếu hash thất bại
            phoneNumber
        }
    }

    private fun getFavoriteContacts() {
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
            var allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateCursor = context?.getMyContactsCursor(favoritesOnly = true, withPhoneNumbersOnly = true)
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor).map {
                    it.copy(starred = 1)
                }
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }
            val favorites = contacts.filter { it.starred == 1 } as ArrayList<Contact>

            _uiState.update { it.copy(favoriteCalls = favorites) }
            dragFavoriteList=listContactToItemData()
            dragFavoriteList=dragFavoriteList+ ItemData(title = "Thêm", key = "Keyadd", photoUri = "",isLocked = true)
            _favoriteContacts.addAll(favorites)
        }
    }

//    private fun getBlockContacts() {
//        val blockedNumbers = context.getBlockedNumbers()
//        _uiState.update { it.copy(blockContacts = blockedNumbers) }
//        Log.d("KHOATEST",_uiState.value.blockContacts.size.toString())
//    }


    fun moveFavorite(from: ItemPosition, to: ItemPosition) {
        dragFavoriteList = dragFavoriteList.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
    }

    fun removeFavoriteItem(item: ItemData) {
        dragFavoriteList = dragFavoriteList.filterNot { it.key == item.key }
    }

    fun isFavoriteDragEnabled(draggedOver: ItemPosition, dragging: ItemPosition) = dragFavoriteList.getOrNull(draggedOver.index)?.isLocked != true

    fun listContactToItemData(): List<ItemData>{
        return _uiState.value.favoriteCalls.mapIndexed { index, contact ->
            ItemData(
                title = contact.name,
                key = "id${contact.id}",
                photoUri = contact.photoUri,
                isLocked = false
            )
        }
    }
    
    /**
     * Tạo blocked contact mới
     */
    fun createBlockedVloContact(
        name: String,
        phone: String,
        address: String = "",
        company: String = "",
        birthday: String? = null,
        email: String = "",
        note: String = ""
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                val request = CreateBlockedContactRequest(
                    name = name,
                    phone = phone,
                    address = address,
                    company = company,
                    birthday = birthday,
                    email = email,
                    note = note
                )
                
                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->
                    Log.d("createBlockedContact", "Successfully created blocked contact: ${response.data.name}")
                    
                    // Refresh danh sách blocked contacts
                    fetchBlockedContactsVlo()
                    
                    _uiState.update { it.copy(
                        isLoading = false,
                        blockSuccess = !it.blockSuccess  // Trigger UI update
                    ) }
                }.onFailure { ex ->
                    Log.e("createBlockedContact", "Failed to create blocked contact", ex)
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("createBlockedContact", "Exception creating blocked contact", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
    
    /**
     * Tạo blocked contact từ RecentCall
     */
    fun createBlockedContactFromRecentCall(recentCall: RecentCall) {
        createBlockedVloContact(
            name = recentCall.name,
            phone = recentCall.phoneNumber,
            note = "Blocked from call log"
        )
    }
    
    /**
     * Tạo blocked contact từ số điện thoại
     */
    fun createBlockedContactFromPhone(phone: String, name: String = "") {
        createBlockedVloContact(
            name = name.ifEmpty { phone.toStandardPhoneNumberWithPlus() },
            phone = phone.toStandardPhoneNumberWithPlus()
        )
    }
    
    /**
     * Bỏ chặn contact
     */
    fun removeBlockedContact(phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                getBlockedContactsUseCase.removeBlockedContact(phone).onSuccess { response ->
                    Log.d("removeBlockedContact", "Successfully removed blocked contact: $phone")
                    
                    // Refresh danh sách blocked contacts
                    fetchBlockedContactsVlo()
                    
                    _uiState.update { it.copy(
                        isLoading = false,
                        unblockSuccess = !it.unblockSuccess  // Trigger UI update
                    ) }
                }.onFailure { ex ->
                    Log.e("removeBlockedContact", "Failed to remove blocked contact: $phone", ex)
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("removeBlockedContact", "Exception removing blocked contact: $phone", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
    
    /**
     * Bỏ chặn contact từ BlockedContact
     */
    fun removeBlockedContactFromContact(contact: BlockedContact?) {
        removeBlockedContact(contact?.phone.toString())
    }
    
    /**
     * Bỏ chặn contact từ số điện thoại (đã chuẩn hóa)
     */
    fun removeBlockedContactFromPhone(phone: String) {
        // Chuẩn hóa số điện thoại trước khi gọi API
        val standardizedPhone = phone.toStandardPhoneNumber()
        removeBlockedContact(standardizedPhone)
    }
}
