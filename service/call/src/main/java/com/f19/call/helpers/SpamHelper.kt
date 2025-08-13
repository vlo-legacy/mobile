package com.f19.call.helpers

import android.content.Context
import com.f19.call.extensions.blockContactDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.extensions.getRegionAuto
import com.f19.local.security.KeyStoreCrypto
import com.f19.local.dao.BlockContactDatabase
import com.f19.local.model.BlockContactEntity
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
import com.f19.call.model.SpamResult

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
                        isSpam = false,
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
                        isSpam = tier3Result.isSpam,
                        reason = tier3Result.reason,
                        blockContact = tier3Result.blockContact
                    )
                } else if (tier3Result.blockContact != null) {
                    // Có thông tin blockContact nhưng không bị chặn
                    Log.d("SpamHelper", "Not blocked but has block info: ${tier3Result.reason}")
                    return@withContext SpamResult(
                        isBlocked = false,
                        isSpam = tier3Result.isSpam,
                        reason = tier3Result.reason,
                        blockContact = tier3Result.blockContact
                    )
                }
                
                // TẦNG 4: Call API để lấy thông tin (chưa implement)

                SpamResult(
                    isBlocked = false,
                    isSpam = false,
                    reason = "Pass all tiers",
                    blockContact = null
                )

            } catch (e: Exception) {
                Log.e("SpamHelper", "Error checking spam", e)
                SpamResult(
                    isBlocked = false,
                    isSpam = false,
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
                Log.d("SpamHelper", "Số không có trong danh bạ")
                return TierResult(true, false,"Số không có trong danh bạ", null)
            }
        }
        
        // 2.2: Kiểm tra block foreign numbers
        if (context.baseConfig.isBlockForeignNumbersVlo) {
            val userCountry = context.baseConfig.userCountryVlo
            val phoneCountry = context.getRegionAuto(originalPhone)
            
            if (userCountry != null && phoneCountry != null && userCountry != phoneCountry) {
                Log.d("SpamHelper", "Số từ quốc gia khác")
                return TierResult(true,false, "Số từ quốc gia khác: $phoneCountry", null)
            }
        }
        
        // 2.3: Kiểm tra trong contactVloBlockDB
        val isBlockedInVlo = context.contactVloBlockDB.isPhoneBlocked(originalPhone)
        if (isBlockedInVlo) {
            Log.d("SpamHelper", "Số trong danh sách chặn VLO")
            return TierResult(true, false,"Số trong danh sách chặn VLO", null)
        }
        
        // 2.4: Kiểm tra quốc gia có bị chặn không
        val phoneCountry = context.getRegionAuto(originalPhone)
        if (phoneCountry != null) {
            val isCountryBlocked = context.blockByCountryDB.isPhoneCodeExists(phoneCountry)
            if (isCountryBlocked) {
                Log.d("SpamHelper", "Quốc gia bị chặn")
                return TierResult(true, false,"Quốc gia bị chặn: $phoneCountry", null)
            }
        }
        
        // 2.5: Kiểm tra số có chứa ký tự bị cấm không
        val isSerialBlocked = context.blockBySerialDB.isBlockValueExists(originalPhone)
        if (isSerialBlocked) {
            Log.d("SpamHelper", "Số chứa ký tự bị cấm")
            return TierResult(true, false,"Số chứa ký tự bị cấm", null)
        }
        
        return TierResult(false, false,"Pass Tier 2", null)
    }
    
    /**
     * TẦNG 3: Kiểm tra theo status và score
     */
    private suspend fun checkTier3Conditions(blockStatus: String, hashedPhone: String, originalPhone: String): TierResult {
        // Kiểm tra cả 3 database
        val offDB = BlockContactDatabase.getInstance(context, "OFF")
        val basicDB = BlockContactDatabase.getInstance(context, "BASIC")
        val maximumDB = BlockContactDatabase.getInstance(context, "MAXIMUM")
        
        val offEntity = offDB.BlockContactDAO().getByPhone(hashedPhone)
        val basicEntity = basicDB.BlockContactDAO().getByPhone(hashedPhone)
        val maximumEntity = maximumDB.BlockContactDAO().getByPhone(hashedPhone)
        
        // Helper function để tạo BlockContact từ entity
        fun createBlockContact(entity: BlockContactEntity): BlockContact {
            return BlockContact(
                phone = originalPhone, // Sử dụng số chưa hash
                name = entity.name,
                spamType = entity.spamType,
                countryCode = entity.countryCode,
                score = entity.score
            )
        }
        
        when (blockStatus) {
            "OFF" -> {
                if (offEntity != null) {
                    val blockContact = createBlockContact(offEntity)
                    return TierResult(false, false, "OFF mode - số có trong DB nhưng không chặn", blockContact)
                } else if (basicEntity != null || maximumEntity != null) {
                    val blockContact = if (basicEntity != null) createBlockContact(basicEntity) else createBlockContact(maximumEntity!!)
                    return TierResult(false, true, "OFF mode - số có trong DB nhưng không chặn", blockContact)
                }
            }
            
            "BASIC" -> {
                if (offEntity != null) {
                    val blockContact = createBlockContact(offEntity)
                    return TierResult(false, false, "BASIC mode - số có trong DB OFF nhưng không chặn", blockContact)
                } else if (basicEntity != null) {
                    val blockContact = createBlockContact(basicEntity)
                    return TierResult(true, true, "BASIC mode - số có trong DB", blockContact)
                } else if (maximumEntity != null) {
                    val blockContact = createBlockContact(maximumEntity)
                    return TierResult(false, true, "BASIC mode - số có trong DB MAXIMUM nhưng không chặn", blockContact)
                }
            }
            
            "MAXIMUM" -> {
                if (offEntity != null) {
                    val blockContact = createBlockContact(offEntity)
                    return TierResult(false, false, "MAXIMUM mode - số có trong DB nhưng không chặn", blockContact)
                } else if (basicEntity != null) {
                    val blockContact = createBlockContact(basicEntity)
                    return TierResult(true, true, "MAXIMUM mode - số có trong DB", blockContact)
                } else if (maximumEntity != null) {
                    val blockContact = createBlockContact(maximumEntity)
                    return TierResult(true, true, "MAXIMUM mode - số có trong DB", blockContact)
                }
            }
        }
        
        return TierResult(false, false, "Pass Tier 3", null)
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
        val isSpam: Boolean,
        val reason: String,
        val blockContact: BlockContact?
    )
}