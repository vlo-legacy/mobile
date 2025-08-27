package com.f19.contacts.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.hasContactsPermissions
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.model.contacts.Contact
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.RecentCall
import com.f19.contacts.ui.state.ContactsScreenState
import com.f19.contacts.ui.state.Seg
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.local.repository.ProfileLocalRepository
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
        viewModelScope.launch {
            try {
                // Lấy Flow từ database để lắng nghe thay đổi
                getBlockedContactsUseCase.getBlockedContactsFlow().collectLatest { contacts ->
                    Log.d("setupBlockedContactsObserver", "Database changed: ${contacts?.size ?: 0} contacts")
                    _uiState.update { 
                        it.copy(
                            blockContactsVlo = contacts ?: emptyList(),
                            filteredBlockContacts = contacts ?: emptyList(), // Khởi tạo filteredBlockContacts
                            isLoading = false
                        ) 
                    }
                }
            } catch (e: Exception) {
                Log.e("setupBlockedContactsObserver", "Error observing blocked contacts", e)
            }
        }
    }

    fun getContacts(){
        val privateCursor = context.getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ContactsHelper(context).getContacts(showOnlyContactsWithNumbers = true) { contacts ->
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
            
            // Kiểm tra profile cho tất cả contacts
            checkProfilesForContacts(allContacts)
        }
    }

     fun fetchBlockedContactsVlo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Kiểm tra xem có dữ liệu trong local DB không
                val localContacts = getBlockedContactsUseCase.getBlockedContacts().getOrNull() ?: emptyList()
                
                if (localContacts.isEmpty()) {
                    // Lần đầu: Gọi API và lưu vào DB
                    Log.d("fetchBlockedContactsVlo", "First time - calling API and saving to DB")
                    loadBlockedContactsFromAPIAndSaveToDB()
                } else {
                    // Những lần sau: Dữ liệu sẽ được cập nhật tự động qua Flow observer
                    Log.d("fetchBlockedContactsVlo", "Subsequent time - data will be updated via Flow observer")
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                Log.e("fetchBlockedContactsVlo", "Error in fetchBlockedContactsVlo", e)
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun loadBlockedContactsFromAPIAndSaveToDB() {
        try {
            getBlockedContactsUseCase.execute().onSuccess { response: GetBlockedContactsResponse ->
                Log.d("fetchBlockedContactsVlo", "API call successful: ${response.data.content.size} contacts")
                // Dữ liệu sẽ được cập nhật tự động qua Flow observer sau khi lưu vào DB
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { ex ->
                Log.e("fetchBlockedContactsVlo", "Failed to fetch blocked contacts from API", ex)
                _uiState.update { it.copy(isLoading = false) }
            }
        } catch (e: Exception) {
            Log.e("fetchBlockedContactsVlo", "Exception in loadBlockedContactsFromAPIAndSaveToDB", e)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun buildSectionMap() {
        sectionMap.clear()
        var currentIndex = 0
        
        val groupedContacts = _uiState.value.allContacts
            .groupBy { contact ->
                contact.name.firstOrNull()?.uppercaseChar() ?: '#'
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
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                getBlockedContactsUseCase.removeBlockedContact(phone).onSuccess { response ->
                    Log.d("removeBlockedContact", "Successfully removed blocked contact: $phone")
                    // UI sẽ tự động cập nhật qua Flow observer
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            unblockSuccess = !it.unblockSuccess  // Trigger UI update
                        )
                    }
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
                Log.d("ContactsScreenViewModel", "Checked profiles for ${contacts.size} contacts, found ${profileMap.values.count { it }} profiles")
                
            } catch (e: Exception) {
                Log.e("ContactsScreenViewModel", "Error checking profiles for contacts", e)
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
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val request = CreateBlockContactRequest(
                    primaryPhone = phone?.toStandardPhoneNumber(),
                    fileAs = name,
                )

                getBlockedContactsUseCase.createBlockedContact(request).onSuccess { response ->
                    // UI sẽ tự động cập nhật qua Flow observer
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            blockSuccess = !it.blockSuccess  // Trigger UI update
                        )
                    }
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
        } else {
            // Tìm kiếm trong MY_CONTACT
            val filteredContacts = _uiState.value.allContacts.filter { contact ->
                searchInContact(contact, query)
            }

            // Tìm kiếm trong BLOCK_CONTACT
            val filteredBlockContacts = _uiState.value.blockContactsVlo.filter { blockedContact ->
                searchInBlockedContact(blockedContact, query)
            }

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