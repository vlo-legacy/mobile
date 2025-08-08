package com.f19.add_contact.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.add_contact.ui.state.AddContactScreenState
import com.f19.add_contact.ui.event.AddContactScreenEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddContactScreenViewModel : ViewModel() {

    private val _state = MutableStateFlow(AddContactScreenState())
    val state: StateFlow<AddContactScreenState> = _state.asStateFlow()

    fun handleEvent(event: AddContactScreenEvent) {
        when (event) {
            is AddContactScreenEvent.UpdateFirstName -> {
                _state.value = _state.value.copy(firstName = event.firstName)
            }
            is AddContactScreenEvent.UpdateLastName -> {
                _state.value = _state.value.copy(lastName = event.lastName)
            }
            is AddContactScreenEvent.UpdatePhoneNumber -> {
                _state.value = _state.value.copy(phoneNumber = event.phoneNumber)
            }
            is AddContactScreenEvent.UpdateCountryCode -> {
                _state.value = _state.value.copy(countryCode = event.countryCode)
            }
            is AddContactScreenEvent.SaveContact -> {
                saveContact()
            }
        }
    }

    private fun saveContact() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                // TODO: Implement contact saving logic
                // For now, just simulate a delay
                kotlinx.coroutines.delay(1000)
                
                // Validate required fields
                val currentState = _state.value
                if (currentState.firstName.isBlank()) {
                    _state.value = currentState.copy(
                        isLoading = false,
                        error = "Tên là bắt buộc"
                    )
                    return@launch
                }
                
                if (currentState.phoneNumber.isBlank()) {
                    _state.value = currentState.copy(
                        isLoading = false,
                        error = "Số điện thoại là bắt buộc"
                    )
                    return@launch
                }
                
                // TODO: Save contact to database
                _state.value = currentState.copy(isLoading = false)
                
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Có lỗi xảy ra: ${e.message}"
                )
            }
        }
    }
} 