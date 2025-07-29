package com.f19.call.helpers

import android.content.Context
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.extensions.getRegionAuto
import com.f19.local.security.KeyStoreCrypto
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.f19.call.extensions.baseConfig
import com.f19.common.utils.HashUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import com.f19.model.BlockContact
import com.f19.call.helpers.ensureBackgroundThread

class SpamHelper(val context: Context) {
    
    /**
     * Async check spam với callback (existing API)
     */
    fun checkSpam(
        spamPhone: String,
        callback: (SpamResult) -> Unit
    ) {
        ensureBackgroundThread {
            val result = runBlocking {
                checkSpamPhoneSync(spamPhone)
            }
            Handler(Looper.getMainLooper()).post {
                callback(result)
            }
        }
    }
    
    /**
     * Sync check spam - nhanh hơn cho call screening 
     * Sử dụng runBlocking để đảm bảo database query chạy trên background thread
     */
    fun checkSpamSync(spamPhone: String): SpamResult {
        return runBlocking {
            checkSpamPhoneSync(spamPhone)
        }
    }
    
    /**
     * Core logic: Kiểm tra spam theo 4 tầng
     * Chạy trên background thread để tránh main thread database access
     */
    private suspend fun checkSpamPhoneSync(spamPhone: String): SpamResult {
        return withContext(Dispatchers.IO) {
            try {
                // Hash số điện thoại với hash key từ server
                val hashedPhone = hashPhoneNumber(spamPhone)
                
                // TẦNG 1: Lấy status từ baseConfig
                val blockStatus = context.baseConfig.blockStatusVlo ?: "OFF"
                Log.d("SpamHelper", "Block status: $blockStatus")
                
                // TẦNG 2: Kiểm tra các điều kiện chặn
                val tier2Result = checkTier2Conditions(spamPhone, hashedPhone)
                if (tier2Result.isBlocked) {
                    Log.d("SpamHelper", "Blocked at Tier 2: ${tier2Result.reason}")
                    return@withContext SpamResult(
                        isBlocked = true,
                        reason = tier2Result.reason,
                        blockContact = null
                    )
                }
                
                // TẦNG 3: Kiểm tra theo status và score
                val tier3Result = checkTier3Conditions(blockStatus, hashedPhone, spamPhone)
                if (tier3Result.isBlocked) {
                    Log.d("SpamHelper", "Blocked at Tier 3: ${tier3Result.reason}")
                    return@withContext SpamResult(
                        isBlocked = true,
                        reason = tier3Result.reason,
                        blockContact = tier3Result.blockContact
                    )
                } else if (tier3Result.blockContact != null) {
                    // Có thông tin blockContact nhưng không bị chặn
                    Log.d("SpamHelper", "Not blocked but has block info: ${tier3Result.reason}")
                    return@withContext SpamResult(
                        isBlocked = false,
                        reason = tier3Result.reason,
                        blockContact = tier3Result.blockContact
                    )
                }
                
                // TẦNG 4: Call API để lấy thông tin (chưa implement)
                // TODO: Implement API call để lấy thông tin cuộc gọi đến
                
                SpamResult(
                    isBlocked = false,
                    reason = "Pass all tiers",
                    blockContact = null
                )
            } catch (e: Exception) {
                Log.e("SpamHelper", "Error checking spam", e)
                SpamResult(
                    isBlocked = false,
                    reason = "Error: ${e.message}",
                    blockContact = null
                )
            }
        }
    }
    
