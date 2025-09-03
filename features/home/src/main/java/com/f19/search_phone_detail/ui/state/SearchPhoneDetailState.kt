package com.f19.search_phone_detail.ui.state

import com.f19.model.SIMInfo
import com.f19.model.response.DataProfileByUserId
import com.f19.model.response.DataViewProfile
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchPhoneNumberDomainEntity

data class SearchPhoneDetailState(
    val isLoading: Boolean = false,
    val phoneInfo: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val ukPhoneInfo: DataProfileByUserId? = null,
    val dataViewProfile: DataViewProfile? = null,
    val showSelectSim: Boolean? = false,
    val simAccounts: List<SIMInfo> = emptyList(),
    val isFavourite: Boolean = false,
    val isBlock: Boolean = false,
    val reportCount: Int = 0,
)