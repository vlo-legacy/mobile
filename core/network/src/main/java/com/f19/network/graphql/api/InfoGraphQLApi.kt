package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.SetGivenNameRequest
import com.f19.model.response.BlockBySerialPhoneNumberDomainEntity
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.GetBlockedContactsDomainEntity
import com.f19.model.response.GetBlockedCountriesDomainEntity
import com.f19.model.response.GetContactHistoryRequestDomainEntity
import com.f19.model.response.GetContactRequestDomainEntity
import com.f19.model.response.GetFavoriteContactsDomainEntity
import com.f19.model.response.GetGivenNameDomainEntity
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SpamListDomainEntity
import com.f19.model.response.GetCountryDomainEntity
import com.f19.model.response.GetListBankDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.info.toDomainEntity
import com.f19.network.graphql.mappers.info.toGetGivenNameDomainEntity
import com.f19.network.info.graphql.AddToFavoritesMutation
import com.f19.network.info.graphql.BlockContactMutation
import com.f19.network.info.graphql.CreateBlockByCountryMutation
import com.f19.network.info.graphql.CreateBlockBySerialMutation
import com.f19.network.info.graphql.DeleteBlockByCountryMutation
import com.f19.network.info.graphql.DeleteBlockBySerialMutation
import com.f19.network.info.graphql.GetBlockedContactsQuery
import com.f19.network.info.graphql.GetBlockedCountriesQuery
import com.f19.network.info.graphql.GetBusinessTaxInfoQuery
import com.f19.network.info.graphql.GetContactRequestHistoriesQuery
import com.f19.network.info.graphql.GetContactRequestsQuery
import com.f19.network.info.graphql.GetFavoriteContactsQuery
import com.f19.network.info.graphql.GetGivenNameQuery
import com.f19.network.info.graphql.GetPersonalTaxInfoQuery
import com.f19.network.info.graphql.GetSpamListHmacQuery
import com.f19.network.info.graphql.GetCountriesQuery
import com.f19.network.info.graphql.GetBanksQuery
import com.f19.network.info.graphql.RemoveFromFavoritesMutation
import com.f19.network.info.graphql.SetGivenNameMutation
import com.f19.network.info.graphql.UnblockContactMutation
import com.f19.network.info.graphql.type.BlockByCountryInput
import com.f19.network.info.graphql.type.BlockBySerialInput
import com.f19.network.info.graphql.type.SetGivenNameInput
import javax.inject.Inject
import javax.inject.Singleton
import com.f19.network.BuildConfig as NetworkBuildConfig

/**
 * GraphQL API for Info Service
 *
 * Backend has merged search service into info service.
 * This API serves all info-related operations including:
 * - Contact Management, Tax Information, Phone Numbers & Given Names
 * - Bank Account Operations, Spam Lists, Encryption Key Exchange
 * - Block by Country, Search Operations (merged from search service)
 *
 * Replaces REST API calls from: ContactVloApi, SearchApi (partial), CallApi (partial), BankReportApi
 */
