package com.f19.contacts.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.hasContactsPermissions
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.BlockedContactManager
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.RecentsHelper
import com.f19.call.model.PhoneNumber
import com.f19.call.model.contacts.Contact
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.RecentCall
import com.f19.contacts.ui.state.ContactsScreenState
import com.f19.contacts.ui.state.Seg
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.local.repository.ProfileLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.response.BlockedContactToDB
import com.f19.model.response.GetBlockedContactsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList
import kotlin.text.ifEmpty


@HiltViewModel
class ContactsScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val profileLocalRepository: ProfileLocalRepository,
    private val getBlockedCountriesUseCase: GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactsScreenState())
    val state = _uiState.asStateFlow()

    private val _selectedItems = MutableStateFlow<Set<RecentCall>>(emptySet())
    val selectedItems = _selectedItems.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode = _selectionMode.asStateFlow()

    // Map để lưu trữ thông tin profile cho từng contact
    private val _contactProfileMap = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val contactProfileMap = _contactProfileMap.asStateFlow()

    val sectionMap = mutableMapOf<Char, Int>()

    private val blockedContactManager = BlockedContactManager(
        context,
        getBlockedContactsUseCase,
        getBlockedCountriesUseCase,
        getBlockedSerialPhoneNumbersUseCase
    )

    init {
        if(hasContactsPermissions()){
            getContacts()
            setupBlockedContactsObserver()
            fetchBlockedContactsVlo()
        }
    }

    fun initWhenHasContactsPermissions(){
        if(hasContactsPermissions()){
            getContacts()
            setupBlockedContactsObserver()
            fetchBlockedContactsVlo()
        }
    }

    fun hasContactsPermissions(): Boolean{
        return context.hasContactsPermissions()
    }

    /**
     * Thiết lập observer để lắng nghe thay đổi từ database
     * UI sẽ tự động cập nhật khi database thay đổi
     */
    private fun setupBlockedContactsObserver() {
        blockedContactManager.setupBlockedContactsObserver(
            coroutineScope = viewModelScope,
            onContactsChanged = { contacts ->
                _uiState.update {
                    it.copy(
                        blockContactsVlo = contacts,
                        filteredBlockContacts = contacts ?: emptyList(),
                        isLoading = false
                    )
                }
            },
            onError = { e ->
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        )
    }

    fun getContacts(){
        val privateCursor = context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = false)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = false) { contacts ->
            val allContacts = contacts

            if (SMT_PRIVATE !in context.baseConfig.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(context, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    allContacts.addAll(privateContacts)
                    allContacts.sort()
                }
            }

            _uiState.update { 
                it.copy(
                    allContacts = allContacts,
                    filteredContacts = allContacts // Khởi tạo filteredContacts = allContacts
                ) 
            }

//            (activity as MainActivity).cacheContacts()
//
//            activity?.runOnUiThread {
//                gotContacts(contacts)
//                callback?.invoke()
//            }

            buildSectionMap()
            updateGroupedContacts(allContacts)
            // Kiểm tra profile cho tất cả contacts
            checkProfilesForContacts(allContacts)
        }
    }

    private fun updateGroupedContacts(contacts: List<Contact>){
        val currentState = _uiState.value
        val grouped = contacts
            .filter { contact ->
                contact.phoneNumbers.any { it.value.isNotBlank() }
            }
            .groupBy { contact ->
                contact.name.firstOrNull()?.uppercaseChar() ?: '#'
            }
            .toSortedMap()
        _uiState.update{ currentState.copy(groupedContacts = grouped)}
    }

     fun fetchBlockedContactsVlo() {
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//
//            try {
//                val localContacts = getBlockedContactsUseCase.getBlockedContacts().getOrNull() ?: emptyList()
//
//                if (localContacts.isEmpty()) {
//                    loadBlockedContactsFromAPIAndSaveToDB()
//                } else {
//                    _uiState.update { it.copy(isLoading = false) }
//                }
//            } catch (e: Exception) {
//                _uiState.update { it.copy(isLoading = false) }
//            }
//        }

         blockedContactManager.fetchBlockedContacts(
             coroutineScope = viewModelScope,
             onLoading = {
                 _uiState.update { it.copy(isLoading = true) }
             },
             onSuccess = {
                 _uiState.update { it.copy(isLoading = false) }
             },
             onError = { e ->
                 Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo", e)
                 _uiState.update { it.copy(isLoading = false) }
             })
    }

