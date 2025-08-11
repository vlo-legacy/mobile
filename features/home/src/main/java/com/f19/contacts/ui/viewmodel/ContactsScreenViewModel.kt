package com.f19.contacts.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.contacts.ui.state.ContactsScreenState
import com.f19.contacts.ui.state.Seg
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.model.response.GetBlockedContactsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList


@HiltViewModel
class ContactsScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactsScreenState())
    val state = _uiState.asStateFlow()

    val sectionMap = mutableMapOf<Char, Int>()

    init {
        getContacts()
        fetchBlockedContactsVlo()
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

            _uiState.update { it.copy(allContacts = allContacts) }

//            (activity as MainActivity).cacheContacts()
//
//            activity?.runOnUiThread {
//                gotContacts(contacts)
//                callback?.invoke()
//            }

            buildSectionMap()
        }
    }

     fun fetchBlockedContactsVlo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getBlockedContactsUseCase.execute().onSuccess { response: GetBlockedContactsResponse ->
                Log.d("fetchBlockedContactsVlo", "API call successful: ${response.data.content.size} contacts")


                _uiState.update { it.copy(isLoading = false, blockContactsVlo = response.data.content) }
            }.onFailure { ex ->
                Log.e("fetchBlockedContactsVlo", "Failed to fetch blocked contacts", ex)
                _uiState.update { it.copy(isLoading = false) }
            }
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
}