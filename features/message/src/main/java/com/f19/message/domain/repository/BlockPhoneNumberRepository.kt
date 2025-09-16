package com.f19.message.domain.repository

import com.f19.model.common.Resource

interface BlockPhoneNumberRepository {
    suspend fun getAllBlockedPhoneNumbers(): Set<String>
    suspend fun blockPhoneNumber(phoneNumber: String): Resource<Unit>
    suspend fun blockListPhoneNumber(phoneNumbers: Set<String>): Resource<Unit>
    suspend fun unblockPhoneNumber(phoneNumber: String): Resource<Unit>
    suspend fun unblockListPhoneNumber(phoneNumbers: Set<String>): Resource<Unit>
    suspend fun isPhoneNumberBlocked(phoneNumber: String): Resource<Boolean>
}