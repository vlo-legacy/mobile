package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.SetGivenNameRequest
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.GetBlockedContactsDomainEntity
import com.f19.model.response.GetBlockedCountriesDomainEntity
import com.f19.model.response.GetContactHistoryRequestDomainEntity
import com.f19.model.response.GetContactRequestDomainEntity
import com.f19.model.response.GetFavoriteContactsDomainEntity
import com.f19.model.response.GetGivenNameDomainEntity
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SpamListDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.info.toDomainEntity
import com.f19.network.graphql.mappers.info.toGetGivenNameDomainEntity
import com.f19.network.info.graphql.AcceptContactRequestMutation
import com.f19.network.info.graphql.AddToFavoritesMutation
import com.f19.network.info.graphql.BlockContactMutation
import com.f19.network.info.graphql.CancelContactRequestMutation
import com.f19.network.info.graphql.CreateBlockByCountryMutation
import com.f19.network.info.graphql.DeleteBlockByCountryMutation
import com.f19.network.info.graphql.GetBlockedContactsQuery
import com.f19.network.info.graphql.GetBlockedCountriesQuery
import com.f19.network.info.graphql.GetBusinessTaxInfoQuery
import com.f19.network.info.graphql.GetContactRequestHistoriesQuery
import com.f19.network.info.graphql.GetContactRequestsQuery
import com.f19.network.info.graphql.GetFavoriteContactsQuery
import com.f19.network.info.graphql.GetGivenNameQuery
import com.f19.network.info.graphql.GetPersonalTaxInfoQuery
import com.f19.network.info.graphql.GetSpamListHmacQuery
import com.f19.network.info.graphql.RejectContactRequestMutation
import com.f19.network.info.graphql.RemoveFromFavoritesMutation
import com.f19.network.info.graphql.SendContactRequestMutation
import com.f19.network.info.graphql.SetGivenNameMutation
import com.f19.network.info.graphql.UnblockContactMutation
import com.f19.network.info.graphql.type.BlockByCountryInput
import com.f19.network.info.graphql.type.CancelContactRequestInput
import com.f19.network.info.graphql.type.SendContactRequestInput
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

    suspend fun blockContact(id: String): Resource<Unit> {
        return apolloClient
            .mutation(BlockContactMutation(id))
            .executeAsResource()
            .map { }
    }

    suspend fun unblockContact(id: String): Resource<Unit> {
        return apolloClient
            .mutation(UnblockContactMutation(id))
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

    suspend fun addToFavorites(id: String): Resource<Unit> {
        return apolloClient
            .mutation(
                AddToFavoritesMutation(
                    id = id,
                    rating = Optional.absent()
                )
            )
            .executeAsResource()
            .map { }
    }

    suspend fun removeFromFavorites(id: String): Resource<Unit> {
        return apolloClient
            .mutation(RemoveFromFavoritesMutation(id))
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

    // TODO: requesterPhone and requesterName should come from user session/profile
    // For now using empty strings - backend may fill from auth token
    suspend fun sendContactRequest(targetId: String, requesterPhone: String = "", requesterName: String = ""): Resource<Unit> {
        val input = SendContactRequestInput(
            targetId = targetId,
            requesterPhone = requesterPhone,
            requesterName = requesterName
        )
        return apolloClient
            .mutation(SendContactRequestMutation(input))
            .executeAsResource()
            .map { }
    }

    suspend fun acceptContactRequest(requestId: String): Resource<Unit> {
        return apolloClient
            .mutation(AcceptContactRequestMutation(requestId))
            .executeAsResource()
            .map { }
    }

    suspend fun rejectContactRequest(requestId: String): Resource<Unit> {
        return apolloClient
            .mutation(RejectContactRequestMutation(requestId))
            .executeAsResource()
            .map { }
    }

    // Note: Repository uses 'targetId' parameter name, but GraphQL uses 'requestId'
    // They refer to the same thing - the ID of the contact request to cancel
    suspend fun cancelContactRequest(targetId: String): Resource<Unit> {
        val input = CancelContactRequestInput(requestId = targetId)
        return apolloClient
            .mutation(CancelContactRequestMutation(input))
            .executeAsResource()
            .map { }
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
            countryName = countryName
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

    // SPAM LIST
    suspend fun getSpamListHmac(): Resource<SpamListDomainEntity> {
        return apolloClient
            .query(GetSpamListHmacQuery())
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}
