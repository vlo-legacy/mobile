package com.f19.domain.usecase.contact.impl

import android.content.Context
import android.util.Log
import com.f19.common.utils.HashUtils
import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.common.Resource
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.response.BlockedContactToDB
import com.f19.model.response.CreateBlockedContactDomainEntity
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.GetBlockedContactsDomainEntity
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.remote.repository.ContactVloRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException
import javax.inject.Inject

class GetBlockedContactsUseCase @Inject constructor(
    private val repo: ContactVloRepository,
    private val contactVloBlockRepo: ContactVloBlockRepository
)  {
    suspend fun execute(page: Int = 0, size: Int = 10): Resource<GetBlockedContactsDomainEntity> {
        return repo.getBlockedContacts(page, size)
            .onSuccess { it ->
                if (it.data.content.isNotEmpty()) {
                    val contacts = it.data.content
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
                }
            }
    }

    suspend fun getBlockedContacts(): Result<List<BlockedContactToDB>> {
        return try {
            val list = contactVloBlockRepo.getBlockedContacts().firstOrNull() ?: emptyList()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBlockedContactsFlow(): Flow<List<BlockedContactToDB>?> {
        return contactVloBlockRepo.getBlockedContacts()
    }

    suspend fun createBlockedContact(request: CreateBlockContactRequest): Resource<CreateBlockedContactDomainEntity> {
        return repo.createBlockedContact(request)
            .onSuccess {
                val currentTime = System.currentTimeMillis()
                val newContact = BlockedContactToDB(
                    id = it.data.id ,
                    fileAs = request.fileAs,
                    primaryPhone = request.primaryPhone.toString(),
                    createdAt = currentTime,
                    updatedAt = currentTime,
                    blockCount = 0
                )
//                val existingContact = contactVloBlockRepo.getContactByPhone(request.primaryPhone.toString())
                contactVloBlockRepo.insertContact(newContact)
//                if (existingContact != null) {
//                    contactVloBlockRepo.updateTimestamp(existingContact.id)
//                    Log.d("GetBlockedContacts", "Incremented block count for existing contact: ${existingContact.fileAs}")
//                } else {
//                    contactVloBlockRepo.insertContact(newContact)
//                    Log.d("GetBlockedContacts", "Added new blocked contact to local DB: ${newContact.fileAs} - ${newContact.primaryPhone}")
//                }
            }
    }

    suspend fun removeBlockedContact(phone: String) =
        repo.removeBlockedContact(phone)
            .onSuccess {
                contactVloBlockRepo.deleteContactByPhone(phone)
            }

    /**
     * Kiểm tra xem số điện thoại có bị block hay không
     * @param phone Số điện thoại đã được chuẩn hóa
     * @return true nếu số điện thoại bị block, false nếu không
     */
    suspend fun isPhoneBlocked(phone: String): Boolean {
        return try {
            contactVloBlockRepo.isPhoneBlocked(phone)
        } catch (e: Exception) {
            Log.e("GetBlockedContactsUseCase", "Error checking if phone is blocked: $phone", e)
            false
        }
    }

} 