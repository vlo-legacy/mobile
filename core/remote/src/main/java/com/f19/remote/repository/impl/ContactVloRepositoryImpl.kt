package com.f19.remote.repository.impl

import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.request.CreatePhoneReportRequest
import com.f19.model.request.SetGivenNameRequest
import com.f19.model.request.SyncContactsRequest
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.CreateFavoriteContactResponse
import com.f19.model.response.CreateMultipleFavoriteContactsResponse
import com.f19.model.response.CreateNotSpamFeedbackResponse
import com.f19.model.response.CreatePhoneReportResponse
import com.f19.model.response.GetContactsStatusResponse
import com.f19.network.api.ContactVloApi
import com.f19.remote.repository.ContactVloRepository
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.PhoneReportCountResponse
import com.f19.model.response.PhoneReportMeResponse
import com.f19.model.response.PhoneReportsResponse
import com.f19.model.response.SetGivenNameResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.model.response.RemoveFavoriteContactResponse
import com.f19.model.response.SyncContactsResponse
import javax.inject.Inject

class ContactVloRepositoryImpl @Inject constructor(
    private val contactVloApi: ContactVloApi
) : ContactVloRepository {
    
    override suspend fun getBlockedContacts( 
        page: Int,
        size: Int
    ): GetBlockedContactsResponse {
        return contactVloApi.getBlockedContacts(page, size)
    }

    override suspend fun getFavoriteContacts(): GetFavoriteContactsResponse =
        contactVloApi.getFavoriteContacts()
        
    override suspend fun createBlockedContact(request: CreateBlockContactRequest): CreateBlockedContactResponse =
        contactVloApi.createBlockedContact(request)
        
    override suspend fun createFavoriteContact(request: CreateContactRequest): CreateFavoriteContactResponse =
        contactVloApi.createFavoriteContact(request)
        
    override suspend fun createMultipleFavoriteContacts(requests: List<CreateContactRequest>): CreateMultipleFavoriteContactsResponse =
        contactVloApi.createMultipleFavoriteContacts(requests)
        
    override suspend fun removeBlockedContact(phone: String): RemoveBlockedContactResponse =
        contactVloApi.removeBlockedContact(phone)
        
    override suspend fun removeFavoriteContact(phone: String): RemoveFavoriteContactResponse =
        contactVloApi.removeFavoriteContact(phone)
        
    override suspend fun createPhoneReport(phone: String, request: CreatePhoneReportRequest): CreatePhoneReportResponse =
        contactVloApi.createPhoneReport(phone, request)

    override suspend fun getPhoneReportCount(phone: String): PhoneReportCountResponse =
        contactVloApi.getPhoneReportCount(phone)

    override suspend fun getPhoneReports(phone: String, page: Int, pageSize: Int): PhoneReportsResponse =
        contactVloApi.getPhoneReports(phone, page, pageSize)

    override suspend fun getMyPhoneReport(phone: String): PhoneReportMeResponse =
        contactVloApi.getMyPhoneReport(phone)

    override suspend fun setGivenName(request: SetGivenNameRequest): SetGivenNameResponse =
        contactVloApi.setGivenName(request)
        
    override suspend fun createNotSpamFeedback(phone: String, request: CreateNotSpamFeedbackRequest): CreateNotSpamFeedbackResponse =
        contactVloApi.createNotSpamFeedback(phone, request)
        
    override suspend fun getContactsStatus(): GetContactsStatusResponse =
        contactVloApi.getContactsStatus()
        
    override suspend fun syncContacts(request: SyncContactsRequest): SyncContactsResponse =
        contactVloApi.syncContacts(request)
} 