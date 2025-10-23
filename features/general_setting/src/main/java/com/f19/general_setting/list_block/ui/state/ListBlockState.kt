package com.f19.general_setting.list_block.ui.state

import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.model.ContactVloBlockEntity
import com.f19.model.response.BlockedContactToDB

data class ListBlockState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    
    // Dữ liệu từ các database
    val blockedContacts: List<BlockedContactToDB> = emptyList(),
    val blockedSerials: List<BlockBySerialEntity> = emptyList(),
    val blockedCountries: List<BlockByCountryEntity> = emptyList(),

    val selectBlockedContact:BlockedContactToDB?=null,
    val selectBlockedCountry:BlockByCountryEntity?=null,
    val selectBlockedSerial:BlockBySerialEntity?=null,
    
    // Tab được chọn
    val selectedTab: BlockFilterCriteriaChip = BlockFilterCriteriaChip.NUMBER,

    val success: String? = null,

    val selectEntity: Any? = null
)

enum class BlockFilterCriteriaChip{
    NUMBER, SERIAL, COUNTRY
}