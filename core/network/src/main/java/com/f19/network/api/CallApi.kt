package com.f19.network.api

import com.f19.model.request.BlockBySerialPhoneNumberRequest
import com.f19.model.request.BlockCountriesRequest
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.BlockBySerialPhoneNumberResponse
import com.f19.model.response.BlockCountriesResponse
import com.f19.model.response.DeleteBlockBySerialPhoneNumberResponse
import com.f19.model.response.DeleteBlockCountriesResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.GetProfileByUserIdResponse
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.model.response.GetSpamListResponse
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
        @Body body: GetServerPublicKeyRequest
    ): GetServerPublicKeyResponse

    @GET("v1/spam-list/hmac")
    suspend fun getSpamList(
        @Query("version") version: String?,
        @Query("appVersion") appVersion: String,
        @Query("protectionLevel") protectionLevel: String,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): GetSpamListResponse

    @GET("/v1/profiles/{phoneNumber}")
    suspend fun viewProfile(
        @Path("phoneNumber") phoneNumber: String,
        @Query("view") size: Boolean
    ): ViewProfileResponse

    @POST("v1/block-by-serial-phone-number")
    suspend fun blockBySerialPhoneNumber(
        @Body request: BlockBySerialPhoneNumberRequest
    ): BlockBySerialPhoneNumberResponse

    @POST("v1/block-countries")
    suspend fun blockCountries(
        @Body request: BlockCountriesRequest
    ): BlockCountriesResponse

    @GET("v1/profiles/by-user-id")
    suspend fun getProfileByUserId(
        @Query("userId") userId: String
    ): GetProfileByUserIdResponse

    @DELETE("v1/block-countries/{countryCode}")
    suspend fun deleteBlockCountries(
        @Path("countryCode") countryCode: String
    ): DeleteBlockCountriesResponse

    @DELETE("v1/block-by-serial-phone-number/{serialId}")
    suspend fun deleteBlockBySerialPhoneNumber(
        @Path("serialId") serialId: String
    ): DeleteBlockBySerialPhoneNumberResponse
}