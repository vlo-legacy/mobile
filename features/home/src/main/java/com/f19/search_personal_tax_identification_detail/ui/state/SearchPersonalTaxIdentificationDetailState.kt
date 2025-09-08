package com.f19.search_personal_tax_identification_detail.ui.state

import com.f19.model.response.PersonalTaxInfoDomainEntity

data class SearchPersonalTaxIdentificationDetailState(
    val isLoading: Boolean = false,
    val taxInfo: PersonalTaxInfoDomainEntity? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
) 