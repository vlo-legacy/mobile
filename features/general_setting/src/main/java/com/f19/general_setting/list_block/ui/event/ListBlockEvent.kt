package com.f19.general_setting.list_block.ui.event

import com.f19.general_setting.list_block.ui.state.BlockFilterCriteriaChip
import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.model.response.BlockedContactToDB

sealed class ListBlockEvent {
    object BlockByGroupClicked : ListBlockEvent()
    
    // Load dữ liệu
//    object LoadBlockedContacts : ListBlockEvent()
//    object LoadBlockedSerials : ListBlockEvent()
//    object LoadBlockedCountries : ListBlockEvent()
//    object LoadAllData : ListBlockEvent()
    
    // Thay đổi tab
    data class TabChanged(val tab: BlockFilterCriteriaChip) : ListBlockEvent()

    data class SelectBlockedContact(val contact: BlockedContactToDB) : ListBlockEvent()
    data class SelectBlockedSerial(val serial: BlockBySerialEntity) : ListBlockEvent()
    data class SelectBlockedCountry(val country: BlockByCountryEntity) : ListBlockEvent()
    
    // Xóa dữ liệu
    data class DeleteBlockedContact(val contact: BlockedContactToDB) : ListBlockEvent()
    data class DeleteBlockedSerial(val serial: BlockBySerialEntity) : ListBlockEvent()
    data class DeleteBlockedCountry(val country: BlockByCountryEntity) : ListBlockEvent()
}