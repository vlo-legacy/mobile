package com.f19.block_phone_vlo.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.helpers.BlockedContactManager
import com.f19.domain.usecase.call.impl.GetBlockedCountriesUseCase
import com.f19.domain.usecase.call.impl.GetBlockedSerialPhoneNumbersUseCase
import com.f19.domain.usecase.contact.impl.GetBlockedContactsUseCase
import com.f19.model.response.BlockedContactToDB
import com.f19.phone.ui.state.PhoneScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel

class BlockContactListViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getBlockedContactsUseCase: GetBlockedContactsUseCase,
    private val getBlockedCountriesUseCase: GetBlockedCountriesUseCase,
    private val getBlockedSerialPhoneNumbersUseCase: GetBlockedSerialPhoneNumbersUseCase,
): ViewModel() {
    private val _blockContacts = MutableStateFlow<List<BlockedContactToDB>>(arrayListOf())
    val blockContacts = _blockContacts.asStateFlow()

    private val blockedContactManager = BlockedContactManager(
        context,
        getBlockedContactsUseCase,
        getBlockedCountriesUseCase,
        getBlockedSerialPhoneNumbersUseCase
    )

    init {
        setupBlockedContactsObserver()
    }

    private fun setupBlockedContactsObserver() {
        blockedContactManager.setupBlockedContactsObserver(
            coroutineScope = viewModelScope,
            onContactsChanged = { contacts ->
                _blockContacts.update { contacts }
            },
            onError = { e ->
            }
        )
    }

}