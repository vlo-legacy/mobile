package com.f19.network.graphql.mappers.info

import com.f19.model.response.BlockBySerialPhoneNumberDomainEntity
import com.f19.model.response.BlockedContactDomainEntity
import com.f19.model.response.BlockedContactsDataDomainEntity
import com.f19.model.response.BlockedCountriesDataDomainEntity
import com.f19.model.response.BlockedCountryItemDomainEntity
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.ContentDomainEntity
import com.f19.model.response.DataDomainEntity
import com.f19.model.response.GetBlockedContactsDomainEntity
import com.f19.model.response.GetBlockedCountriesDomainEntity
import com.f19.model.response.GetContactHistoryRequestDomainEntity
import com.f19.model.response.GetContactRequestDomainEntity
import com.f19.model.response.GetFavoriteContactsDomainEntity
import com.f19.model.response.GetGivenNameDomainEntity
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SpamItemDomainEntity
import com.f19.model.response.SpamListDomainEntity
import com.f19.model.response.GetCountryDomainEntity
import com.f19.model.response.GetCountryDomainData
import com.f19.model.response.CountryDomainEntity
import com.f19.model.response.GetListBankDomainEntity
import com.f19.model.response.BankListDataDomainEntity
import com.f19.model.response.BankInfoDomainEntity
import com.f19.network.info.graphql.CreateBlockByCountryMutation
import com.f19.network.info.graphql.CreateBlockBySerialMutation
import com.f19.network.info.graphql.GetBlockedContactsQuery
import com.f19.network.info.graphql.GetBlockedCountriesQuery
import com.f19.network.info.graphql.GetBusinessTaxInfoQuery
import com.f19.network.info.graphql.GetContactRequestHistoriesQuery
import com.f19.network.info.graphql.GetContactRequestsQuery
import com.f19.network.info.graphql.GetFavoriteContactsQuery
import com.f19.network.info.graphql.GetPersonalTaxInfoQuery
import com.f19.network.info.graphql.GetSpamListHmacQuery
import com.f19.network.info.graphql.GetCountriesQuery
import com.f19.network.info.graphql.GetBanksQuery

/**
 * Mappers for Info GraphQL Service
 *
 * This file contains extension functions to map GraphQL responses to domain entities.
 * Covers: Tax Info, Contacts, Given Names, Contact Requests, Block by Country, Spam Lists
 */

// ====================================================================================
// TAX INFORMATION MAPPERS
// ====================================================================================

/**
 * Maps GetPersonalTaxInfo GraphQL response to PersonalTaxInfoDomainEntity
 */
fun GetPersonalTaxInfoQuery.Data.toDomainEntity(): PersonalTaxInfoDomainEntity {
    val taxInfo = this.personalTaxInfo
    return PersonalTaxInfoDomainEntity(
        registeredAddress = "",
        contactEmail = taxInfo?.email.orEmpty(),
        contactPhone = taxInfo?.phone.orEmpty(),
        taxOffice = "",
        status = taxInfo?.status.orEmpty(),
        createdAt = "",
        updatedAt = "",
        id = taxInfo?.id.orEmpty(),
        fullName = taxInfo?.fullName.orEmpty(),
        taxNumber = taxInfo?.taxCode.orEmpty(),
        identityNumber = "",
        birthDate = "",
        gender = 0,
        address = taxInfo?.address.orEmpty()
    )
}

/**
 * Maps GetBusinessTaxInfo GraphQL response to BusinessTaxInfoDomainEntity
 */
fun GetBusinessTaxInfoQuery.Data.toDomainEntity(): BusinessTaxInfoDomainEntity {
    val taxInfo = this.businessTaxInfo
    return BusinessTaxInfoDomainEntity(
        registeredAddress = "",
        contactEmail = taxInfo?.email.orEmpty(),
        contactPhone = taxInfo?.phone.orEmpty(),
        taxOffice = "",
        status = taxInfo?.status.orEmpty(),
        createdAt = "",
        updatedAt = "",
        id = taxInfo?.id.orEmpty(),
        businessName = taxInfo?.companyName.orEmpty(),
        taxNumber = taxInfo?.taxCode.orEmpty(),
        businessType = "",
        legalRepresentative = "",
        establishmentDate = ""
    )
}

