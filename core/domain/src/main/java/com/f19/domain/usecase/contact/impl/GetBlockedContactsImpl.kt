package com.f19.domain.usecase.contact.impl

import android.util.Log
import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.model.request.CreateBlockedContactRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.remote.repository.ContactVloRepository
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException
import javax.inject.Inject
import com.google.android.gms.common.api.Status

class GetBlockedContactsImpl @Inject constructor(
    private val repo: ContactVloRepository,
    private val contactVloBlockRepo: ContactVloBlockRepository
) : GetBlockedContactsUseCase {
    
    override suspend fun execute(
        page: Int,
        size: Int,
        sort: String
    ): Result<GetBlockedContactsResponse> {
        return try {
            val response = repo.getBlockedContacts(page, size, sort)
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }

    override suspend fun saveBlockedContacts(contacts: List<BlockedContact>) {
        try {
            contactVloBlockRepo.insertAllContacts(contacts)
            Log.d("GetBlockedContacts", "Saved ${contacts.size} blocked contacts")
        } catch (e: Exception) {
            Log.e("GetBlockedContacts", "Failed to save blocked contacts", e)
        }
    }

    override suspend fun getBlockedContacts(): Result<List<BlockedContact>> {
        return try {
            val list = contactVloBlockRepo.getBlockedContacts().firstOrNull() ?: emptyList()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createBlockedContact(request: CreateBlockedContactRequest): Result<CreateBlockedContactResponse> {
        return try {
            val response = repo.createBlockedContact(request)
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
    
    override suspend fun removeBlockedContact(phone: String): Result<RemoveBlockedContactResponse> {
        return try {
            val response = repo.removeBlockedContact(phone)
            if (response.success) {
                Result.success(response)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = errorBody?.let { ErrorUtils.parseErrorMessage(it) } ?: ErrorMessages.UNKNOWN_ERROR
            val status = Status(e.code(), errorMessage)
            Result.failure(ApiException(status))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: ErrorMessages.UNKNOWN_ERROR, e))
        }
    }
} 