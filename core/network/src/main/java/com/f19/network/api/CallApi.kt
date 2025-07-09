package com.f19.network.api

import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.model.response.GetSpamListResponse
import com.f19.model.response.ViewProfileResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CallApi {
    @GET("contacts/v1/contacts/favorite?page=0&size=1000")
    suspend fun getFavoriteContacts(
    ): GetFavoriteContactsResponse

    @POST("contacts/v1/key-exchange/server-public-key")
    suspend fun getServerPublicKey(
        @Body body: GetServerPublicKeyRequest
    ): GetServerPublicKeyResponse

    @GET("contacts/v1/spam-list?version=1&appVersion=123")
    suspend fun getSpamList(
    ): GetSpamListResponse

    @GET("/v1/profiles/{phoneNumber}")
    suspend fun viewProfile(
        @Path("phoneNumber") phoneNumber: String
    ): ViewProfileResponse
}