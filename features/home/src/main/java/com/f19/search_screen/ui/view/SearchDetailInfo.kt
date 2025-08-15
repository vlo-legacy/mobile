package com.f19.search_screen.ui.view

import com.f19.model.response.BankAccountInfo
import com.f19.model.response.BusinessTaxInfo
import com.f19.model.response.HotlineInfo
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.TaxInfo

sealed class SearchDetailInfo {
    data class PhoneNumberDetail(val info: PhoneNumberInfo?) : SearchDetailInfo()
    data class BankAccountDetail(val info: BankAccountInfo?) : SearchDetailInfo()
    data class TaxDetail(val info: TaxInfo?) : SearchDetailInfo()
    data class BusinessTaxDetail(val info: BusinessTaxInfo?) : SearchDetailInfo()
    data class HotlineDetail(val info: HotlineInfo?) : SearchDetailInfo()
}