// ====================================================================================
// CONTACT MANAGEMENT MAPPERS
// ====================================================================================

/**
 * Maps GetBlockedContacts GraphQL response to GetBlockedContactsDomainEntity
 */
fun GetBlockedContactsQuery.Data.toDomainEntity(): GetBlockedContactsDomainEntity {
    val response = this.blockedContacts
    return GetBlockedContactsDomainEntity(
        data = BlockedContactsDataDomainEntity(
            content = response?.data?.mapNotNull { it?.toBlockedContactDomainEntity() } ?: emptyList()
        ),
        code = 200, // GraphQL successful response
        message = "Success",
        success = true
    )
}

/**
 * Maps Contact GraphQL item to BlockedContactDomainEntity
 * Only maps fields that domain entity supports
 */
fun GetBlockedContactsQuery.Data1.toBlockedContactDomainEntity(): BlockedContactDomainEntity {
    return BlockedContactDomainEntity(
        id = this.id.orEmpty(),
        primaryPhone = this.primaryPhone.orEmpty(),
        fileAs = this.fileAs.orEmpty()
    )
}

/**
 * Maps GetFavoriteContacts GraphQL response to GetFavoriteContactsDomainEntity
 */
fun GetFavoriteContactsQuery.Data.toDomainEntity(): GetFavoriteContactsDomainEntity {
    val response = this.favoriteContacts
    return GetFavoriteContactsDomainEntity(
        data = DataDomainEntity(
            content = response?.data?.mapNotNull { it?.toContentDomainEntity() } ?: emptyList(),
            total = response?.total?.toLong() ?: 0L,
            page = response?.page?.toLong() ?: 0L,
            size = response?.limit?.toLong() ?: 0L,
            totalPages = response?.totalPages?.toLong() ?: 0L
        ),
        code = 200L, // GraphQL successful response
        message = "Success",
        success = true
    )
}

/**
 * Maps Contact GraphQL item to ContentDomainEntity (for GetFavoriteContacts)
 * Only maps fields that domain entity supports
 */
fun GetFavoriteContactsQuery.Data1.toContentDomainEntity(): ContentDomainEntity {
    // Combine name fields since domain entity uses single 'name' field
    val fullName = listOfNotNull(
        this.firstName?.takeIf { it.isNotEmpty() },
        this.middleName?.takeIf { it.isNotEmpty() },
        this.lastName?.takeIf { it.isNotEmpty() }
    ).joinToString(" ")

    return ContentDomainEntity(
        id = this.id.orEmpty(),
        name = fullName,
        givenName = "", // Not available in GraphQL
        phone = this.primaryPhone.orEmpty(),
        email = "", // Not available in basic GraphQL query
        address = "", // Not available in basic GraphQL query
        company = this.company.orEmpty(),
        birthday = this.birthday.orEmpty(),
        note = this.notes.orEmpty(),
        blocked = this.blocked ?: false,
        favorite = this.favorite ?: false
    )
}

// ====================================================================================
// CONTACT REQUEST MAPPERS
// ====================================================================================

/**
 * Maps GetContactRequests GraphQL response to GetContactRequestDomainEntity
 * GraphQL returns more fields than REST API, but we map only what domain entity supports
 */
fun GetContactRequestsQuery.Data.toDomainEntity(): GetContactRequestDomainEntity {
    val response = this.contactRequests
    return GetContactRequestDomainEntity(
        content = response?.data?.mapNotNull { it?.toContactRequestItemDomainEntity() } ?: emptyList(),
        page = response?.page?.toLong() ?: 0L,
        size = response?.limit?.toLong() ?: 0L,
        total = response?.total?.toLong() ?: 0L,
        totalPages = response?.totalPages?.toLong() ?: 0L
    )
}

/**
 * Maps ContactRequest GraphQL item to ContactRequestItemDomainEntity
 */
fun GetContactRequestsQuery.Data1.toContactRequestItemDomainEntity(): GetContactRequestDomainEntity.ContactRequestItemDomainEntity {
    return GetContactRequestDomainEntity.ContactRequestItemDomainEntity(
        id = this.id.orEmpty(),
        requesterName = this.requesterName.orEmpty(),
        requesterPhone = this.requesterPhone.orEmpty(),
        status = this.status.orEmpty(),
        requesterImg = "", // Not available in GraphQL
        updatedAt = this.updatedAt?.toString().orEmpty()
    )
}

