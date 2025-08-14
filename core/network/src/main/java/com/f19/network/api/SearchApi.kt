package com.f19.network.api

import com.f19.model.response.SearchBankAccountResponse
import com.f19.model.response.SearchBusinessTaxResponse
import com.f19.model.response.SearchHistoryResponse
import com.f19.model.response.SearchHotlineResponse
import com.f19.model.response.SearchPersonalTaxResponse
import com.f19.model.response.SearchPhoneNumberResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface SearchApi {
    @GET("v1/search/phone-numbers")
    suspend fun searchPhoneNumbers(
        @QueryMap params: Map<String, String>
    ): SearchPhoneNumberResponse

    @GET("v1/search/bank-accounts")
    suspend fun searchBankAccounts(
        @QueryMap params: Map<String, String>
    ): SearchBankAccountResponse

    @GET("v1/search-histories/mine")
    suspend fun getSearchHistories(
        @QueryMap params: Map<String, String>
    ): SearchHistoryResponse

    @GET("v1/tax/search/personal")
    suspend fun searchPersonalTax(
        @QueryMap params: Map<String, String>
    ): SearchPersonalTaxResponse

    @GET("v1/tax/search/business")
    suspend fun searchBusinessTax(
        @QueryMap params: Map<String, String>
    ): SearchBusinessTaxResponse

    @GET("v1/tax/search/personal/{id}")
    suspend fun getPersonalTaxById(
        @Path("id") id: String
    ): SearchPersonalTaxResponse

    @GET("v1/tax/search/business/{id}")
    suspend fun getBusinessTaxById(
        @Path("id") id: String
    ): SearchBusinessTaxResponse

    @GET("v1/search/hotlines")
    suspend fun searchHotlines(
        @QueryMap params: Map<String, String>
    ): SearchHotlineResponse
}