package com.f19.model.request

import com.f19.model.response.BankAccountInfo
import com.f19.model.response.HotlineInfo
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.google.gson.Gson

object SearchHistoryRequestHelper {
    
    private val gson = Gson()
    
    fun createPhoneNumberHistory(
        phoneNumberInfo: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity,
        avatar: String? = null,
        name: String? = null,
        number: String? = null
    ): CreateSearchHistoryRequest {
        val metadata = gson.fromJson(gson.toJson(phoneNumberInfo), Map::class.java) as Map<String, Any>
        
        return CreateSearchHistoryRequest(
            avatar = avatar,
            entityId = phoneNumberInfo.phone_id,
            entityType = "profile",
            metadata = metadata,
            name = name ?: phoneNumberInfo.name,
            number = number ?: phoneNumberInfo.number
        )
    }
    
    fun createBankAccountHistory(
        bankAccountInfo: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity,
        avatar: String? = null,
        name: String? = null,
        number: String? = null
    ): CreateSearchHistoryRequest {
        val metadata = gson.fromJson(gson.toJson(bankAccountInfo), Map::class.java) as Map<String, Any>
        
        return CreateSearchHistoryRequest(
            avatar = avatar,
            entityId = bankAccountInfo.bank_account_id,
            entityType = "bankAccount",
            metadata = metadata,
            name = name ?: bankAccountInfo.name,
            number = number ?: bankAccountInfo.number
        )
    }
    
    fun createHotlineHistory(
        hotlineInfo: SearchHotlineDomainEntity.HotlineInfoDomainEntity,
        avatar: String? = null,
        name: String? = null,
        number: String? = null
    ): CreateSearchHistoryRequest {
        val metadata = gson.fromJson(gson.toJson(hotlineInfo), Map::class.java) as Map<String, Any>
        
        return CreateSearchHistoryRequest(
            avatar = avatar,
            entityId = hotlineInfo.phone_id,
            entityType = "hotline",
            metadata = metadata,
            name = name ?: hotlineInfo.name,
            number = number ?: hotlineInfo.number
        )
    }
    
//    fun createTaxHistory(
//        taxData: Map<String, Any>,
//        entityId: String,
//        entityType: String,
//        avatar: String? = null,
//        name: String? = null,
//        number: String? = null
//    ): CreateSearchHistoryRequest {
//        return CreateSearchHistoryRequest(
//            avatar = avatar,
//            entityId = entityId,
//            entityType = entityType,
//            metadata = taxData,
//            name = name,
//            number = number
//        )
//    }
}
