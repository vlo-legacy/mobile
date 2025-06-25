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
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.config
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.RecentsHelper
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact
import com.f19.contacts.ui.state.ContactsScreenState
import com.f19.domain.usecase.call.GetFavoriteContactsUseCase
import com.f19.domain.usecase.user.GetCountryUseCase
import com.f19.local.model.CallLogEntry
import com.f19.local.repository.CallLogRepository
import com.f19.model.response.GetCountryResponse
import com.f19.model.response.GetFavoriteContactsResponse
//import com.f19.phone.data.CallLogRepository
//import com.f19.phone.ui.view.CallLogEntry
//import com.f19.phone.ui.view.CallType
//import com.f19.phone.ui.view.Seg
import com.f19.phone.ui.event.PhoneScreenEvent
import com.f19.phone.ui.state.PhoneScreenState
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.favorite_contacts.ItemData
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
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
    val favoriteContacts: SnapshotStateList<Contact> get() = _favoriteContacts

    private val recentsHelper = RecentsHelper(context)

    init {
        refreshCallLog()
        getFavoriteContacts()
        fetchFavoriteContacts()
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
//                _uiState.value.allLogs = groupCallsByDate(updatedCalls)
//                _uiState.value.recentCalls=calls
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
            dogs=listContactToItemData()
            _favoriteContacts.addAll(favorites)
        }
    }


    fun moveFavorite(from: ItemPosition, to: ItemPosition) {
        dogs = dogs.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
    }
    var dogs by mutableStateOf(emptyList<ItemData>())
    fun listContactToItemData(): List<ItemData>{
        return _uiState.value.favoriteCalls.mapIndexed { index, contact ->
            val title = if (index % 10 == 0) "Locked" else contact.name
            val isLocked = index % 10 == 0
            ItemData(
                title = title,
                key = "id${contact.id}",
                isLocked = isLocked
            )
        }
    }
    fun isFavoriteDragEnabled(draggedOver: ItemPosition, dragging: ItemPosition) = dogs.getOrNull(draggedOver.index)?.isLocked != true
//    fun isDogDragEnabled(draggedOver: ItemPosition, dragging: ItemPosition) = listContactToItemData().getOrNull(draggedOver.index)?.isLocked != true
}