/**
 * Maps GetContactRequestHistories GraphQL response to GetContactHistoryRequestDomainEntity
 */
fun GetContactRequestHistoriesQuery.Data.toDomainEntity(): GetContactHistoryRequestDomainEntity {
    val response = this.contactRequestHistories
    return GetContactHistoryRequestDomainEntity(
        content = response?.data?.mapNotNull { it?.toContactHistoryRequestItemDomainEntity() } ?: emptyList(),
        page = response?.page?.toLong() ?: 0L,
        size = response?.limit?.toLong() ?: 0L,
        total = response?.total?.toLong() ?: 0L,
        totalPages = response?.totalPages?.toLong() ?: 0L
    )
}

/**
 * Maps ContactRequestHistory GraphQL item to ContactHistoryRequestItemDomainEntity
 */
fun GetContactRequestHistoriesQuery.Data1.toContactHistoryRequestItemDomainEntity(): GetContactHistoryRequestDomainEntity.ContactHistoryRequestItemDomainEntity {
    return GetContactHistoryRequestDomainEntity.ContactHistoryRequestItemDomainEntity(
        id = this.id.orEmpty(),
        requesterId = this.requesterId.orEmpty(),
        requesterName = this.requesterName.orEmpty(),
        requesterPhone = this.requesterPhone.orEmpty(),
        requesterImg = "", // Not available in GraphQL
        targetId = this.targetId.orEmpty(),
        targetName = "", // Not available in GraphQL
        targetPhone = "", // Not available in GraphQL
        targetImg = "", // Not available in GraphQL
        updatedAt = this.updatedAt?.toString().orEmpty(),
        status = this.status.orEmpty(),
        direction = "" // Not available in GraphQL
    )
}

// ====================================================================================
// BLOCK BY COUNTRY MAPPERS
// ====================================================================================

/**
 * Maps GetBlockedCountries GraphQL response to GetBlockedCountriesDomainEntity
 * Adapts GraphQL pagination structure to match REST API wrapper format
 */
fun GetBlockedCountriesQuery.Data.toDomainEntity(): GetBlockedCountriesDomainEntity {
    val response = this.blockedCountries
    return GetBlockedCountriesDomainEntity(
        data = BlockedCountriesDataDomainEntity(
            content = response?.data?.mapNotNull { it?.toBlockedCountryItemDomainEntity() } ?: emptyList(),
            page = response?.page ?: 0,
            size = response?.limit ?: 0,
            total = response?.total ?: 0,
            totalPages = response?.totalPages ?: 0
        ),
        code = 200, // GraphQL successful response
        message = "Success",
        success = true
    )
}

/**
 * Maps BlockByCountry to BlockedCountryItemDomainEntity
 */
fun GetBlockedCountriesQuery.Data1.toBlockedCountryItemDomainEntity(): BlockedCountryItemDomainEntity {
    return BlockedCountryItemDomainEntity(
        id = this.id ?: "",
        countryCode = this.countryCode ?: "",
        phoneCode = "", // Not available in GraphQL
        countryName = "",
        createdAt = this.createdAt?.toString() ?: "",
        updatedAt = this.updatedAt?.toString() ?: ""
    )
}

/**
 * Maps CreateBlockByCountry mutation response to BlockedCountryItemDomainEntity
 * Returns the created item directly (not a wrapper response)
 */
fun CreateBlockByCountryMutation.Data.toDomainEntity(): BlockedCountryItemDomainEntity {
    val blockByCountry = this.createBlockByCountry
    return BlockedCountryItemDomainEntity(
        id = blockByCountry?.id ?: "",
        countryCode = blockByCountry?.countryCode ?: "",
        phoneCode = "", // Not available in GraphQL
        countryName = "",
        createdAt = blockByCountry?.createdAt?.toString() ?: "",
        updatedAt = blockByCountry?.updatedAt?.toString() ?: ""
    )
}

// ====================================================================================
// GIVEN NAME MAPPERS
// ====================================================================================

/**
 * Maps GetGivenName GraphQL response (String) to GetGivenNameDomainEntity
 */
fun String.toGetGivenNameDomainEntity(): GetGivenNameDomainEntity {
    return GetGivenNameDomainEntity(
        data = this,
        code = 200,
        message = "Success",
        success = true
    )
}

