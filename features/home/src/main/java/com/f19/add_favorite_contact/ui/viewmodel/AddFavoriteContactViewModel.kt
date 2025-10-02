package com.f19.add_favorite_contact.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.add_favorite_contact.ui.event.AddFavoriteContactEvent
import com.f19.add_favorite_contact.ui.state.AddFavoriteContactState
import com.f19.common.utils.PhoneUtil.checkPhoneValid
import com.f19.common.utils.formatPhoneToE164
import com.f19.domain.usecase.contact.impl.CreateFavoriteContactUseCase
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
import javax.inject.Inject

@HiltViewModel
class AddFavoriteContactViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val createFavoriteContactUseCase: CreateFavoriteContactUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddFavoriteContactState())
    val uiState: StateFlow<AddFavoriteContactState> = _uiState.asStateFlow()

    fun onEvent(event: AddFavoriteContactEvent) {
        when (event) {
            is AddFavoriteContactEvent.PhoneNumberChanged -> {
                handlePhoneNumberChanged(event.phoneNumber)
            }
            is AddFavoriteContactEvent.ContactNameChanged -> {
                handleContactNameChanged(event.name)
            }
            is AddFavoriteContactEvent.SubmitForm -> {
                submitForm()
            }
            is AddFavoriteContactEvent.ClearError -> {
                clearError()
            }
            is AddFavoriteContactEvent.ResetForm -> {
                resetForm()
            }
        }
    }

    private fun handlePhoneNumberChanged(phoneNumber: String) {
        val standardizedPhone = context.formatPhoneToE164(phoneNumber)
        val isValid = checkPhoneValid(standardizedPhone)
        
        _uiState.update { 
            it.copy(
                phoneNumber = phoneNumber,
                isPhoneNumberValid = isValid,
                isFormValid = isValid && it.contactName.isNotBlank()
            ) 
        }
    }

    private fun handleContactNameChanged(name: String) {
        _uiState.update { 
            it.copy(
                contactName = name,
                isFormValid = it.isPhoneNumberValid && name.isNotBlank()
            ) 
        }
    }

    private fun submitForm() {
        val currentState = _uiState.value
        
        if (!currentState.isFormValid) {
            _uiState.update { it.copy(error = "Vui lòng nhập đầy đủ thông tin") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            try {
                val request = CreateContactRequest(
                    contactId = context.formatPhoneToE164(currentState.phoneNumber),
                    primaryPhone = context.formatPhoneToE164(currentState.phoneNumber),
                    fileAs = currentState.contactName.ifBlank { currentState.phoneNumber }
                )
                
                createFavoriteContactUseCase.execute(request).onSuccess { response ->
                    Log.d("AddFavoriteContact", "Successfully created favorite contact: ${response.data?.id}")
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            success = true,
                            error = null
                        ) 
                    }
                }.onError { exception ->
                    Log.e("AddFavoriteContact", "Failed to create favorite contact", exception)
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "Lỗi: ${exception.message ?: "Không thể thêm vào yêu thích"}"
                        ) 
                    }
                }
            } catch (e: Exception) {
                Log.e("AddFavoriteContact", "Exception creating favorite contact", e)
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Lỗi: ${e.message ?: "Không thể thêm vào yêu thích"}"
                    ) 
                }
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun resetForm() {
        _uiState.update { 
            AddFavoriteContactState()
        }
    }
} 