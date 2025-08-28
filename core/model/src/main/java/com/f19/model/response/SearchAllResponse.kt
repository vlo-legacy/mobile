package com.f19.model.response

data class SearchAllResponse(
    val data: SearchAllData,
) {
    data class SearchAllData(
        val accounts: List<BankAccountInfo>,
        val hotlines: List<HotlineInfo>,
        val phones: List<PhoneNumberInfo>,
        val taxs: TaxData,
    )

    data class TaxData(
        val business: List<BusinessTaxInfo>,
        val person: List<TaxInfo>,
    )
}
