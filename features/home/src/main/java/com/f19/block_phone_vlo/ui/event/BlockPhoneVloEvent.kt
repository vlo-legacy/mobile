package com.f19.block_phone_vlo.ui.event

import com.f19.block_phone_vlo.ui.state.CountryData
import com.f19.model.response.BlockedContactToDB

sealed class BlockPhoneVloEvent {
    data class PhoneNumberChanged(val number: String): BlockPhoneVloEvent()
    data class ContactNameChanged(val name: String): BlockPhoneVloEvent()
    data class CountrySelected(val country: CountryData): BlockPhoneVloEvent()
    data class CountrySearchQueryChanged(val query: String): BlockPhoneVloEvent()
    data class UpdateBlockContactsVlo(val contacts: List<BlockedContactToDB>): BlockPhoneVloEvent()
    data class UnblockContact(val phone: String): BlockPhoneVloEvent()
    object BlockPhoneClicked: BlockPhoneVloEvent()
    object FetchCountries: BlockPhoneVloEvent()
} 