@Singleton
class InfoGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}/info/graphql")
        .build()

    // TAX INFORMATION
    suspend fun getPersonalTaxInfo(taxCode: String): Resource<PersonalTaxInfoDomainEntity> {
        return apolloClient
            .query(GetPersonalTaxInfoQuery(taxCode))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    suspend fun getBusinessTaxInfo(taxCode: String): Resource<BusinessTaxInfoDomainEntity> {
        return apolloClient
            .query(GetBusinessTaxInfoQuery(taxCode))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    // CONTACT MANAGEMENT
    suspend fun getBlockedContacts(page: Int, limit: Int): Resource<GetBlockedContactsDomainEntity> {
        return apolloClient
            .query(
                GetBlockedContactsQuery(
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    suspend fun blockContact(primaryPhone: String, fileAs: String? = null): Resource<Unit> {
        return apolloClient
            .mutation(BlockContactMutation(primaryPhone, Optional.presentIfNotNull(fileAs)))
            .executeAsResource()
            .map { }
    }

    suspend fun unblockContact(primaryPhone: String): Resource<Unit> {
        return apolloClient
            .mutation(UnblockContactMutation(primaryPhone))
            .executeAsResource()
            .map { }
    }

    suspend fun getFavoriteContacts(page: Int, limit: Int): Resource<GetFavoriteContactsDomainEntity> {
        return apolloClient
            .query(
                GetFavoriteContactsQuery(
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    suspend fun addToFavorites(primaryPhone: String): Resource<Unit> {
        return apolloClient
            .mutation(AddToFavoritesMutation(primaryPhone))
            .executeAsResource()
            .map { }
    }

    suspend fun removeFromFavorites(primaryPhone: String): Resource<Unit> {
        return apolloClient
            .mutation(RemoveFromFavoritesMutation(primaryPhone))
            .executeAsResource()
            .map { }
    }

    // GIVEN NAME
    suspend fun getGivenName(phone: String): Resource<GetGivenNameDomainEntity> {
        return apolloClient
            .query(GetGivenNameQuery(phone))
            .executeAsResource()
            .map { (it.givenName ?: "").toGetGivenNameDomainEntity() }
    }

    suspend fun setGivenName(request: SetGivenNameRequest): Resource<Unit> {
        val input = SetGivenNameInput(
            phone = request.phoneNumber,
            givenName = request.givenName
        )
        return apolloClient
            .mutation(SetGivenNameMutation(input))
            .executeAsResource()
            .map { }
    }

    // CONTACT REQUESTS
    suspend fun getContactRequests(page: Int, limit: Int): Resource<GetContactRequestDomainEntity> {
        return apolloClient
            .query(
                GetContactRequestsQuery(
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    suspend fun getContactRequestHistories(page: Int, limit: Int): Resource<GetContactHistoryRequestDomainEntity> {
        return apolloClient
            .query(
                GetContactRequestHistoriesQuery(
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    // BLOCK BY COUNTRY
    suspend fun getBlockedCountries(page: Int, limit: Int): Resource<GetBlockedCountriesDomainEntity> {
        return apolloClient
            .query(
                GetBlockedCountriesQuery(
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    suspend fun createBlockByCountry(countryCode: String, countryName: String): Resource<Unit> {
        val input = BlockByCountryInput(
            countryCode = countryCode,
        )
        return apolloClient
            .mutation(CreateBlockByCountryMutation(input))
            .executeAsResource()
            .map { }
    }

    suspend fun deleteBlockByCountry(countryCode: String): Resource<Unit> {
        return apolloClient
            .mutation(DeleteBlockByCountryMutation(countryCode))
            .executeAsResource()
            .map { }
    }

    // BLOCK BY SERIAL
    suspend fun createBlockBySerial(serial: String, type: String?): Resource<BlockBySerialPhoneNumberDomainEntity> {
        val input = BlockBySerialInput(
            serial = serial,
            type = Optional.presentIfNotNull(type)
        )
        return apolloClient
            .mutation(CreateBlockBySerialMutation(input))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    suspend fun deleteBlockBySerial(serial: String): Resource<Unit> {
        return apolloClient
            .mutation(DeleteBlockBySerialMutation(serial))
            .executeAsResource()
            .map { }
    }

    // SPAM LIST
    suspend fun getSpamListHmac(): Resource<SpamListDomainEntity> {
        return apolloClient
            .query(GetSpamListHmacQuery())
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    // COUNTRIES
    suspend fun getCountries(
        page: Int? = null,
        limit: Int? = null,
        keyword: String? = null
    ): Resource<GetCountryDomainEntity> {
        return apolloClient
            .query(
                GetCountriesQuery(
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit),
                    keyword = Optional.presentIfNotNull(keyword)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    // BANKS
    suspend fun getBanks(
        keyword: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Resource<GetListBankDomainEntity> {
        return apolloClient
            .query(
                GetBanksQuery(
                    keyword = Optional.presentIfNotNull(keyword),
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}
