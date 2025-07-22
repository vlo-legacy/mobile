package com.f19.network.api

import com.f19.model.request.CreateBlockedContactRequest
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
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
        @Query("sort") sort: String = "phone"
    ): GetBlockedContactsResponse

    @GET("v1/contacts/favorite?page=0&size=1000")
    suspend fun getFavoriteContacts(
    ): GetFavoriteContactsResponse
    
    @POST("v1/contacts/blocked")
    suspend fun createBlockedContact(
        @Body request: CreateBlockedContactRequest
    ): CreateBlockedContactResponse
    
    @PATCH("v1/contacts/remove-blocked/{phone}")
    suspend fun removeBlockedContact(
        @Path("phone") phone: String
    ): RemoveBlockedContactResponse
} 