    /**
     * TẦNG 2: Kiểm tra các điều kiện chặn
     */
    private suspend fun checkTier2Conditions(originalPhone: String, hashedPhone: String): TierResult {
        // 2.1: Kiểm tra block unknown numbers
        if (context.baseConfig.isBlockUnknownNumbersVlo) {
            val isInContacts = context.isPhoneInContacts(originalPhone)
            if (!isInContacts) {
                return TierResult(true, "Số không có trong danh bạ", null)
            }
        }
        
        // 2.2: Kiểm tra block foreign numbers
        if (context.baseConfig.isBlockForeignNumbersVlo) {
            val userCountry = context.baseConfig.userCountryVlo
            val phoneCountry = context.getRegionAuto(originalPhone)
            
            if (userCountry != null && phoneCountry != null && userCountry != phoneCountry) {
                return TierResult(true, "Số từ quốc gia khác: $phoneCountry", null)
            }
        }
        
        // 2.3: Kiểm tra trong contactVloBlockDB
        val isBlockedInVlo = context.contactVloBlockDB.isPhoneBlocked(hashedPhone)
        if (isBlockedInVlo) {
            return TierResult(true, "Số trong danh sách chặn VLO", null)
        }
        
        // 2.4: Kiểm tra quốc gia có bị chặn không
        val phoneCountry = context.getRegionAuto(originalPhone)
        if (phoneCountry != null) {
            val isCountryBlocked = context.blockByCountryDB.isPhoneCodeExists(phoneCountry)
            if (isCountryBlocked) {
                return TierResult(true, "Quốc gia bị chặn: $phoneCountry", null)
            }
        }
        
        // 2.5: Kiểm tra số có chứa ký tự bị cấm không
        val isSerialBlocked = context.blockBySerialDB.isBlockValueExists(originalPhone)
        if (isSerialBlocked) {
            return TierResult(true, "Số chứa ký tự bị cấm", null)
        }
        
        return TierResult(false, "Pass Tier 2", null)
    }
    
    /**
     * TẦNG 3: Kiểm tra theo status và score
     */
    private suspend fun checkTier3Conditions(blockStatus: String, hashedPhone: String, originalPhone: String): TierResult {
        when (blockStatus) {
            "OFF" -> {
                // Chỉ trả về status, không chặn
                val blockContactEntity = context.blockContactDB.getByPhone(hashedPhone)
                if (blockContactEntity != null) {
                    val blockContact = BlockContact(
                        phone = originalPhone, // Sử dụng số chưa hash
                        name = blockContactEntity.name,
                        spamType = blockContactEntity.spamType,
                        countryCode = blockContactEntity.countryCode,
                        score = blockContactEntity.score
                    )
                    return TierResult(false, "OFF mode - số có trong DB nhưng không chặn", blockContact)
                }
            }
            
            "BASIC" -> {
                val blockContactEntity = context.blockContactDB.getByPhone(hashedPhone)
                if (blockContactEntity != null) {
                    val blockContact = BlockContact(
                        phone = originalPhone, // Sử dụng số chưa hash
                        name = blockContactEntity.name,
                        spamType = blockContactEntity.spamType,
                        countryCode = blockContactEntity.countryCode,
                        score = blockContactEntity.score
                    )
                    if (blockContactEntity.score > 0.8) {
                        return TierResult(true, "BASIC mode - score > 0.8: ${blockContactEntity.score}", blockContact)
                    } else {
                        return TierResult(false, "BASIC mode - score <= 0.8: ${blockContactEntity.score}", blockContact)
                    }
                }
            }
            
            "MAXIMUM" -> {
                val blockContactEntity = context.blockContactDB.getByPhone(hashedPhone)
                if (blockContactEntity != null) {
                    val blockContact = BlockContact(
                        phone = originalPhone, // Sử dụng số chưa hash
                        name = blockContactEntity.name,
                        spamType = blockContactEntity.spamType,
                        countryCode = blockContactEntity.countryCode,
                        score = blockContactEntity.score
                    )
                    if (blockContactEntity.score > 0.6) {
                        return TierResult(true, "MAXIMUM mode - score > 0.6: ${blockContactEntity.score}", blockContact)
                    } else {
                        return TierResult(false, "MAXIMUM mode - score <= 0.6: ${blockContactEntity.score}", blockContact)
                    }
                }
            }
        }
        
        return TierResult(false, "Pass Tier 3", null)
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
    
    /**
     * Data class để trả về kết quả từ các tầng
     */
    private data class TierResult(
        val isBlocked: Boolean,
        val reason: String,
        val blockContact: BlockContact?
    )
    
    /**
     * Data class để trả về kết quả cuối cùng
     */
    data class SpamResult(
        val isBlocked: Boolean,
        val reason: String,
        val blockContact: BlockContact?
    )
}