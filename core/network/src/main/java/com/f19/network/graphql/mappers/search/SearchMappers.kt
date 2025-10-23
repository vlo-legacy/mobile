package com.f19.network.graphql.mappers.search

import com.f19.model.response.BankAccountInfo
import com.f19.model.response.BusinessTaxInfo
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.HotlineInfo
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.PersonalTaxInfoRemoteDto
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchAllResponse
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.model.response.SearchHistoryData
import com.f19.model.response.SearchHistoryItem
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPersonalTaxDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.network.info.graphql.MySearchHistoriesQuery
import com.f19.network.info.graphql.SearchAllQuery
import com.google.gson.Gson

/**
 * Mappers for search GraphQL operations
 *
 * Maps search GraphQL query responses to domain entities
 *
 * **Backend Update:** All search operations now use searchAll query with type parameter.
 * Individual search queries (searchPhoneNumbers, searchBankAccounts, searchHotlines) are deprecated.
 */

/**
 * Maps SearchAll response (with type="phone") to SearchPhoneNumberDomainEntity
 *
 * Extracts phone results from searchAll query when filtered by type="phone"
 */
fun SearchAllQuery.Data.toPhoneNumberDomainEntity(): SearchPhoneNumberDomainEntity {
    return SearchPhoneNumberDomainEntity(
        content = this.searchAll?.phones?.mapNotNull { it?.toPhoneNumberInfoDomainEntity() }.orEmpty(),
        total = this.searchAll?.phones?.size ?: 0,
        page = 0, // SearchAll doesn't return pagination info for filtered types
        size = this.searchAll?.phones?.size ?: 0,
        totalPages = 1
    )
}

/**
 * Maps SearchAll Phone to PhoneNumberInfoDomainEntity
 */
private fun SearchAllQuery.Phone.toPhoneNumberInfoDomainEntity(): SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity {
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
        type = 0,
        updated_at = 0L, // Not available in GraphQL
        user_id = this.userId.orEmpty(),
        spam_score = this.spamScore ?: 0.0
    )
}

/**
 * Maps SearchAll response (with type="bank") to SearchBankAccountDomainEntity
 *
 * Extracts bank account results from searchAll query when filtered by type="bank"
 */
fun SearchAllQuery.Data.toBankAccountDomainEntity(): SearchBankAccountDomainEntity {
    return SearchBankAccountDomainEntity(
        content = this.searchAll?.accounts?.mapNotNull { it?.toBankAccountInfoDomainEntity() }.orEmpty(),
        total = this.searchAll?.accounts?.size ?: 0,
        page = 0, // SearchAll doesn't return pagination info for filtered types
        size = this.searchAll?.accounts?.size ?: 0,
        totalPages = 1
    )
}

/**
 * Maps SearchAll Account to BankAccountInfoDomainEntity
 */
