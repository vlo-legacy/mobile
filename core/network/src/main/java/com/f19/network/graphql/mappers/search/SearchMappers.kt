package com.f19.network.graphql.mappers.search

import com.f19.model.response.BankAccountInfo
import com.f19.model.response.BusinessTaxInfo
import com.f19.model.response.HotlineInfo
import com.f19.model.response.PersonalTaxInfoRemoteDto
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchAllResponse
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchHistoryData
import com.f19.model.response.SearchHistoryItem
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.network.search.graphql.CreateSearchHistoryMutation
import com.f19.network.search.graphql.GetMySearchHistoriesQuery
import com.f19.network.search.graphql.SearchAllQuery
import com.f19.network.search.graphql.SearchBankAccountsQuery
import com.f19.network.search.graphql.SearchHotlinesQuery
import com.f19.network.search.graphql.SearchPhoneNumbersQuery

/**
 * Mappers for search GraphQL operations
 *
 * Maps search GraphQL query responses to domain entities
 */

/**
 * Maps SearchPhoneNumbers response to SearchPhoneNumberDomainEntity
 */
fun SearchPhoneNumbersQuery.Data.toDomainEntity(): SearchPhoneNumberDomainEntity {
    return SearchPhoneNumberDomainEntity(
        content = this.searchPhoneNumbers.data.map { it.toDomainEntity() },
        total = this.searchPhoneNumbers.total,
        page = this.searchPhoneNumbers.page,
        size = this.searchPhoneNumbers.size,
        totalPages = this.searchPhoneNumbers.totalPages
    )
}

/**
 * Maps PhoneSearchItem to PhoneNumberInfoDomainEntity
 */
fun SearchPhoneNumbersQuery.Data1.toDomainEntity(): SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity {
    return SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity(
        classification = this.classification.orEmpty(),
        avatar = this.avatar.orEmpty(),
        created_at = 0L, // Not available in GraphQL
        name = this.name.orEmpty(),
        number = this.number.orEmpty(),
        phone_id = this.phoneId.orEmpty(),
        phone_type = this.phoneType.orEmpty(),
        profile_id = this.identificationId.orEmpty(),
        spam_type = this.type.orEmpty(),
        type = this.spamScore ?: 0,
        updated_at = 0L, // Not available in GraphQL
        user_id = this.userId.orEmpty(),
        spam_score = this.spamScore?.toDouble() ?: 0.0
    )
}

/**
 * Maps SearchBankAccounts response to SearchBankAccountDomainEntity
 */
fun SearchBankAccountsQuery.Data.toDomainEntity(): SearchBankAccountDomainEntity {
    return SearchBankAccountDomainEntity(
        content = this.searchBankAccounts.data.map { it.toDomainEntity() },
        total = this.searchBankAccounts.total,
        page = this.searchBankAccounts.page,
        size = this.searchBankAccounts.size,
        totalPages = this.searchBankAccounts.totalPages
    )
}

/**
 * Maps BankAccountSearchItem to BankAccountInfoDomainEntity
 */
fun SearchBankAccountsQuery.Data1.toDomainEntity(): SearchBankAccountDomainEntity.BankAccountInfoDomainEntity {
    return SearchBankAccountDomainEntity.BankAccountInfoDomainEntity(
        bank_account_id = "", // Not available in GraphQL
        bank_code = "", // Not available in GraphQL
        bank_name = this.bankName.orEmpty(),
        bank_swift_code = "", // Not available in GraphQL
        bank_image_url = "", // Not available in GraphQL
        name = this.accountHolder.orEmpty(),
        number = this.accountNumber,
        type = 0 // Not available in GraphQL
    )
}

/**
 * Maps SearchHotlines response to SearchHotlineDomainEntity
 */
fun SearchHotlinesQuery.Data.toDomainEntity(): SearchHotlineDomainEntity {
    return SearchHotlineDomainEntity(
        content = this.searchHotlines.data.map { it.toDomainEntity() },
        total = this.searchHotlines.total,
        page = this.searchHotlines.page,
        size = this.searchHotlines.size,
        totalPages = this.searchHotlines.totalPages
    )
}

/**
 * Maps HotlineSearchItem to HotlineInfoDomainEntity
 */
fun SearchHotlinesQuery.Data1.toDomainEntity(): SearchHotlineDomainEntity.HotlineInfoDomainEntity {
    return SearchHotlineDomainEntity.HotlineInfoDomainEntity(
        classification = this.category.orEmpty(),
        name = this.name,
        number = this.number,
        phone_id = "", // Not available in GraphQL
        phone_type = "", // Not available in GraphQL
        spam_score = 0.0, // Not available in GraphQL
        type = "", // Not available in GraphQL
        user_id = "" // Not available in GraphQL
    )
}

