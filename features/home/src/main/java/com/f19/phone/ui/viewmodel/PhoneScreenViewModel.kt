package com.f19.phone.ui.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.addBlockedNumber
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.extensions.deleteBlockedNumber
import com.f19.call.extensions.getBlockedNumbers
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.RecentsHelper
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.BlockedNumber
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.domain.usecase.call.GetFavoriteContactsUseCase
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
    application: Application,
    @ApplicationContext private val context: Context,
    private val getFavoriteContactsUseCase: GetFavoriteContactsUseCase,
) : AndroidViewModel(application) {

//    private val repo = CallLogRepository(application)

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
        getBlockContacts()
        fetchFavoriteContacts()
    }

//    private val allIds: StateFlow<Set<String>> = _uiState
//        .map { ui ->
//            ui.allLogs
//                .filterIsInstance<RecentCall>()
//                .map { it.id.toString() }
//                .toSet()
//        }
//        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    fun unblockPhone(){
        context.deleteBlockedNumber(_uiState.value.selectBlockedNumber?.number.toString())
        getBlockContacts()
        _uiState.update { it.copy(unblockSuccess =!_uiState.value.unblockSuccess) }

    }

    fun blockSelected(){
        _uiState.value.recentCallsToBlock.map { it.phoneNumber }.forEach { number ->
            context.addBlockedNumber(number)
        }
        getBlockContacts()
        _uiState.update { it.copy(blockSuccess=!_uiState.value.blockSuccess) }
        clearSelection()
    }

    fun selectBlock(blockedNumber:BlockedNumber){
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

    fun onDialPadClick() {
        viewModelScope.launch {
        }
    }

    private fun fetchFavoriteContacts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getFavoriteContactsUseCase.execute().onSuccess { response: GetFavoriteContactsResponse ->
                Log.e("fetchFavoriteContacts", "Ok")
            }.onFailure { ex ->
                Log.e("fetchFavoriteContacts", "Failed to fetch countries", ex)

            }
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

    private fun getBlockContacts() {
        val blockedNumbers = context.getBlockedNumbers()
        _uiState.update { it.copy(blocContacts = blockedNumbers) }
        Log.d("KHOATEST",_uiState.value.blocContacts.size.toString())
    }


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
}