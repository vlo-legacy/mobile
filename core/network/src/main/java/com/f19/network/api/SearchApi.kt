package com.f19.network.api

import com.f19.model.common.Resource
import com.f19.model.request.CancelContactRequestRequest
import com.f19.model.request.CreateSearchHistoryRequest
import com.f19.model.request.SendContactRequestRequest
import com.f19.model.response.BusinessTaxDetailResponse
import com.f19.model.response.ContactRequestActionResponse
import com.f19.model.response.CreateSearchHistoryResponse
import com.f19.model.response.GetContactHistoryRequestResponse
import com.f19.model.response.GetContactRequestResponse
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.model.response.PersonalTaxDetailResponse
import com.f19.model.response.SearchAllResponse
import com.f19.model.response.SearchBankAccountResponse
import com.f19.model.response.SearchBusinessTaxResponse
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineResponse
import com.f19.model.response.SearchPersonalTaxResponse
import com.f19.model.response.SearchPhoneNumberResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

interface SearchApi {
    @GET("/v1/search/all")
    suspend fun searchAll(
        @Query("keySearch") keySearch: String,
        @Query("pageSize") pageSize: Int,
    ): Resource<SearchAllResponse>

    @GET("v1/search/phone-numbers")
    suspend fun searchPhoneNumbers(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchPhoneNumberResponse>

    @GET("v1/search/bank-accounts")
    suspend fun searchBankAccounts(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchBankAccountResponse>

    @GET("v1/search-histories/mine")
    suspend fun getSearchHistories(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchHistoryResponse>

    @GET("v1/search-histories/mine")
    suspend fun getProfileSearchHistories(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchHistoryResponse>

    @GET("v1/search-histories/mine")
    suspend fun getBankAccountSearchHistories(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchHistoryResponse>

    @GET("v1/search-histories/mine")
    suspend fun getPersonalTaxSearchHistories(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchHistoryResponse>

    @GET("v1/search-histories/mine")
    suspend fun getBusinessTaxSearchHistories(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchHistoryResponse>

    @GET("v1/search-histories/mine")
    suspend fun getHotlineSearchHistories(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchHistoryResponse>

    @GET("v1/tax/search/personal")
    suspend fun searchPersonalTax(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchPersonalTaxResponse>

    @GET("v1/tax/search/business")
    suspend fun searchBusinessTax(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchBusinessTaxResponse>

    @GET("v1/tax/search/personal/{id}")
    suspend fun getPersonalTaxById(
        @Path("id") id: String,
    ): PersonalTaxDetailResponse

    @GET("v1/tax/search/business/{id}")
    suspend fun getBusinessTaxById(
        @Path("id") id: String,
    ): BusinessTaxDetailResponse

    @GET("v1/search/hotlines")
    suspend fun searchHotlines(
        @QueryMap params: Map<String, String>,
    ): Resource<SearchHotlineResponse>

    @POST("v1/search-histories")
    suspend fun createSearchHistory(
        @Body request: CreateSearchHistoryRequest,
    ): CreateSearchHistoryResponse

    @GET("v1/contact-request")
    suspend fun getContactRequest(
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): GetContactRequestResponse

    @GET("v1/contact-request/histories")
    suspend fun getContactHistoryRequest(
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): GetContactHistoryRequestResponse

    @POST("v1/contact-request/send")
    suspend fun sendContactRequest(
        @Body request: SendContactRequestRequest,
    ): ContactRequestActionResponse

    @POST("v1/contact-request/cancel")
    suspend fun cancelContactRequest(
        @Body request: CancelContactRequestRequest,
    ): ContactRequestActionResponse

    @PATCH("v1/contact-request/{requestId}/reject")
    suspend fun rejectContactRequest(
        @Path("requestId") requestId: String,
    ): ContactRequestActionResponse

    @PATCH("v1/contact-request/{requestId}/accept")
    suspend fun acceptContactRequest(
        @Path("requestId") requestId: String,
    ): ContactRequestActionResponse

    @GET("v1/profiles/basic-infos")
    suspend fun getProfilesBasicInfo(
        @Query("phones") phones: List<String>,
    ): GetProfilesBasicInfoResponse

    @DELETE("v1/search-histories/mine")
    suspend fun deleteAllSearchHistories()
}