/**
 * Maps SearchAll response to SearchAllResponse
 */
fun SearchAllQuery.Data.toResponse(): SearchAllResponse {
    return SearchAllResponse(
        data = SearchAllResponse.SearchAllData(
            accounts = this.searchAll.accounts?.map { it.toBankAccountInfo() },
            hotlines = this.searchAll.hotlines?.map { it.toHotlineInfo() },
            phones = this.searchAll.phones?.map { it.toPhoneNumberInfo() },
            taxs = this.searchAll.tax?.let {
                SearchAllResponse.TaxData(
                    business = it.business.map { business -> business.toBusinessTaxInfo() },
                    person = it.person.map { person -> person.toPersonTaxInfo() }
                )
            }
        )
    )
}

private fun SearchAllQuery.Phone.toPhoneNumberInfo(): PhoneNumberInfo {
    return PhoneNumberInfo(
        classification = this.classification,
        avatar = this.avatar,
        created_at = 0L,
        name = this.name,
        number = this.number,
        phone_id = this.phoneId,
        phone_type = this.phoneType,
        profile_id = this.identificationId,
        spam_type = this.type,
        type = 0,
        updated_at = 0L,
        user_id = this.userId,
        spam_score = this.spamScore?.toDouble()
    )
}

private fun SearchAllQuery.Account.toBankAccountInfo(): BankAccountInfo {
    return BankAccountInfo(
        bank_account_id = "",
        bank_code = "",
        bank_name = this.bankName,
        bank_swift_code = "",
        bank_image_url = "",
        name = this.accountHolder,
        number = this.accountNumber,
        type = 0
    )
}

private fun SearchAllQuery.Hotline.toHotlineInfo(): HotlineInfo {
    return HotlineInfo(
        classification = this.category.orEmpty(),
        name = this.name,
        number = this.number,
        phone_id = "",
        phone_type = "",
        spam_score = 0.0,
        type = "",
        user_id = ""
    )
}

private fun SearchAllQuery.Person.toPersonTaxInfo(): PersonalTaxInfoRemoteDto {
    return PersonalTaxInfoRemoteDto(
        registeredAddress = this.address.orEmpty(),
        contactEmail = null,
        contactPhone = this.phone.orEmpty(),
        taxOffice = null,
        status = null,
        createdAt = null,
        updatedAt = null,
        id = this.id,
        fullName = this.name.orEmpty(),
        taxNumber = this.taxCode.orEmpty(),
        identityNumber = null,
        birthDate = null,
        gender = null,
        address = this.address.orEmpty()
    )
}

private fun SearchAllQuery.Business.toBusinessTaxInfo(): BusinessTaxInfo {
    return BusinessTaxInfo(
        registeredAddress = this.address.orEmpty(),
        contactEmail = null,
        contactPhone = this.phone.orEmpty(),
        taxOffice = null,
        status = null,
        createdAt = null,
        updatedAt = null,
        id = this.id,
        businessName = this.name.orEmpty(),
        taxNumber = this.taxCode.orEmpty(),
        businessType = this.businessType.orEmpty(),
        legalRepresentative = null,
        establishmentDate = null
    )
}

/**
 * Maps GetMySearchHistories response to SearchHistoryResponse
 */
fun GetMySearchHistoriesQuery.Data.toSearchHistoryResponse(): SearchHistoryResponse {
    return SearchHistoryResponse(
        data = SearchHistoryData(
            content = this.mySearchHistories.data.map { it.toSearchHistoryItem() },
            total = this.mySearchHistories.total,
            page = this.mySearchHistories.page,
            size = this.mySearchHistories.size,
            totalPages = this.mySearchHistories.totalPages
        ),
        code = 200,
        message = "Success",
        success = true
    )
}

/**
 * Maps SearchHistoryWithEntry to SearchHistoryItem
 * Flattens the searchEntry fields into the parent SearchHistoryItem
 */
fun GetMySearchHistoriesQuery.Data1.toSearchHistoryItem(): SearchHistoryItem {
    // Parse metadata JSON string to Map
    val metadataMap = this.searchEntry.metadata?.let { jsonString ->
        try {
            @Suppress("UNCHECKED_CAST")
            com.google.gson.Gson().fromJson(jsonString, Map::class.java) as? Map<String, Any>
        } catch (e: Exception) {
            null
        }
    }

    return SearchHistoryItem(
        id = this.id,
        userId = this.userId,
        entityType = this.entityType,
        createdAt = this.createdAt,
        entityId = this.searchEntry.entityId,
        name = this.searchEntry.name,
        number = this.searchEntry.number,
        avatar = this.searchEntry.avatar,
        metadata = metadataMap
    )
}
