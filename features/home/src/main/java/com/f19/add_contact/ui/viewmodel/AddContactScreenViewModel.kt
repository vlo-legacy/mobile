package com.f19.add_contact.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.add_contact.ui.state.AddContactScreenState
import com.f19.add_contact.ui.event.AddContactScreenEvent
import com.f19.call.helpers.CallLogManager
import com.f19.call.model.Events
import com.f19.common.utils.PhoneUtil.formatPhoneToE164
import com.f19.domain.repository.ContactRepository
import com.f19.domain.repository.ContactData
import com.f19.domain.usecase.user.impl.GetCountryUseCase
import com.f19.local.repository.CallLogLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.CountryData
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
class AddContactScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getCountryUseCase: GetCountryUseCase,
    private val contactRepository: ContactRepository,
    private val callLogLocalRepository: CallLogLocalRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AddContactScreenState())
    val state: StateFlow<AddContactScreenState> = _state.asStateFlow()

    private val callLogManager = CallLogManager(context, callLogLocalRepository)

    fun setPhoneNumber(phone: String) {
        _state.update { it.copy(phoneNumber = phone) }
    }

    init {
        fetchCountries()
    }

    fun handleEvent(event: AddContactScreenEvent) {
        when (event) {
            is AddContactScreenEvent.UpdateFirstName -> {
                _state.value = _state.value.copy(
                    firstName = event.firstName,
                    firstNameError = null // Clear error when user types
                )
            }
            is AddContactScreenEvent.CountrySearchQueryChanged -> {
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
            is AddContactScreenEvent.CountrySelected -> {
                _state.update { it.copy(selectedCountryData = event.country) }
            }
            is AddContactScreenEvent.UpdateLastName -> {
                _state.value = _state.value.copy(lastName = event.lastName)
            }
            is AddContactScreenEvent.UpdatePhoneNumber -> {
                _state.value = _state.value.copy(
                    phoneNumber = event.phoneNumber,
                    phoneNumberError = null // Clear error when user types
                )
            }
            is AddContactScreenEvent.UpdateCountryCode -> {
                _state.value = _state.value.copy(countryCode = event.countryCode)
            }
            is AddContactScreenEvent.SaveContact -> {
                saveContact()
            }
            is AddContactScreenEvent.ShowImagePickerBottomSheet -> {
                _state.value = _state.value.copy(showImagePickerBottomSheet = true)
            }
            is AddContactScreenEvent.HideImagePickerBottomSheet -> {
                _state.value = _state.value.copy(showImagePickerBottomSheet = false)
            }
            is AddContactScreenEvent.TakePhoto -> {
                // Camera functionality is handled in the UI layer
                _state.value = _state.value.copy(showImagePickerBottomSheet = false)
            }
            is AddContactScreenEvent.ChooseFromGallery -> {
                // Gallery picker functionality is handled in the UI layer
                _state.value = _state.value.copy(showImagePickerBottomSheet = false)
            }
            is AddContactScreenEvent.DeleteCurrentPhoto -> {
                _state.value = _state.value.copy(
                    profileImageUri = null,
                    showImagePickerBottomSheet = false
                )
            }
            is AddContactScreenEvent.UpdateProfileImage -> {
                _state.value = _state.value.copy(profileImageUri = event.imageUri)
            }
            is AddContactScreenEvent.ShowPermissionDeniedDialog -> {
                _state.value = _state.value.copy(showPermissionDeniedDialog = true)
            }
            is AddContactScreenEvent.HidePermissionDeniedDialog -> {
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
                            code = country.phoneCode,
                            regionCode = country.code
                        )
                    } ?: emptyList()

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
                                    code = "+84",
                                    regionCode = "VN"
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

    private fun saveContact() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            try {
                // Validate required fields
                val currentState = _state.value
                var hasError = false
                
                // Validate first name
//                if (currentState.firstName.trim().isBlank()) {
//                    _state.value = currentState.copy(
//                        firstNameError = "Trường này không được để trống"
//                    )
//                    hasError = true
//                }
                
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

                // Check if contact already exists
                val contactExists = contactRepository.checkContactExists(currentState.phoneNumber)
                if (contactExists) {
                    _state.value = currentState.copy(
                        isLoading = false,
                        error = "Số điện thoại này đã tồn tại trong danh bạ"
                    )
                    return@launch
                }
                
                // Create contact data
                val contactData = ContactData(
                    firstName = currentState.firstName.trim(),
                    lastName = currentState.lastName.trim(),
                    phoneNumber = formatPhoneToE164(currentState.phoneNumber, currentState.selectedCountryData.regionCode),
                    profileImageUri = currentState.profileImageUri
                )
                
                // Save contact to device contacts
                val result = contactRepository.saveContact(contactData)
                result.fold(
                    onSuccess = {

                        callLogManager.updateNameForPhoneNumber(currentState.phoneNumber, "${currentState.firstName} ${currentState.lastName}".trim(), photo = currentState.profileImageUri?:"")
                        _state.value = currentState.copy(
                            isLoading = false,
                            success = "Thêm vào danh bạ thành công"
                        )
                        EventBus.getDefault().post(Events.RefreshContacts)
                    },
                    onFailure = { exception ->
                        _state.value = currentState.copy(
                            isLoading = false,
                            error = "Không thể lưu liên hệ: ${exception.message}"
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