package com.f19.search_personal_tax_identification_detail.ui.state

import com.f19.model.response.PersonalTaxDetailData
import com.f19.model.response.PersonalTaxDetailResponse
import com.f19.model.response.TaxInfo

data class SearchPersonalTaxIdentificationDetailState(
    val isLoading: Boolean = false,
    val taxInfo: PersonalTaxDetailData? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) 