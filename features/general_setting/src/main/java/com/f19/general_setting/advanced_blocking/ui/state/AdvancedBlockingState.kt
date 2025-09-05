package com.f19.general_setting.advanced_blocking.ui.state

import com.f19.model.response.Country
import com.f19.model.response.CountryDomainEntity

data class AdvancedBlockingState(
    val blockValue: String = "",
    val selectedMatchType: String = "",
    val selectedCountry: CountryDomainEntity? = null,
    val countries: List<CountryDomainEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null
)

enum class Page(val value: String) {
    BLOCK_BY_KEY_WORD("BLOCK_BY_KEY_WORD"),
    BLOCK_BY_COUNTRY("BLOCK_BY_COUNTRY"),
    BLOCK_BY_SERIAL("BLOCK_BY_SERIAL");

    override fun toString(): String = value
}