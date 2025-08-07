package com.f19.network.api

import com.f19.model.request.CreateContactRequest
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.CreateFavoriteContactResponse
import com.f19.model.response.CreateMultipleFavoriteContactsResponse
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.model.response.RemoveFavoriteContactResponse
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
        @Body request: CreateContactRequest
    ): CreateBlockedContactResponse
    
    @PATCH("v1/contacts/remove-blocked/{phone}")
    suspend fun removeBlockedContact(
        @Path("phone") phone: String
    ): RemoveBlockedContactResponse
    
    @POST("v1/contacts/favorite")
    suspend fun createFavoriteContact(
        @Body request: CreateContactRequest
    ): CreateFavoriteContactResponse
    
    @POST("v1/contacts/favorite/multiple")
    suspend fun createMultipleFavoriteContacts(
        @Body requests: List<CreateContactRequest>
    ): CreateMultipleFavoriteContactsResponse
    
    @PATCH("v1/contacts/remove-favorite/{phone}")
    suspend fun removeFavoriteContact(
        @Path("phone") phone: String
    ): RemoveFavoriteContactResponse
} 