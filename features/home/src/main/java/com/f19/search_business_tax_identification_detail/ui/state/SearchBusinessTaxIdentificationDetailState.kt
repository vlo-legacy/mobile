package com.f19.search_business_tax_identification_detail.ui.state

import com.f19.model.response.BusinessTaxInfo

data class SearchBusinessTaxIdentificationDetailState(
    val isLoading: Boolean = false,
    val taxInfo: BusinessTaxInfo? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) 