package com.f19.network.api

import com.f19.model.common.Resource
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
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ContactVloApi {
    @GET("v1/contacts/blocked")
    suspend fun getBlockedContacts(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10,
    ): Resource<GetBlockedContactsResponse>

    @GET("v1/contacts/favorite?page=0&size=1000")
    suspend fun getFavoriteContacts(
    ): Resource<GetFavoriteContactsResponse>
    
    @POST("v1/contacts/blocked")
    suspend fun createBlockedContact(
        @Body request: CreateBlockContactRequest
    ): Resource<CreateBlockedContactResponse>
    
    @PATCH("v1/contacts/remove-blocked/{phone}")
    suspend fun removeBlockedContact(
        @Path("phone") phone: String
    ): Resource<Unit>
    
    @POST("v1/contacts/favorite")
    suspend fun createFavoriteContact(
        @Body request: CreateContactRequest
    ): Resource<CreateFavoriteContactResponse>
    
    @POST("v1/contacts/favorite/multiple")
    suspend fun createMultipleFavoriteContacts(
        @Body requests: List<CreateContactRequest>
    ): Resource<Unit>
    
    @PATCH("v1/contacts/remove-favorite/{phone}")
    suspend fun removeFavoriteContact(
        @Path("phone") phone: String
    ): Resource<Unit>
    
    @POST("v1/phone-numbers/{phone}/phone-reports")
    suspend fun createPhoneReport(
        @Path("phone") phone: String,
        @Body request: CreatePhoneReportRequest
    ): Resource<Unit>

    // GET: /v1/phone-numbers/{phone}/phone-reports/count
    @GET("v1/phone-numbers/{phone}/phone-reports/count")
    suspend fun getPhoneReportCount(
        @Path("phone") phone: String
    ): Resource<PhoneReportCountResponse>

    // GET: /v1/phone-numbers/{phone}/phone-reports?page=&pageSize=
    @GET("v1/phone-numbers/{phone}/phone-reports")
    suspend fun getPhoneReports(
        @Path("phone") phone: String,
        @Query("page") page: Int = 0,
        @Query("pageSize") pageSize: Int = 10
    ): Resource<PhoneReportsResponse>

    // GET: /v1/phone-numbers/{phone}/phone-reports/me
    @GET("v1/phone-numbers/{phone}/phone-reports/me")
    suspend fun getMyPhoneReport(
        @Path("phone") phone: String
    ): Resource<PhoneReportMeResponse>

    @POST("v1/contacts/set-given-name")
    suspend fun setGivenName(
        @Body request: SetGivenNameRequest
    ): Resource<Unit>

    @POST("v1/phone-numbers/{phone}/not-spam-feedback")
    suspend fun createNotSpamFeedback(
        @Path("phone") phone: String,
        @Body request: CreateNotSpamFeedbackRequest
    ): Resource<Unit>

    @GET("v1/contacts/status")
    suspend fun getContactsStatus(): Resource<GetContactsStatusResponse>

    @POST("v1/contacts/sync")
    suspend fun syncContacts(
        @Body request: SyncContactsRequest
    ): Resource<Unit>
} 