//    private suspend fun loadBlockedContactsFromAPIAndSaveToDB() {
//        try {
//            getBlockedContactsUseCase.execute().onSuccess { response ->
//                // Dữ liệu sẽ được cập nhật tự động qua Flow observer sau khi lưu vào DB
//                _uiState.update { it.copy(isLoading = false) }
//            }.onError { ex ->
//                _uiState.update { it.copy(isLoading = false) }
//            }
//        } catch (e: Exception) {
//            _uiState.update { it.copy(isLoading = false) }
//        }
//    }

    private fun buildSectionMap() {
        sectionMap.clear()
        var currentIndex = 0

        val groupedContacts = _uiState.value.allContacts
            .groupBy { contact ->
                val hasRealName = contact.name.isNotEmpty()

                if (hasRealName) {
                    val displayName = contact.name
                    displayName.first().uppercaseChar() ?: '#'
                } else {
                    '#'
                }
            }
            .toSortedMap()
        
        groupedContacts.forEach { (letter, contacts) ->
            // Lưu index của header chữ cái
            sectionMap[letter] = currentIndex
            currentIndex += 1 // +1 cho header
            
            // Cộng thêm số lượng contacts trong nhóm
            currentIndex += contacts.size
        }
    }

    fun onSegmentChange(seg: Seg) {
        _uiState.update { it.copy(segFilter = seg) }
        
        // Cập nhật sectionMap khi chuyển về tab MY_CONTACT
        if (seg == Seg.MY_CONTACT) {
            buildSectionMap()
        }
    }

    fun selectBlock(blockedNumber: BlockedContactToDB) {
        _uiState.update { it.copy(selectBlockedNumber = blockedNumber) }
    }

    fun unblockPhone() {
        removeBlockedContactFromContact(_uiState.value.selectBlockedNumber)
        _uiState.update { it.copy(unblockSuccess = !_uiState.value.unblockSuccess) }

    }

    fun removeBlockedContactFromContact(contact: BlockedContactToDB?) {
        removeBlockedContact(contact?.primaryPhone.toString())
    }

    fun removeBlockedContact(phone: String) {
        blockedContactManager.removeBlockedContact(
            phone = phone,
            coroutineScope = viewModelScope,
            onLoading = {
                _uiState.update { it.copy(isLoading = true) }
            },
            onSuccess = {
                _uiState.update { it.copy(isLoading = false, unblockSuccess = !it.unblockSuccess) }
            },
            onError = { e ->
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo")
                _uiState.update { it.copy(isLoading = false) }
            }
        )
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//
//            try {
//                getBlockedContactsUseCase.removeBlockedContact(phone).onSuccess { response ->
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            unblockSuccess = !it.unblockSuccess  // Trigger UI update
//                        )
//                    }
//                }.onError { ex ->
//                    _uiState.update { it.copy(isLoading = false) }
//                }
//            } catch (e: Exception) {
//                _uiState.update { it.copy(isLoading = false) }
//            }
//        }
    }

    /**
     * Kiểm tra profile cho danh sách contacts
     */
    private fun checkProfilesForContacts(contacts: List<Contact>) {
        viewModelScope.launch {
            try {
                val profileMap = mutableMapOf<String, Boolean>()
                
                for (contact in contacts) {
                    val phoneNumber = contact.phoneNumbers.firstOrNull()?.value ?: continue
                    val hasProfile = profileLocalRepository.getProfileByPhoneNumber(phoneNumber) != null
                    profileMap[phoneNumber] = hasProfile
                }
                
                _contactProfileMap.update { profileMap }

            } catch (e: Exception) {
            }
        }
    }

    /**
     * Kiểm tra profile cho một contact cụ thể
     */
    fun checkProfileForContact(phoneNumber: String): Boolean {
        return _contactProfileMap.value[phoneNumber] ?: false
    }

    fun blockSelected() {
        _uiState.value.recentCallsToBlock.forEach { recentCall ->
//            context.addBlockedNumber(recentCall.phoneNumber)
            createBlockedContactFromPhone(
                phone = recentCall.phoneNumber,
                name = recentCall.name.ifEmpty { recentCall.phoneNumber }
            )
        }
        _uiState.update { it.copy(blockSuccess = !_uiState.value.blockSuccess) }
        clearSelection()
    }

    fun clearSelection() {
        _selectedItems.value = emptySet()
        _selectionMode.value = false
    }

    fun createBlockedContactFromPhone(phone: String, name: String = "") {
        createBlockedVloContact(
            name = name.ifEmpty { phone.toStandardPhoneNumberWithPlus() },
            phone = phone.toStandardPhoneNumberWithPlus()
        )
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
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//
//            try {
//                val request = CreateBlockContactRequest(
//                    primaryPhone = phone?.toStandardPhoneNumber(),
//                    fileAs = name,
//                )
//
//                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->
//                    // UI sẽ tự động cập nhật qua Flow observer
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            blockSuccess = !it.blockSuccess  // Trigger UI update
//                        )
//                    }
//                }.onError { ex ->
//                    Log.e("createBlockedContact", "Failed to create blocked contact", ex)
//                    _uiState.update { it.copy(isLoading = false) }
//                }
//            } catch (e: Exception) {
//                Log.e("createBlockedContact", "Exception creating blocked contact", e)
//                _uiState.update { it.copy(isLoading = false) }
//            }
//        }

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
                        blockSuccess = !it.blockSuccess  // Trigger UI update
                    )
                }
            },
            onError = { e ->
                _uiState.update { it.copy(isLoading = false) }
            }
        )
    }

    /**
     * Cập nhật search query và thực hiện tìm kiếm
     */
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        performSearch(query)
    }

    /**
     * Thực hiện tìm kiếm cho cả MY_CONTACT và BLOCK_CONTACT
     */
    private fun performSearch(query: String) {
        if (query.isBlank()) {
            // Nếu query rỗng, hiển thị tất cả
            _uiState.update { 
                it.copy(
                    filteredContacts = it.allContacts,
                    filteredBlockContacts = it.blockContactsVlo
                )
            }
            updateGroupedContacts(_uiState.value.allContacts)

        } else {
            // Tìm kiếm trong MY_CONTACT
            val filteredContacts = _uiState.value.allContacts.filter { contact ->
                searchInContact(contact, query)
            }

            // Tìm kiếm trong BLOCK_CONTACT
            val filteredBlockContacts = _uiState.value.blockContactsVlo.filter { blockedContact ->
                searchInBlockedContact(blockedContact, query)
            }

            updateGroupedContacts(filteredContacts)

            _uiState.update { 
                it.copy(
                    filteredContacts = ArrayList(filteredContacts),
                    filteredBlockContacts = filteredBlockContacts
                ) 
            }
        }
    }

    /**
     * Tìm kiếm trong Contact (MY_CONTACT)
     */
    private fun searchInContact(contact: Contact, query: String): Boolean {
        val searchQuery = query.lowercase().trim()
        
        // Tìm kiếm chính xác theo tên
        val nameMatches = contact.name.lowercase().contains(searchQuery)
        
        // Tìm kiếm chứa theo số điện thoại
        val phoneMatches = contact.phoneNumbers.any { phoneNumber ->
            val cleanPhone = phoneNumber.value.replace(Regex("[^0-9+]"), "")
            cleanPhone.contains(searchQuery)
        }
        
        return nameMatches || phoneMatches
    }

    /**
     * Tìm kiếm trong BlockedContact (BLOCK_CONTACT)
     */
    private fun searchInBlockedContact(blockedContact: BlockedContactToDB, query: String): Boolean {
        val searchQuery = query.lowercase().trim()
        
        // Tìm kiếm chính xác theo tên
        val nameMatches = blockedContact.fileAs?.lowercase()?.contains(searchQuery)
        
        // Tìm kiếm chứa theo số điện thoại
        val phoneMatches = blockedContact.primaryPhone?.replace(Regex("[^0-9+]"), "")?.contains(searchQuery) == true
        
        return nameMatches == true || phoneMatches
    }

    /**
     * Thực hiện tìm kiếm khi nhấn nút search
     */
    fun onSearchSubmit() {
        performSearch(_uiState.value.searchQuery)
    }

    /**
     * Xóa tìm kiếm
     */
    fun clearSearch() {
        _uiState.update { 
            it.copy(
                searchQuery = "",
                filteredContacts = it.allContacts,
                filteredBlockContacts = it.blockContactsVlo
            ) 
        }
    }
}