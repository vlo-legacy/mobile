package com.f19.network.api

import com.f19.model.response.GetFavoriteContactsResponse
import retrofit2.http.GET

interface CallApi {
    @GET("contacts/v1/contacts/favorite?page=0&size=1000")
    suspend fun getFavoriteContacts(
    ): GetFavoriteContactsResponse
}