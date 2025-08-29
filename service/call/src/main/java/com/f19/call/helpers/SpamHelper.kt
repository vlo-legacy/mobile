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
import com.f19.domain.usecase.search.SearchPhoneUseCase
import com.f19.model.request.SearchPhoneNumberRequest
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.CancellationException

class SpamHelper(
    val context: Context,
    private val searchPhoneUseCase: SearchPhoneUseCase? = null
) {
    
    /**
     * Async check spam với callback (existing API)
     */
    fun checkSpam(
        spamPhone: String,
        spamNotStandardized: String,
        callback: (SpamResult) -> Unit
    ) {
        ensureBackgroundThread {
            val result = runBlocking {
                checkSpamPhoneSync(spamPhone,spamNotStandardized)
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
    fun checkSpamSync(spamPhone: String,spamNotStandardized: String,): SpamResult {
        return runBlocking {
            checkSpamPhoneSync(spamPhone,spamNotStandardized)
        }
    }
    
    /**
     * Core logic: Kiểm tra spam theo 4 tầng
     * Chạy trên background thread để tránh main thread database access
     */
    private suspend fun checkSpamPhoneSync(spamPhone: String,spamNotStandardized: String,): SpamResult {
        return withContext(Dispatchers.IO) {
            try {
                // Hash số điện thoại với hash key từ server
                val hashedPhone = hashPhoneNumber(spamPhone)

                // TẦNG 1: Lấy status từ baseConfig
                val blockStatus = context.baseConfig.blockStatusVlo ?: "OFF"
                Log.d("SpamHelper", "Block status: $blockStatus")

                // TẦNG 2: Kiểm tra các điều kiện chặn
                val tier2Result = checkTier2Conditions(spamPhone, spamNotStandardized)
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
                
                // TẦNG 4: Call API để lấy thông tin
                val tier4Result = checkTier4ApiCall(blockStatus,spamPhone)
                if (tier4Result.blockContact != null) {
                    Log.d("SpamHelper", "API response: ${tier4Result.reason}")
                    return@withContext SpamResult(
                        isBlocked = tier4Result.isBlocked,
                        isSpam = tier4Result.isSpam,
                        reason = tier4Result.reason,
                        blockContact = tier4Result.blockContact
                    )
                }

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
    private suspend fun checkTier2Conditions(originalPhone: String, spamNotStandardized: String): TierResult {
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
        val isSerialBlocked = context.blockBySerialDB.isPhoneContainsBlockValue(spamNotStandardized)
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
     * TẦNG 4: Call API để lấy thông tin spam với timeout 2 giây
     */
    private suspend fun checkTier4ApiCall(blockStatus: String,originalPhone: String): TierResult {
        // Kiểm tra nếu không có SearchPhoneUseCase thì skip
        if (searchPhoneUseCase == null) {
            Log.d("SpamHelper", "SearchPhoneUseCase not available, skipping API call")
            return TierResult(false, false, "No API service available", null)
        }
        
        return try {
            Log.d("SpamHelper", "Calling API for phone: $originalPhone")
            
            // Call API với timeout 3 giây để tránh conflict với OkHttp timeout
            val apiResult = supervisorScope {
                withTimeoutOrNull(2000L) {
                    try {
                        val request = SearchPhoneNumberRequest(
                            phoneNumber = originalPhone,
                            searchType = "auto",
                            page = 0,
                            pageSize = 1
                        )
                        Log.d("SpamHelper", "Making API request: $request")
                        searchPhoneUseCase.execute(request)
                    } catch (e: CancellationException) {
                        Log.w("SpamHelper", "API request was cancelled: ${e.message}")
                        throw e // Re-throw cancellation to be handled by withTimeoutOrNull
                    } catch (e: Exception) {
                        Log.w("SpamHelper", "API request exception: ${e.message}", e)
                        Result.failure(e)
                    }
                }
            }
            
            // Kiểm tra timeout
            if (apiResult == null) {
                Log.w("SpamHelper", "API call timeout after 3 seconds")
                return TierResult(false, false, "API timeout", null)
            }
            
            // Xử lý kết quả API
            apiResult.fold(
                onSuccess = { response ->
                    val phoneInfo = response.data?.content?.firstOrNull()
                    if (phoneInfo != null) {
                        Log.d("SpamHelper", "Found phone info from API: ${phoneInfo.name}")
                        var isSpamType=false
                        var needToBlocked=false
                        // Map PhoneNumberInfo sang BlockContact
                        val blockContact = mapPhoneInfoToBlockContact(phoneInfo, originalPhone)
                        when(blockStatus){
                            "OFF" -> {
                                isSpamType=if (phoneInfo.classification.toString() in setOf("2", "3", "4","5")) {
                                    true
                                } else {
                                    false
                                }
                                needToBlocked=false
                            }
                            "BASIC"->{
                                isSpamType=if (phoneInfo.classification.toString() in setOf("2", "3", "4","5")) {
                                    true
                                } else {
                                    false
                                }
                                needToBlocked=if (phoneInfo.classification.toString() in setOf("4","5")) {
                                    true
                                } else {
                                    false
                                }
                            }
                            "MAXIMUM"->{
                                isSpamType=if (phoneInfo.classification.toString() in setOf("2", "3", "4","5")) {
                                    true
                                } else {
                                    false
                                }
                                needToBlocked=if (phoneInfo.classification.toString() in setOf("2", "3", "4","5")) {
                                    true
                                } else {
                                    false
                                }
                            }
                        }
                        
                        // Không block qua API call, chỉ trả về thông tin
                        TierResult(
                            isBlocked = needToBlocked,
                            isSpam = isSpamType,
                            reason = "Found in API: ${phoneInfo.name ?: "Unknown"}",
                            blockContact = blockContact
                        )
                    } else {
                        Log.d("SpamHelper", "No phone info found in API response")
                        TierResult(false, false, "Not found in API", null)
                    }
                },
                onFailure = { error ->
                    when (error) {
                        is java.io.IOException -> {
                            Log.w("SpamHelper", "Network error: ${error.message}")
                            TierResult(false, false, "Network error", null)
                        }
                        is TimeoutCancellationException -> {
                            Log.w("SpamHelper", "Request timeout: ${error.message}")
                            TierResult(false, false, "Request timeout", null)
                        }
                        else -> {
                            Log.w("SpamHelper", "API call failed: ${error.message}")
                            TierResult(false, false, "API error: ${error.message}", null)
                        }
                    }
                }
            )
            
        } catch (e: Exception) {
            when (e) {
                is TimeoutCancellationException -> {
                    Log.w("SpamHelper", "Coroutine timeout in API call: ${e.message}")
                    TierResult(false, false, "API timeout", null)
                }
                is java.io.IOException -> {
                    Log.w("SpamHelper", "IO exception in API call: ${e.message}")
                    TierResult(false, false, "Network error", null)
                }
                else -> {
                    Log.e("SpamHelper", "Unexpected error in API call", e)
                    TierResult(false, false, "API call exception: ${e.message}", null)
                }
            }
        }
    }
    
    /**
     * Map PhoneNumberInfo từ API response sang BlockContact
     */
    private fun mapPhoneInfoToBlockContact(phoneInfo: com.f19.model.response.PhoneNumberInfo, originalPhone: String): BlockContact {
        return BlockContact(
            phone = originalPhone,
            name = phoneInfo.name,
            spamType = if (phoneInfo.classification.toString() in setOf("2", "3", "4")) {
                "SPAM"
            } else {
                "NORMAL"
            },
            countryCode = "",
            score = phoneInfo.spam_score?:0.0
        )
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