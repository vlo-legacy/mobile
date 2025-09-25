package com.f19.network.api

import com.f19.model.common.Resource
import com.f19.model.request.BlockBySerialPhoneNumberRequest
import com.f19.model.request.BlockCountriesRequest
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.BlockBySerialPhoneNumberResponse
import com.f19.model.response.GetBlockedCountriesResponse
import com.f19.model.response.GetBlockedSerialPhoneNumbersResponse
import com.f19.model.response.GetGivenNameResponse
import com.f19.model.response.GetProfileByUserIdResponse
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.model.response.GetSpamListResponse
import com.f19.model.response.NotSpamFeedbackResponse
import com.f19.model.response.ViewProfileResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CallApi {

    @POST("v1/key-exchange/server-public-key")
    suspend fun getServerPublicKey(
        @Body body: GetServerPublicKeyRequest,
    ): Resource<GetServerPublicKeyResponse>

    @GET("v1/spam-list/hmac")
    suspend fun getSpamList(
        @Query("version") version: String?,
        @Query("appVersion") appVersion: String,
        @Query("protectionLevel") protectionLevel: String,
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): Resource<GetSpamListResponse>

    @GET("/v1/profiles/{phoneNumber}")
    suspend fun viewProfile(
        @Path("phoneNumber") phoneNumber: String,
        @Query("view") size: Boolean,
    ): Resource<ViewProfileResponse>

    @POST("v1/block-by-serial-phone-number")
    suspend fun blockBySerialPhoneNumber(
        @Body request: BlockBySerialPhoneNumberRequest,
    ): Resource<BlockBySerialPhoneNumberResponse>

    @POST("v1/block-countries")
    suspend fun blockCountries(
        @Body request: BlockCountriesRequest,
    ): Resource<Unit>

    @GET("v1/profiles/by-user-id")
    suspend fun getProfileByUserId(
        @Query("userId") userId: String,
    ): Resource<GetProfileByUserIdResponse>

    @DELETE("v1/block-countries/{countryCode}")
    suspend fun deleteBlockCountries(
        @Path("countryCode") countryCode: String,
    ): Resource<Unit>

    @DELETE("v1/block-by-serial-phone-number/{serialId}")
    suspend fun deleteBlockBySerialPhoneNumber(
        @Path("serialId") serialId: String,
    ): Resource<Unit>

    @GET("v1/contacts/get-given-name/{phoneNumber}")
    suspend fun getGivenName(
        @Path("phoneNumber") phoneNumber: String,
    ): Resource<GetGivenNameResponse>

    @GET("v1/block-countries")
    suspend fun getBlockedCountries(
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): Resource<GetBlockedCountriesResponse>

    @GET("v1/block-by-serial-phone-number")
    suspend fun getBlockedSerialPhoneNumbers(
        @Query("page") page: Int,
        @Query("size") size: Int,
    ): Resource<GetBlockedSerialPhoneNumbersResponse>

    @GET("v1/phone-numbers/{phoneNumber}/not-spam-feedback/me")
    suspend fun getNotSpamFeedback(
        @Path("phoneNumber") phoneNumber: String,
    ): Resource<NotSpamFeedbackResponse>
}