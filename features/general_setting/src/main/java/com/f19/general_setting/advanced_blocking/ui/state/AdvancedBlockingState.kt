package com.f19.general_setting.advanced_blocking.ui.state

import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.model.SerialType
import com.f19.model.response.Country
import com.f19.model.response.CountryDomainEntity

data class AdvancedBlockingState(
    val blockValue: String = "",
    val selectedMatchType: SerialType = SerialType.STARTS_WITH,
    val selectedOption: String = "",
    val selectedCountry: CountryDomainEntity? = null,
    val selectedBlockedSerial: BlockBySerialEntity? = null,
    val selectedBlockedCountry: BlockByCountryEntity? = null,
    val countries: List<CountryDomainEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val blockedSerials: List<BlockBySerialEntity> = emptyList(),
    val blockedCountries: List<BlockByCountryEntity> = emptyList(),
    )

enum class Page(val value: String) {
    BLOCK_BY_COUNTRY("BLOCK_BY_COUNTRY"),
    BLOCK_BY_SERIAL("BLOCK_BY_SERIAL");

    override fun toString(): String = value
}