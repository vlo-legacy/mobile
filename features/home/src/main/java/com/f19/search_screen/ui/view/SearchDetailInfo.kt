package com.f19.search_screen.ui.view

import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPersonalTaxDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity

sealed class SearchDetailInfo {
    data class PhoneNumberDetail(val info: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity) : SearchDetailInfo()
    data class BankAccountDetail(val info: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity) : SearchDetailInfo()
    data class TaxDetail(val info: PersonalTaxInfoDomainEntity) : SearchDetailInfo()
    data class BusinessTaxDetail(val info: BusinessTaxInfoDomainEntity) : SearchDetailInfo()
    data class HotlineDetail(val info: SearchHotlineDomainEntity.HotlineInfoDomainEntity) : SearchDetailInfo()
}