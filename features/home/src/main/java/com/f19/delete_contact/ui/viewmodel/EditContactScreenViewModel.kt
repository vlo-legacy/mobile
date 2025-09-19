package com.f19.delete_contact.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.block_phone_vlo.ui.state.CountryData
import com.f19.call.extensions.getContactInfo
import com.f19.call.helpers.CallLogManager
import com.f19.call.model.Events
import com.f19.delete_contact.ui.event.EditContactScreenEvent
import com.f19.delete_contact.ui.state.EditContactScreenState
import com.f19.domain.repository.ContactRepository
import com.f19.domain.usecase.user.impl.GetCountryUseCase
import com.f19.local.repository.CallLogLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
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
class EditContactScreenViewModel @Inject constructor(
    private val getCountryUseCase: GetCountryUseCase,
    private val contactRepository: ContactRepository,
    private val callLogLocalRepository: CallLogLocalRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow(EditContactScreenState())
    val state: StateFlow<EditContactScreenState> = _state.asStateFlow()

    private val callLogManager = CallLogManager(context, callLogLocalRepository)

    fun setContactData(phone: String) {
        val dataPhoneInContact = context.getContactInfo(phone)
        _state.update { currentState ->
            val contactInfo = dataPhoneInContact
            
            // Find matching country if country code is available
            val matchingCountry = contactInfo?.countryCode?.let { code ->
                currentState.allCountries.find { it.code == code }
            }
            
            currentState.copy(
                phoneNumber = phone,
                dataInContact = dataPhoneInContact,
                firstName = contactInfo?.firstName ?: "",
                lastName = contactInfo?.lastName ?: "",
                profileImageUri = contactInfo?.photoUri,
                selectedCountryData = matchingCountry ?: currentState.selectedCountryData
            )
        }
    }

    init {
        fetchCountries()
    }

    fun handleEvent(event: EditContactScreenEvent) {
        when (event) {
            is EditContactScreenEvent.UpdateFirstName -> {
                _state.value = _state.value.copy(
                    firstName = event.firstName,
                    firstNameError = null // Clear error when user types
                )
            }
            is EditContactScreenEvent.CountrySearchQueryChanged -> {
                val query = event.query.trim()
                val filtered = if (query.isEmpty()) {
                    state.value.allCountries
                } else {
                    state.value.allCountries.filter {
                        it.name.contains(query, ignoreCase = true) ||
                                it.code.contains(query, ignoreCase = true)
                    }
                }

                val suggested = filtered.take(3)

                _state.update {
                    it.copy(
                        countrySearchQuery = event.query,
                        filteredCountries = filtered,
                        suggestedCountries = suggested
                    )
                }
            }
            is EditContactScreenEvent.CountrySelected -> {
                _state.update { it.copy(selectedCountryData = event.country) }
            }
            is EditContactScreenEvent.UpdateLastName -> {
                _state.value = _state.value.copy(lastName = event.lastName)
            }
            is EditContactScreenEvent.UpdatePhoneNumber -> {
                _state.value = _state.value.copy(
                    phoneNumber = event.phoneNumber,
                    phoneNumberError = null // Clear error when user types
                )
            }
            is EditContactScreenEvent.UpdateCountryCode -> {
                _state.value = _state.value.copy(countryCode = event.countryCode)
            }
            is EditContactScreenEvent.UpdateContact -> {
                updateContact()
            }
            is EditContactScreenEvent.ShowImagePickerBottomSheet -> {
                _state.value = _state.value.copy(showImagePickerBottomSheet = true)
            }
            is EditContactScreenEvent.HideImagePickerBottomSheet -> {
                _state.value = _state.value.copy(showImagePickerBottomSheet = false)
            }
            is EditContactScreenEvent.TakePhoto -> {
                // Camera functionality is handled in the UI layer
                _state.value = _state.value.copy(showImagePickerBottomSheet = false)
            }
            is EditContactScreenEvent.ChooseFromGallery -> {
                // Gallery picker functionality is handled in the UI layer
                _state.value = _state.value.copy(showImagePickerBottomSheet = false)
            }
            is EditContactScreenEvent.DeleteCurrentPhoto -> {
                _state.value = _state.value.copy(
                    profileImageUri = null,
                    showImagePickerBottomSheet = false
                )
            }
            is EditContactScreenEvent.UpdateProfileImage -> {
                _state.value = _state.value.copy(profileImageUri = event.imageUri)
            }
            is EditContactScreenEvent.ShowPermissionDeniedDialog -> {
                _state.value = _state.value.copy(showPermissionDeniedDialog = true)
            }
            is EditContactScreenEvent.HidePermissionDeniedDialog -> {
                _state.value = _state.value.copy(showPermissionDeniedDialog = false)
            }
        }
    }

    private fun fetchCountries() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            getCountryUseCase.execute()
                .onSuccess { response ->
                    val countries = response.data.content.map { country ->
                        CountryData(
                            imageUrl = country.imageUrl,
                            name = country.name,
                            code = country.phoneCode
                        )
                    }

                    _state.update {
                        it.copy(
                            isLoading = false,
                            allCountries = countries,
                            filteredCountries = countries,
                            suggestedCountries = countries.take(3),
                            selectedCountryData = countries.firstOrNull { it.code == "+84" }
                                ?: CountryData(
                                    imageUrl = "https://flagcdn.com/vn.svg",
                                    name = "Việt Nam",
                                    code = "+84"
                                )
                        )
                    }
                }
                .onError {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = it.error
                        )
                    }
                }
        }
    }

    private fun updateContact() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                // Validate required fields
                val currentState = _state.value
                var hasError = false
                
                // Validate first name
                if (currentState.firstName.trim().isBlank()) {
                    _state.value = currentState.copy(
                        firstNameError = "Trường này không được để trống"
                    )
                    hasError = true
                }
                
                // Validate phone number
                if (currentState.phoneNumber.trim().isBlank()) {
                    _state.value = currentState.copy(
                        phoneNumberError = "Trường này không được để trống"
                    )
                    hasError = true
                }
                
                if (hasError) {
                    _state.value = _state.value.copy(isLoading = false)
                    return@launch
                }
                
                // Check if contact exists before updating
                val contactExists = contactRepository.checkContactExists(currentState.phoneNumber)
                if (!contactExists) {
                    _state.value = currentState.copy(
                        isLoading = false,
                        error = "Liên hệ này không tồn tại trong danh bạ"
                    )
                    return@launch
                }
                
                // Create contact data for update
                val contactData = com.f19.domain.repository.ContactData(
                    firstName = currentState.firstName.trim(),
                    lastName = currentState.lastName.trim(),
                    phoneNumber = currentState.phoneNumber.trim(),
                    profileImageUri = currentState.profileImageUri
                )
                
                // Update contact in device contacts
                val result = contactRepository.updateContact(currentState.phoneNumber, contactData)
                result.fold(
                    onSuccess = {
                        callLogManager.updateNameForPhoneNumber(currentState.phoneNumber, "${currentState.firstName} ${currentState.lastName}".trim(),currentState.profileImageUri?:"")
                        _state.value = currentState.copy(
                            isLoading = false,
                            success = "Cập nhật liên hệ thành công"
                        )
                        EventBus.getDefault().post(Events.RefreshContacts)
                        // TODO: Navigate back or show success message
                    },
                    onFailure = { exception ->
                        _state.value = currentState.copy(
                            isLoading = false,
                            error = "Không thể cập nhật liên hệ: ${exception.message}"
                        )
                    }
                )
                
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Có lỗi xảy ra: ${e.message}"
                )
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, success = null) }
    }
} 