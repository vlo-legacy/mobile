package com.f19.network.api

import com.f19.model.common.Resource
import com.f19.model.request.ReportBankAccountRequestDTO
import com.f19.model.response.GetBankAccountReportCountResponseDTO
import com.f19.model.response.GetBlacklistBankAccountDetailResponseDTO
import com.f19.model.response.ListReportOfBankAccountResponseDTO
import com.f19.model.response.ListReportedBankAccountResponseDTO
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BankReportApi {
    @GET("v1/bank-account")
    suspend fun listReportedBankAccountPaginated(
        @Query("account_number") accountNumber: String?,
        @Query("page") page: Int?,
        @Query("pageSize") size: Int?,
    ): Resource<ListReportedBankAccountResponseDTO>

    @POST("v1/bank-account/simple")
    suspend fun reportBankAccount(@Body requestDTO: ReportBankAccountRequestDTO): Resource<Unit>

    @GET("v1/bank-account/count")
    suspend fun getTotalReportedBankAccountCount(
        @Query("accountNumber") accountNumber: String,
        @Query("bankId") bankId: String?,
        @Query("bankCode") bankCode: String?,
    ): Resource<GetBankAccountReportCountResponseDTO>

    @GET("v1/bank-account/reports")
    suspend fun listReportByBankIdPaginated(
        @Query("accountNumber") accountNumber: String,
        @Query("bankId") bankId: String,
        @Query("page") page: Int?,
        @Query("pageSize") size: Int?,
    ): Resource<ListReportOfBankAccountResponseDTO>

    @GET("v1/bank-account/{accountNumber}")
    suspend fun getReportedBankAccountDetail(
        @Path("accountNumber") accountNumber: String,
        @Query("bankId") bankId: String?,
        @Query("bankCode") bankCode: String?,
    ): Resource<GetBlacklistBankAccountDetailResponseDTO>
}