private fun SearchAllQuery.Account.toBankAccountInfoDomainEntity(): SearchBankAccountDomainEntity.BankAccountInfoDomainEntity {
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
 * Maps SearchAll response (with type="hotline") to SearchHotlineDomainEntity
 *
 * Extracts hotline results from searchAll query when filtered by type="hotline"
 */
fun SearchAllQuery.Data.toHotlineDomainEntity(): SearchHotlineDomainEntity {
    return SearchHotlineDomainEntity(
        content = this.searchAll?.hotlines?.mapNotNull { it?.toHotlineInfoDomainEntity() }.orEmpty(),
        total = this.searchAll?.hotlines?.size ?: 0,
        page = 0, // SearchAll doesn't return pagination info for filtered types
        size = this.searchAll?.hotlines?.size ?: 0,
        totalPages = 1
    )
}

/**
 * Maps SearchAll Hotline to HotlineInfoDomainEntity
 */
private fun SearchAllQuery.Hotline.toHotlineInfoDomainEntity(): SearchHotlineDomainEntity.HotlineInfoDomainEntity {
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
 * Maps SearchAll response (with type="tax") to SearchPersonalTaxDomainEntity
 *
 * Extracts personal tax results from searchAll query when filtered by type="tax"
 */
fun SearchAllQuery.Data.toPersonalTaxDomainEntity(): SearchPersonalTaxDomainEntity {
    val personalTaxList = this.searchAll?.taxs?.firstOrNull()?.person?.mapNotNull {
        it?.toPersonalTaxInfoDomainEntity()
    }.orEmpty()

    return SearchPersonalTaxDomainEntity(
        content = personalTaxList,
        total = personalTaxList.size,
        page = 0, // SearchAll doesn't return pagination info for filtered types
        size = personalTaxList.size,
        totalPages = 1
    )
}

/**
 * Maps SearchAll Person to PersonalTaxInfoDomainEntity
 */
private fun SearchAllQuery.Person.toPersonalTaxInfoDomainEntity(): PersonalTaxInfoDomainEntity {
    return PersonalTaxInfoDomainEntity(
        registeredAddress = this.address.orEmpty(),
        contactEmail = "",
        contactPhone = this.phone.orEmpty(),
        taxOffice = "",
        status = "",
        createdAt = "",
        updatedAt = "",
        id = this.id,
        fullName = this.name.orEmpty(),
        taxNumber = this.taxCode.orEmpty(),
        identityNumber = "",
        birthDate = "",
        gender = 0,
        address = this.address.orEmpty()
    )
}

/**
 * Maps SearchAll response (with type="tax") to SearchBusinessTaxDomainEntity
 *
 * Extracts business tax results from searchAll query when filtered by type="tax"
 */
fun SearchAllQuery.Data.toBusinessTaxDomainEntity(): SearchBusinessTaxDomainEntity {
    val businessTaxList = this.searchAll?.taxs?.firstOrNull()?.business?.mapNotNull {
        it?.toBusinessTaxInfoDomainEntity()
    }.orEmpty()

    return SearchBusinessTaxDomainEntity(
        content = businessTaxList,
        total = businessTaxList.size,
        page = 0, // SearchAll doesn't return pagination info for filtered types
        size = businessTaxList.size,
        totalPages = 1
    )
}

/**
 * Maps SearchAll Business to BusinessTaxInfoDomainEntity
 */
private fun SearchAllQuery.Business.toBusinessTaxInfoDomainEntity(): BusinessTaxInfoDomainEntity {
    return BusinessTaxInfoDomainEntity(
        registeredAddress = this.address.orEmpty(),
        contactEmail = "",
        contactPhone = this.phone.orEmpty(),
        taxOffice = "",
        status = "",
        createdAt = "",
        updatedAt = "",
        id = this.id,
        businessName = this.name.orEmpty(),
        taxNumber = this.taxCode.orEmpty(),
        businessType = this.businessType.orEmpty(),
        legalRepresentative = "",
        establishmentDate = ""
    )
}

/**
 * Maps SearchAll response to SearchAllResponse
 */
fun SearchAllQuery.Data.toResponse(): SearchAllResponse {
    return SearchAllResponse(
        data = SearchAllResponse.SearchAllData(
            accounts = this.searchAll?.accounts?.mapNotNull { it?.toBankAccountInfo() },
            hotlines = this.searchAll?.hotlines?.mapNotNull { it?.toHotlineInfo() },
            phones = this.searchAll?.phones?.mapNotNull { it?.toPhoneNumberInfo() },
            taxs = this.searchAll?.taxs?.firstOrNull()?.let { tax ->
                SearchAllResponse.TaxData(
                    business = tax.business?.mapNotNull { it?.toBusinessTaxInfo() }.orEmpty(),
                    person = tax.person?.mapNotNull { it?.toPersonTaxInfo() }.orEmpty()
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
 * Maps MySearchHistories response to SearchHistoryResponse
 */
fun MySearchHistoriesQuery.Data.toSearchHistoryResponse(): SearchHistoryResponse {
    return SearchHistoryResponse(
        data = SearchHistoryData(
            content = this.mySearchHistories?.data?.mapNotNull { it?.toSearchHistoryItem() }.orEmpty(),
            total = this.mySearchHistories?.total ?: 0,
            page = this.mySearchHistories?.page ?: 0,
            size = this.mySearchHistories?.size ?: 0,
            totalPages = this.mySearchHistories?.totalPages ?: 0
        ),
        code = 200,
        message = "Success",
        success = true
    )
}

/**
 * Maps SearchHistory to SearchHistoryItem
 *
 * IMPORTANT: Maintains nullability contract - all fields remain nullable as per SearchHistoryItem.
 * Empty strings are NOT used as defaults to preserve proper null semantics for UI/business logic.
 */
fun MySearchHistoriesQuery.Data1.toSearchHistoryItem(): SearchHistoryItem {
    // Parse metadata JSON string to Map
    val metadataMap = this.metadata?.let { jsonString ->
        try {
            @Suppress("UNCHECKED_CAST")
            Gson().fromJson(jsonString, Map::class.java) as? Map<String, Any>
        } catch (e: Exception) {
            null
        }
    }

    return SearchHistoryItem(
        id = this.id,
        userId = null, // Not available in GraphQL schema
        entityType = this.entityType,
        createdAt = this.createdAt?.toString(),
        entityId = this.entityId,
        name = this.name,
        number = this.number,
        avatar = this.avatar,
        metadata = metadataMap
    )
}
