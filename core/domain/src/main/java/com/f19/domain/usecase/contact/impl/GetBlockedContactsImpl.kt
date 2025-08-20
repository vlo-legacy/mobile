package com.f19.domain.usecase.contact.impl

import android.content.Context
import android.util.Log
import com.f19.common.utils.HashUtils
import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.BlockedContactToDB
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.remote.repository.ContactVloRepository
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException
import javax.inject.Inject
import com.google.android.gms.common.api.Status
import kotlinx.coroutines.flow.Flow

class GetBlockedContactsImpl @Inject constructor(
    private val context: Context,
    private val repo: ContactVloRepository,
    private val contactVloBlockRepo: ContactVloBlockRepository
) : GetBlockedContactsUseCase {
    
    private fun hashPhoneNumber(phoneNumber: String): String {
        return try {
            // Bỏ dấu + ở đầu nếu có
            val cleanPhone = if (phoneNumber.startsWith("+")) {
                phoneNumber.substring(1)
            } else {
                phoneNumber
            }

            // Hash với key từ keystore
            val hashKey = KeyStoreCrypto.unwrapHashKey(context)
            HashUtils.generateXXHash64(cleanPhone, hashKey) ?: cleanPhone
        } catch (e: Exception) {
            Log.e("GetBlockedContactsImpl", "Failed to hash phone number: $phoneNumber", e)
            // Fallback về phone gốc nếu hash thất bại
            phoneNumber
        }
    }
    
    override suspend fun execute(
        page: Int,
        size: Int,
    ): Result<GetBlockedContactsResponse> {
        return try {
            val response = repo.getBlockedContacts(page, size)
            if (response.success) {
                // Đồng bộ database local với dữ liệu từ server
                try {
                    if (response.data?.content?.isNotEmpty() == true) {
                        // Lưu phone gốc vào database
                        val contacts = response.data.content
                        val now = System.currentTimeMillis()
                        val blockedContactsToDB: List<BlockedContactToDB> = contacts.map { contact ->
                            BlockedContactToDB(
                                id = contact.id,
                                primaryPhone = contact.primaryPhone,
                                fileAs = contact.fileAs,
                                createdAt = now,
                                updatedAt = now,
                                blockCount = 0
                            )
                        }
                        contactVloBlockRepo.insertAllContacts(blockedContactsToDB)
                        Log.d("GetBlockedContacts", "Synced ${contacts.size} blocked contacts with original phones to local DB")
                    }
                } catch (e: Exception) {
                    Log.e("GetBlockedContacts", "Failed to sync blocked contacts to local DB", e)
                }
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

    override suspend fun saveBlockedContacts(contacts: List<BlockedContactToDB>) {
        try {
            contactVloBlockRepo.insertAllContacts(contacts)
            Log.d("GetBlockedContacts", "Saved ${contacts.size} blocked contacts")
        } catch (e: Exception) {
            Log.e("GetBlockedContacts", "Failed to save blocked contacts", e)
        }
    }

    override suspend fun getBlockedContacts(): Result<List<BlockedContactToDB>> {
        return try {
            val list = contactVloBlockRepo.getBlockedContacts().firstOrNull() ?: emptyList()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getBlockedContactsFlow(): Flow<List<BlockedContactToDB>?> {
        return contactVloBlockRepo.getBlockedContacts()
    }
    
    override suspend fun createBlockedContact(request: CreateBlockContactRequest): Result<CreateBlockedContactResponse> {
        return try {
            val response = repo.createBlockedContact(request)
            if (response.success) {
                // Đồng bộ database local sau khi tạo thành công
                try {
                    val currentTime = System.currentTimeMillis()
                    val newContact = BlockedContactToDB(
                        id = response.data?.id ?: "",
                        fileAs = request.fileAs,
                        primaryPhone = request.primaryPhone.toString(),
                        createdAt = currentTime,
                        updatedAt = currentTime,
                        blockCount = 0
                    )
                    // Kiểm tra xem contact đã tồn tại chưa
                    val existingContact = contactVloBlockRepo.getContactByPhone(request.primaryPhone.toString())
                    if (existingContact != null) {
                        contactVloBlockRepo.updateTimestamp(existingContact.id)
                        Log.d("GetBlockedContacts", "Incremented block count for existing contact: ${existingContact.fileAs}")
                    } else {
                        // Nếu chưa tồn tại, thêm mới
                        contactVloBlockRepo.insertContact(newContact)
                        Log.d("GetBlockedContacts", "Added new blocked contact to local DB: ${newContact.fileAs} - ${newContact.primaryPhone}")
                    }
                } catch (e: Exception) {
                    Log.e("GetBlockedContacts", "Failed to sync new contact to local DB", e)
                }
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
                // Đồng bộ database local sau khi xóa thành công
                try {
                    contactVloBlockRepo.deleteContactByPhone(phone)  // Xóa bằng phone gốc
                    Log.d("GetBlockedContacts", "Removed blocked contact from local DB with original phone: $phone")
                } catch (e: Exception) {
                    Log.e("GetBlockedContacts", "Failed to sync remove contact from local DB", e)
                }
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