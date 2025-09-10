package com.f19.contact_to_favourite.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getMyContactsCursor
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.call.helpers.ContactsHelper
import com.f19.call.helpers.FavoriteContactManager
import com.f19.call.helpers.MyContactsContentProvider
import com.f19.call.helpers.SMT_PRIVATE
import com.f19.call.model.Events
import com.f19.call.model.contacts.Contact
import com.f19.contact_to_favourite.ui.event.ContactToFavouriteEvent
import com.f19.contact_to_favourite.ui.state.ContactToFavouriteState
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.model.ContactLocal
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateContactRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@HiltViewModel
class ContactToFavouriteViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase,
    private val favoriteContactLocalRepository: FavoriteContactLocalRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContactToFavouriteState())
    val state: StateFlow<ContactToFavouriteState> = _uiState.asStateFlow()
    private val favoriteContactManager = FavoriteContactManager(
        context,
        favoriteContactLocalRepository,
        createFavoriteContactUseCase,
        null,
        null,
        null
    )

    init {
        getContacts()
    }

    fun onEvent(event: ContactToFavouriteEvent) {
        when (event) {
            is ContactToFavouriteEvent.OnBackClick -> {
                // Xử lý sự kiện quay lại
            }
            is ContactToFavouriteEvent.OnSearchClick -> {
                _uiState.update { it.copy(isSearching = true) }
            }
            is ContactToFavouriteEvent.OnSearchClose -> {
                _uiState.update { 
                    it.copy(
                        isSearching = false,
                        searchText = "",
                        matchingContacts = arrayListOf(),
                    )
                }
            }
            is ContactToFavouriteEvent.OnSearchClear -> {
                _uiState.update { 
                    it.copy(
                        searchText = "",
                        matchingContacts = arrayListOf(),
                    )
                }
            }
            is ContactToFavouriteEvent.OnSearchTextChange -> {
                _uiState.update { 
                    it.copy(
                        searchText = event.text,
                        matchingContacts = getMatchingContacts(event.text)
                    )
                }
            }
            is ContactToFavouriteEvent.OnContactClick -> {
                addContactToFavorites(event.contact)
            }
            is ContactToFavouriteEvent.OnClearMessage -> {
                _uiState.update { 
                    it.copy(
                        success = null,
                        error = null
                    )
                }
            }
        }
    }

    private fun addContactToFavorites(contact: Contact) {
//        viewModelScope.launch {
//            _uiState.update { it.copy(isLoading = true) }
//
//            try {
//                val phoneNumber = contact.phoneNumbers.firstOrNull()?.value?.toStandardPhoneNumberWithPlus()
//                if (phoneNumber.isNullOrBlank()) {
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            error = "Không tìm thấy số điện thoại của liên hệ này"
//                        )
//                    }
//                    return@launch
//                }
//
//                // Kiểm tra xem contact đã có trong favorites chưa
//                val isAlreadyFavorite = favoriteContactLocalRepository.isPhoneNumberInFavorites(phoneNumber)
//                if (isAlreadyFavorite) {
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            error = "Liên hệ này đã có trong danh sách yêu thích"
//                        )
//                    }
//                    return@launch
//                }
//
//                val request = CreateContactRequest(
//                    contactId = phoneNumber,
//                    primaryPhone = phoneNumber,
//                    fileAs = contact.name,
//                )
//
//                createFavoriteContactUseCase.execute(request).onSuccess { response ->
//                    Log.d(
//                        "ContactToFavourite",
//                        "Successfully created favorite contact: ${response.data.name}"
//                    )
//
//                    val favoriteContact = ContactLocal(
//                        id = response.data.id,
//                        name = response.data.name,
//                        phoneNumbers = response.data.phone.toStandardPhoneNumberWithPlus(),
//                        photoUri = contact.photoUri,
//                        starred = 1,
////                        lookupKey = "db local",
////                        contactId = contact.contactId.toLong()
//                    )
//
//                    // Lưu vào local database
//                    favoriteContactLocalRepository.insertFavoriteContact(favoriteContact)
//
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            success = "Đã thêm ${contact.name} vào danh sách yêu thích"
//                        )
//                    }
//                    EventBus.getDefault().post(Events.RefreshFavouriteContacts)
//                }.onError { ex ->
//                    Log.e("ContactToFavourite", "Failed to create favorite contact", ex)
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            error = "Lỗi: ${ex.message ?: "Không thể thêm vào danh sách yêu thích"}"
//                        )
//                    }
//                }
//            } catch (e: Exception) {
//                Log.e("ContactToFavourite", "Exception creating favorite contact", e)
//                _uiState.update {
//                    it.copy(
//                        isLoading = false,
//                        error = "Lỗi: ${e.message ?: "Không thể thêm vào danh sách yêu thích"}"
//                    )
//                }
//            }
//        }
        val phoneNumber = contact.phoneNumbers.firstOrNull()?.value
        favoriteContactManager.addToFavorites(
            viewModelScope,
            phoneNumber.toString(),
            contact.name,
            {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        success = "Đã thêm ${contact.name} vào danh sách yêu thích"
                    )
                }
            },
            { e ->
                _uiState.update { it.copy(isLoading = false, error = e) }
            }
        )
    }

    fun getMatchingContacts(query: String): List<Contact> {
        val cleanedQuery = query.trim()
        val matches = if (cleanedQuery.isBlank()) {
            emptyList()
        } else {
            _uiState.value.allContacts.filter { contact ->
                contact.name.contains(cleanedQuery, ignoreCase = true)
            }
        }
        return matches
    }

    fun getContacts() {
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
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null, success = null) }
    }
}