package com.f19.remote.repository.impl

import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.request.CreatePhoneReportRequest
import com.f19.model.request.SetGivenNameRequest
import com.f19.model.request.SyncContactsRequest
import com.f19.model.response.BlockedContactDomainEntity
import com.f19.model.response.CreateBlockedContactDomainEntity
import com.f19.model.response.CreateFavoriteContactDomainEntity
import com.f19.model.response.FavoriteContactDomainEntity
import com.f19.model.response.GetBlockedContactsDomainEntity
import com.f19.model.response.GetContactsStatusDomainEntity
import com.f19.model.response.GetFavoriteContactsDomainEntity
import com.f19.model.response.PhoneReportCountDomainEntity
import com.f19.model.response.PhoneReportMeDomainEntity
import com.f19.model.response.PhoneReportsDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.ContactVloApi
import com.f19.network.graphql.api.InfoGraphQLApi
import com.f19.network.graphql.api.ReportGraphQLApi
import com.f19.remote.repository.ContactVloRepository
import javax.inject.Inject

class ContactVloRepositoryImpl @Inject constructor(
    private val contactVloApi: ContactVloApi,
    private val reportGraphQLApi: ReportGraphQLApi,
    private val infoGraphQLApi: InfoGraphQLApi,
) : ContactVloRepository {

    override suspend fun getBlockedContacts(
        page: Int,
        size: Int,
    ): Resource<GetBlockedContactsDomainEntity> {
        return infoGraphQLApi.getBlockedContacts(page, size)
    }

    override suspend fun getFavoriteContacts(): Resource<GetFavoriteContactsDomainEntity> =
        infoGraphQLApi.getFavoriteContacts(page = 0, limit = 100)

    override suspend fun createBlockedContact(request: CreateBlockContactRequest): Resource<CreateBlockedContactDomainEntity> =
        infoGraphQLApi.blockContact(request.primaryPhone ?: "").map {
            CreateBlockedContactDomainEntity(
                data = BlockedContactDomainEntity(
                    id = "",
                    primaryPhone = request.primaryPhone ?: "",
                    fileAs = request.fileAs ?: ""
                ),
                code = 200,
                message = "Success",
                success = true
            )
        }

    override suspend fun createFavoriteContact(request: CreateContactRequest): Resource<CreateFavoriteContactDomainEntity> =
        infoGraphQLApi.addToFavorites(request.contactId ?: "").map {
            CreateFavoriteContactDomainEntity(
                data = FavoriteContactDomainEntity(
                    id = request.contactId ?: "",
                    name = listOfNotNull(
                        request.firstName,
                        request.middleName,
                        request.lastName
                    ).joinToString(" "),
                    givenName = "",
                    phone = request.primaryPhone ?: "",
                    email = "",
                    address = "",
                    company = request.company ?: "",
                    birthday = request.birthday ?: "",
                    note = request.notes ?: "",
                    blocked = request.blocked ?: false,
                    favorite = request.favorite ?: true
                ),
                code = 200,
                message = "Success",
                success = true
            )
        }

    override suspend fun createMultipleFavoriteContacts(requests: List<CreateContactRequest>): Resource<Unit> =
        contactVloApi.createMultipleFavoriteContacts(requests)

    override suspend fun removeBlockedContact(phone: String): Resource<Unit> =
        infoGraphQLApi.unblockContact(phone)

    override suspend fun removeFavoriteContact(phone: String): Resource<Unit> =
        infoGraphQLApi.removeFromFavorites(phone)

    override suspend fun createPhoneReport(phone: String, request: CreatePhoneReportRequest): Resource<Unit> =
        reportGraphQLApi.createPhoneReport(phone, request)

    override suspend fun getPhoneReportCount(phone: String): Resource<PhoneReportCountDomainEntity> =
        reportGraphQLApi.getPhoneReportsCount(phone)

    override suspend fun getPhoneReports(phone: String, page: Int, pageSize: Int): Resource<PhoneReportsDomainEntity> =
        reportGraphQLApi.getPhoneReports(phone, page, pageSize)

    override suspend fun getMyPhoneReport(phone: String): Resource<PhoneReportMeDomainEntity> =
        contactVloApi.getMyPhoneReport(phone).map { it.toDomainEntity() }

    override suspend fun setGivenName(request: SetGivenNameRequest): Resource<Unit> =
        infoGraphQLApi.setGivenName(request)

    override suspend fun createNotSpamFeedback(phone: String, request: CreateNotSpamFeedbackRequest): Resource<Unit> =
        reportGraphQLApi.createNotSpamFeedback(phone, request)

    override suspend fun getContactsStatus(): Resource<GetContactsStatusDomainEntity> =
        contactVloApi.getContactsStatus().map { it.toDomainEntity() }

    override suspend fun syncContacts(request: SyncContactsRequest): Resource<Unit> =
        contactVloApi.syncContacts(request)
} 