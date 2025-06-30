package com.f19.network.api

import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.GetServerPublicKeyResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface CallApi {
    @GET("contacts/v1/contacts/favorite?page=0&size=1000")
    suspend fun getFavoriteContacts(
    ): GetFavoriteContactsResponse

    @POST("contacts/v1/key-exchange/server-public-key")
    suspend fun getServerPublicKey(
        @Body body: GetServerPublicKeyRequest
    ): GetServerPublicKeyResponse
}