// ====================================================================================
// SPAM LIST MAPPERS
// ====================================================================================

/**
 * Maps GetSpamListHmac GraphQL response to SpamListDomainEntity
 * Note: GraphQL schema has userId, version, totalCount, and data fields
 * but doesn't include page, size, totalPages, timestamp, hasEncryptionKey, keyId
 */
fun GetSpamListHmacQuery.Data.toDomainEntity(): SpamListDomainEntity {
    val spamList = this.spamListHmac
    return SpamListDomainEntity(
        userId = spamList?.userId.orEmpty(),
        version = spamList?.version.orEmpty(),
        totalCount = spamList?.totalCount?.toLong() ?: 0L,
        data = spamList?.data?.mapNotNull { it?.toSpamItemDomainEntity() } ?: emptyList(),
        page = 0, // Not available in GraphQL
        size = 0, // Not available in GraphQL
        totalPages = 0, // Not available in GraphQL
        timestamp = "", // Not available in GraphQL
        hasEncryptionKey = true, // Assumed true since HMAC is present
        keyId = spamList?.data?.firstOrNull()?.keyId.orEmpty() // Use first item's keyId
    )
}

/**
 * Maps EncryptedDataDto to SpamItemDomainEntity
 * GraphQL field "data" maps to "encryptedData" in domain entity
 */
fun GetSpamListHmacQuery.Data1.toSpamItemDomainEntity(): SpamItemDomainEntity {
    return SpamItemDomainEntity(
        encryptedData = this.data.orEmpty()
    )
}

// ====================================================================================
// BLOCK BY SERIAL MAPPERS
// ====================================================================================

/**
 * Maps CreateBlockBySerial mutation response to BlockBySerialPhoneNumberDomainEntity
 * Returns the created item's ID as the data field
 */
fun CreateBlockBySerialMutation.Data.toDomainEntity(): BlockBySerialPhoneNumberDomainEntity {
    return BlockBySerialPhoneNumberDomainEntity(
        data = this.createBlockBySerial?.id.orEmpty()
    )
}

// ====================================================================================
// COUNTRY AND BANK MAPPERS
// ====================================================================================

/**
 * Maps GetCountries GraphQL response to GetCountryDomainEntity
 */
fun GetCountriesQuery.Data.toDomainEntity(): GetCountryDomainEntity {
    val countriesResponse = this.getCountries
    return GetCountryDomainEntity(
        data = GetCountryDomainData(
            content = countriesResponse?.data?.mapNotNull { it?.toCountryDomainEntity() }.orEmpty(),
            total = countriesResponse?.total ?: 0,
            page = countriesResponse?.page ?: 0,
            size = countriesResponse?.limit ?: 0,
            totalPages = countriesResponse?.totalPages ?: 0
        )
    )
}

/**
 * Maps GraphQL Country to CountryDomainEntity
 */
private fun GetCountriesQuery.Data1.toCountryDomainEntity(): CountryDomainEntity {
    return CountryDomainEntity(
        id = this.id.orEmpty(),
        name = this.name.orEmpty(),
        code = this.code.orEmpty(),
        phoneCode = this.phoneCode.orEmpty(),
        imageUrl = this.imageUrl.orEmpty(),
        status = this.status?.toString().orEmpty()
    )
}

/**
 * Maps GetBanks GraphQL response to GetListBankDomainEntity
 */
fun GetBanksQuery.Data.toDomainEntity(): GetListBankDomainEntity {
    val banksResponse = this.getBanks
    return GetListBankDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = BankListDataDomainEntity(
            content = banksResponse?.data?.mapNotNull { it?.toBankInfoDomainEntity() }.orEmpty()
        )
    )
}

/**
 * Maps GraphQL Bank to BankInfoDomainEntity
 */
private fun GetBanksQuery.Data1.toBankInfoDomainEntity(): BankInfoDomainEntity {
    return BankInfoDomainEntity(
        id = this.id.orEmpty(),
        name = this.name.orEmpty(),
        code = this.code.orEmpty(),
        swiftCode = this.swiftCode.orEmpty(),
        imageUrl = this.imageUrl.orEmpty(),
        status = this.status?.toString().orEmpty()
    )
}
