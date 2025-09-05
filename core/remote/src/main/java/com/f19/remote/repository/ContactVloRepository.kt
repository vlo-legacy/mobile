package com.f19.remote.repository

import com.f19.model.common.Resource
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
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetContactsStatusDomainEntity
import com.f19.model.response.GetContactsStatusResponse
import com.f19.model.response.GetFavoriteContactsDomainEntity
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.PhoneReportCountDomainEntity
import com.f19.model.response.PhoneReportCountResponse
import com.f19.model.response.PhoneReportMeDomainEntity
import com.f19.model.response.PhoneReportMeResponse
import com.f19.model.response.PhoneReportsDomainEntity
import com.f19.model.response.PhoneReportsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.model.response.RemoveFavoriteContactResponse
import com.f19.model.response.SetGivenNameResponse
import com.f19.model.response.SyncContactsResponse

interface ContactVloRepository {
    suspend fun getBlockedContacts(page: Int = 0, size: Int = 10,): Resource<GetBlockedContactsDomainEntity>

    suspend fun getFavoriteContacts(): Resource<GetFavoriteContactsDomainEntity>
    
    suspend fun createBlockedContact(request: CreateBlockContactRequest): Resource<CreateBlockedContactDomainEntity>
    
    suspend fun createFavoriteContact(request: CreateContactRequest): Resource<CreateFavoriteContactDomainEntity>
    
    suspend fun createMultipleFavoriteContacts(requests: List<CreateContactRequest>): Resource<Unit>
    suspend fun removeBlockedContact(phone: String): Resource<Unit>
    
    suspend fun removeFavoriteContact(phone: String): Resource<Unit>
    
    suspend fun createPhoneReport(phone: String, request: CreatePhoneReportRequest): Resource<Unit>

    suspend fun getPhoneReportCount(phone: String): Resource<PhoneReportCountDomainEntity>

    suspend fun getPhoneReports(phone: String, page: Int = 0, pageSize: Int = 10): Resource<PhoneReportsDomainEntity>

    suspend fun getMyPhoneReport(phone: String): Resource<PhoneReportMeDomainEntity>
    suspend fun setGivenName(request: SetGivenNameRequest): Resource<Unit>
    
    suspend fun createNotSpamFeedback(phone: String, request: CreateNotSpamFeedbackRequest): Resource<Unit>
    
    suspend fun getContactsStatus(): Resource<GetContactsStatusDomainEntity>
    
    suspend fun syncContacts(request: SyncContactsRequest): Resource<Unit>
} 