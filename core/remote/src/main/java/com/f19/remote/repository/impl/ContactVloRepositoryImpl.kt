package com.f19.remote.repository.impl

import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.request.CreatePhoneReportRequest
import com.f19.model.request.SetGivenNameRequest
import com.f19.model.request.SyncContactsRequest
import com.f19.model.response.CreateBlockedContactDomainEntity
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.CreateFavoriteContactDomainEntity
import com.f19.model.response.CreateFavoriteContactResponse
import com.f19.model.response.CreateMultipleFavoriteContactsResponse
import com.f19.model.response.CreateNotSpamFeedbackResponse
import com.f19.model.response.CreatePhoneReportResponse
import com.f19.model.response.GetBlockedContactsDomainEntity
import com.f19.model.response.GetContactsStatusResponse
import com.f19.network.api.ContactVloApi
import com.f19.remote.repository.ContactVloRepository
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetContactsStatusDomainEntity
import com.f19.model.response.GetFavoriteContactsDomainEntity
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.PhoneReportCountDomainEntity
import com.f19.model.response.PhoneReportCountResponse
import com.f19.model.response.PhoneReportMeDomainEntity
import com.f19.model.response.PhoneReportMeResponse
import com.f19.model.response.PhoneReportsDomainEntity
import com.f19.model.response.PhoneReportsResponse
import com.f19.model.response.SetGivenNameResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.model.response.RemoveFavoriteContactResponse
import com.f19.model.response.SyncContactsResponse
import com.f19.model.response.toDomainEntity
import javax.inject.Inject

class ContactVloRepositoryImpl @Inject constructor(
    private val contactVloApi: ContactVloApi
) : ContactVloRepository {
    
    override suspend fun getBlockedContacts( 
        page: Int,
        size: Int
    ): Resource<GetBlockedContactsDomainEntity> {
        return contactVloApi.getBlockedContacts(page, size).map { it.toDomainEntity() }
    }

    override suspend fun getFavoriteContacts(): Resource<GetFavoriteContactsDomainEntity> =
        contactVloApi.getFavoriteContacts().map { it.toDomainEntity() }
        
    override suspend fun createBlockedContact(request: CreateBlockContactRequest): Resource<CreateBlockedContactDomainEntity> =
        contactVloApi.createBlockedContact(request).map { it.toDomainEntity() }
        
    override suspend fun createFavoriteContact(request: CreateContactRequest): Resource<CreateFavoriteContactDomainEntity> =
        contactVloApi.createFavoriteContact(request).map {
            it.toDomainEntity()
        }
        
    override suspend fun createMultipleFavoriteContacts(requests: List<CreateContactRequest>): Resource<Unit> =
        contactVloApi.createMultipleFavoriteContacts(requests)
        
    override suspend fun removeBlockedContact(phone: String): Resource<Unit> =
        contactVloApi.removeBlockedContact(phone)
        
    override suspend fun removeFavoriteContact(phone: String): Resource<Unit> =
        contactVloApi.removeFavoriteContact(phone)
        
    override suspend fun createPhoneReport(phone: String, request: CreatePhoneReportRequest): Resource<Unit> =
        contactVloApi.createPhoneReport(phone, request)

    override suspend fun getPhoneReportCount(phone: String): Resource<PhoneReportCountDomainEntity> =
        contactVloApi.getPhoneReportCount(phone).map { it.toDomainEntity() }

    override suspend fun getPhoneReports(phone: String, page: Int, pageSize: Int): Resource<PhoneReportsDomainEntity> =
        contactVloApi.getPhoneReports(phone, page, pageSize).map { it.toDomainEntity() }

    override suspend fun getMyPhoneReport(phone: String): Resource<PhoneReportMeDomainEntity> =
        contactVloApi.getMyPhoneReport(phone).map { it.toDomainEntity() }

    override suspend fun setGivenName(request: SetGivenNameRequest): Resource<Unit> =
        contactVloApi.setGivenName(request)
        
    override suspend fun createNotSpamFeedback(phone: String, request: CreateNotSpamFeedbackRequest): Resource<Unit> =
        contactVloApi.createNotSpamFeedback(phone, request)
        
    override suspend fun getContactsStatus(): Resource<GetContactsStatusDomainEntity> =
        contactVloApi.getContactsStatus().map { it.toDomainEntity() }
        
    override suspend fun syncContacts(request: SyncContactsRequest): Resource<Unit> =
        contactVloApi.syncContacts(request)
} 