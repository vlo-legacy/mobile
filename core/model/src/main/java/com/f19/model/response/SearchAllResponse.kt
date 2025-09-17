package com.f19.model.response

import com.google.gson.annotations.SerializedName

data class SearchAllResponse(
    val data: SearchAllData?,
) {
    data class SearchAllData(
        val accounts: List<BankAccountInfo>?,
        val hotlines: List<HotlineInfo>?,
        val phones: List<PhoneNumberInfo>?,
        @SerializedName("tax")
        val taxs: TaxData?,
    )

    data class TaxData(
        val business: List<BusinessTaxInfo>?,
        val person: List<PersonalTaxInfoRemoteDto>?,
    )
}

data class SearchAllDomainEntity(
    val accounts: List<SearchBankAccountDomainEntity.BankAccountInfoDomainEntity> = emptyList(),
    val hotlines: List<SearchHotlineDomainEntity.HotlineInfoDomainEntity> = emptyList(),
    val phones: List<SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity> = emptyList(),
    val business: List<BusinessTaxInfoDomainEntity> = emptyList(),
    val person: List<PersonalTaxInfoDomainEntity> = emptyList(),
)

fun SearchAllResponse.toDomainEntity(): SearchAllDomainEntity {
    return SearchAllDomainEntity(
        accounts = this.data?.accounts?.map { it.toDomainEntity() } ?: emptyList(),
        hotlines = this.data?.hotlines?.map { it.toDomainEntity() } ?: emptyList(),
        phones = this.data?.phones?.map { it.toDomainEntity() } ?: emptyList(),
        business = this.data?.taxs?.business?.map { it.toDomainEntity() } ?: emptyList(),
        person = this.data?.taxs?.person?.map { it.toDomainEntity() } ?: emptyList(),
    )
}