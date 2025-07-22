package com.f19.call.helpers

import android.content.Context
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.local.security.KeyStoreCrypto
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.f19.common.utils.HashUtils
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking

class SpamHelper(val context: Context) {
    
    /**
     * Async check spam với callback (existing API)
     */
    fun checkSpam(
        spamPhone: String,
        callback: (Boolean) -> Unit
    ) {
        ensureBackgroundThread {
            val status = runBlocking {
                checkSpamPhoneSync(spamPhone)
            }
            Handler(Looper.getMainLooper()).post {
                callback(status)
            }
        }
    }
    
    /**
     * Sync check spam - nhanh hơn cho call screening 
     * Sử dụng runBlocking để đảm bảo database query chạy trên background thread
     */
    fun checkSpamSync(spamPhone: String): Boolean {
        return runBlocking {
            checkSpamPhoneSync(spamPhone)
        }
    }
    
    /**
     * Core logic: Hash số điện thoại và check trong DB
     * Chạy trên background thread để tránh main thread database access
     */
    private suspend fun checkSpamPhoneSync(spamPhone: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Hash số điện thoại với hash key từ server
                val hashedPhone = hashPhoneNumber(spamPhone)
                
                // Check trong contactVloBlockDB với số đã hash (primary check)
                val isBlockedInVlo = context.contactVloBlockDB.isPhoneBlocked(hashedPhone)
                
                if (isBlockedInVlo) {
                    Log.d("isBlockedInVlo",isBlockedInVlo.toString())
                    // Nếu tìm thấy trong contactVloBlockDB -> đây là blocked contact
                    true
                } else {
                    Log.d("isBlockedInVlo",isBlockedInVlo.toString())
                    // Nếu không tìm thấy trong contactVloBlockDB, check trong blockContactDB (legacy)
                    context.blockContactDB.isPhoneBlocked(hashedPhone)
                }
            } catch (e: Exception) {
                // Fallback: check với số gốc nếu hash thất bại
                try {
                    val isBlockedInVlo = context.contactVloBlockDB.isPhoneBlocked(spamPhone)
                    if (isBlockedInVlo) {
                        true
                    } else {
                        context.blockContactDB.isPhoneBlocked(spamPhone)
                    }
                } catch (e2: Exception) {
                    // Final fallback: chỉ check blockContactDB
                    context.blockContactDB.isPhoneBlocked(spamPhone)
                }
            }
        }
    }
    
    /**
     * Hash số điện thoại sử dụng hash key từ server
     */
    private fun hashPhoneNumber(phoneNumber: String): String {
        return try {
            val hashKey = KeyStoreCrypto.unwrapHashKey(context)
            HashUtils.generateXXHash64(phoneNumber, hashKey) ?: phoneNumber
        } catch (e: Exception) {
            phoneNumber
        }
    }
}