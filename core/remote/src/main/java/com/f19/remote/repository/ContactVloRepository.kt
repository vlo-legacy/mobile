package com.f19.remote.repository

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
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetContactsStatusResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.PhoneReportCountResponse
import com.f19.model.response.PhoneReportMeResponse
import com.f19.model.response.PhoneReportsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.model.response.RemoveFavoriteContactResponse
import com.f19.model.response.SetGivenNameResponse
import com.f19.model.response.SyncContactsResponse

interface ContactVloRepository {
    suspend fun getBlockedContacts(page: Int = 0, size: Int = 10,): GetBlockedContactsResponse

    suspend fun getFavoriteContacts(): GetFavoriteContactsResponse
    
    suspend fun createBlockedContact(request: CreateBlockContactRequest): CreateBlockedContactResponse
    
    suspend fun createFavoriteContact(request: CreateContactRequest): CreateFavoriteContactResponse
    
    suspend fun createMultipleFavoriteContacts(requests: List<CreateContactRequest>): CreateMultipleFavoriteContactsResponse
    
    suspend fun removeBlockedContact(phone: String): RemoveBlockedContactResponse
    
    suspend fun removeFavoriteContact(phone: String): RemoveFavoriteContactResponse
    
    suspend fun createPhoneReport(phone: String, request: CreatePhoneReportRequest): CreatePhoneReportResponse

    suspend fun getPhoneReportCount(phone: String): PhoneReportCountResponse

    suspend fun getPhoneReports(phone: String, page: Int = 0, pageSize: Int = 10): PhoneReportsResponse

    suspend fun getMyPhoneReport(phone: String): PhoneReportMeResponse
    suspend fun setGivenName(request: SetGivenNameRequest): SetGivenNameResponse
    
    suspend fun createNotSpamFeedback(phone: String, request: CreateNotSpamFeedbackRequest): CreateNotSpamFeedbackResponse
    
    suspend fun getContactsStatus(): GetContactsStatusResponse
    
    suspend fun syncContacts(request: SyncContactsRequest): SyncContactsResponse
} 