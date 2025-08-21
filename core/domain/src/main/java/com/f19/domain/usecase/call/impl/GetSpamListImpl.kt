package com.f19.domain.usecase.call.impl

import android.util.Log
import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.call.GetServerPublicKeyUseCase
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.local.repository.BlockContactRepository
import com.f19.model.BlockContact
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.model.response.GetSpamListResponse
import com.f19.remote.call.CallRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException
import javax.inject.Inject

class GetSpamListImpl @Inject constructor(
    private val repo: CallRepository,
    private val blockRepo: BlockContactRepository
) : GetSpamListUseCase {
    override suspend fun execute(
        version: String?,
        appVersion: String,
        protectionLevel: String,
        page: Int,
        size: Int
    ): Result<GetSpamListResponse> {
        return try {
            val response = repo.getSpamList(version, appVersion,protectionLevel, page, size)
            if(response.success){
                Result.success(response)
            }else{
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?:ErrorMessages.UNKNOWN_ERROR, e))
        }
    }

    override suspend fun saveSpamList(blockContacts: List<BlockContact>) {
        try {
            blockRepo.saveAllBlockContact(blockContacts)
        }catch (e: Exception){
            Log.d("hahshsh",e.toString())
        }
    }

    override suspend fun getSpamList(): Result<List<BlockContact>> {
        return try {
            val list = blockRepo.getAllBlockContact().firstOrNull() ?: emptyList()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}