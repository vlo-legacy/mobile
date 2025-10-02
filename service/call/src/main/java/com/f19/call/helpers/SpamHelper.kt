package com.f19.call.helpers

import android.content.Context
import android.util.Log
import com.f19.call.extensions.apiPhoneCacheDB
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.blockContactBasicDB
import com.f19.call.extensions.blockContactMaxDB
import com.f19.call.extensions.blockContactOffDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.call.extensions.getRegionAuto
import com.f19.call.extensions.isPhoneInContacts
import com.f19.call.extensions.userDb
import com.f19.call.model.SpamResult
import com.f19.common.utils.HashUtils
import com.f19.common.utils.formatPhoneToE164
import com.f19.domain.usecase.search.impl.SearchPhoneUseCase
import com.f19.local.model.ApiPhoneCacheEntity
import com.f19.local.model.BlockContactEntity
import com.f19.local.security.KeyStoreCrypto
import com.f19.model.BlockContact
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.SearchPhoneNumberRequest
import com.f19.model.response.SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class SpamHelper(
    val context: Context,
    private val searchPhoneUseCase: SearchPhoneUseCase? = null,
) {

    /**
     * Sync check spam - nhanh hơn cho call screening
     * Sử dụng runBlocking để đảm bảo database query chạy trên background thread
     */
    fun checkSpamSync(spamPhone: String, spamNotStandardized: String): SpamResult {
        return runBlocking {
            checkSpamPhoneSync(spamPhone, spamNotStandardized)
        }
    }

    /**
     * Core logic: Kiểm tra spam theo 4 tầng
     * Chạy trên background thread để tránh main thread database access
     */
    private suspend fun checkSpamPhoneSync(spamPhone: String, spamNotStandardized: String): SpamResult {
        return withContext(Dispatchers.IO) {
            try {

                // Hash số điện thoại với hash key từ server
                val hashedPhone = hashPhoneNumber(spamPhone)
                Log.d("SpamHelper", "Block status: $spamPhone")

                // TẦNG 1: Lấy status từ baseConfig
                val blockStatus = context.baseConfig.blockStatusVlo ?: "OFF"
                Log.d("SpamHelper", "Block status: $blockStatus")

                // TẦNG 2: Kiểm tra các điều kiện chặn
                try {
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
                }catch (e: Exception){
                    Log.d("SpamHelper", "${e.toString()}")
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

                val cachedResult = checkCacheDatabase(spamPhone)
                if (cachedResult != null) {
                    Log.d("SpamHelper", "Found in cache: ${cachedResult}")
                    return@withContext SpamResult(
                        isBlocked = cachedResult.isBlocked,
                        isSpam = cachedResult.isSpam,
                        reason = cachedResult.reason,
                        blockContact = cachedResult.blockContact
                    )
                }else{
                    val userSetting = try {
                        context.userDb.getUserSetting().firstOrNull()
                    } catch (e: Exception) {
                        null
                    }
                    if(!userSetting?.sessionToken.isNullOrEmpty()){
                        // TẦNG 4: Call API để lấy thông tin
                        val tier4Result = checkTier4ApiCall(blockStatus, spamPhone)
                        if (tier4Result.blockContact != null) {
                            Log.d("SpamHelper", "API response: ${tier4Result.reason}")
                            return@withContext SpamResult(
                                isBlocked = tier4Result.isBlocked,
                                isSpam = tier4Result.isSpam,
                                reason = tier4Result.reason,
                                blockContact = tier4Result.blockContact
                            )
                        }
                    }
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
                return TierResult(true, false, "Số không có trong danh bạ", null)
            }
        }

        // 2.2: Kiểm tra block foreign numbers
        if (context.baseConfig.isBlockForeignNumbersVlo) {
            val userCountry = context.baseConfig.userCountryVlo
            val phoneCountry = context.getRegionAuto(originalPhone)

            if (userCountry != null && phoneCountry != null && userCountry != phoneCountry) {
                Log.d("SpamHelper", "Số từ quốc gia khác")
                return TierResult(true, false, "Số từ quốc gia khác: $phoneCountry", null)
            }
        }

        // 2.3: Kiểm tra trong contactVloBlockDB
        val isBlockedInVlo = context.contactVloBlockDB.isPhoneBlocked( context.formatPhoneToE164(originalPhone))
        if (isBlockedInVlo) {
            Log.d("SpamHelper", "Số trong danh sách chặn VLO")
            return TierResult(true, false, "Số trong danh sách chặn", null)
        }

        // 2.4: Kiểm tra quốc gia có bị chặn không
        val phoneCountry = context.getRegionAuto(originalPhone)
        if (phoneCountry != null) {
            val isCountryBlocked = context.blockByCountryDB.isPhoneCodeExists(phoneCountry)
            if (isCountryBlocked) {
                Log.d("SpamHelper", "Quốc gia bị chặn")
                return TierResult(true, false, "Quốc gia bị chặn: $phoneCountry", null)
            }
        }

        // 2.5: Kiểm tra số có chứa ký tự bị cấm không
        val isSerialBlocked = context.blockBySerialDB.isPhoneNumberBlocked(spamNotStandardized) > 0
        if (isSerialBlocked) {
            Log.d("SpamHelper", "Số chứa ký tự bị cấm")
            return TierResult(true, false, "Số chứa ký tự bị cấm", null)
        }

        return TierResult(false, false, "Pass Tier 2", null)
    }

    /**
     * TẦNG 3: Kiểm tra theo status và score
     */
    private suspend fun checkTier3Conditions(blockStatus: String, hashedPhone: String, originalPhone: String): TierResult {

        val offEntity = context.blockContactOffDB.getByPhone(hashedPhone)
        val basicEntity = context.blockContactBasicDB.getByPhone(hashedPhone)
        val maximumEntity = context.blockContactMaxDB.getByPhone(hashedPhone)

        // Helper function để tạo BlockContact từ entity
        fun createBlockContact(entity: BlockContactEntity): BlockContact {
            return BlockContact(
                phone = originalPhone,
                name = entity.name,
                spamType = getCallTypeString(entity.spamType),
                countryCode = entity.countryCode,
                score = entity.score,
                type = getPhoneTypeString(entity.type),
                userId = null,
                avatar = ""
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
                    return TierResult(true, true, "Số điện thoại đáng ngờ", blockContact)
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
                    return TierResult(true, true, "Số điện thoại đáng ngờ", blockContact)
                } else if (maximumEntity != null) {
                    val blockContact = createBlockContact(maximumEntity)
                    return TierResult(true, true, "Số điện thoại đáng ngờ", blockContact)
                }
            }
        }

        return TierResult(false, false, "Pass Tier 3", null)
    }

    /**
     * TẦNG 4: Call API để lấy thông tin spam với timeout 2 giây
     */
    private suspend fun checkTier4ApiCall(blockStatus: String, originalPhone: String): TierResult {
        // Kiểm tra nếu không có SearchPhoneUseCase thì skip
        if (searchPhoneUseCase == null) {
            Log.d("SpamHelper", "SearchPhoneUseCase not available, skipping API call")
            return TierResult(false, false, "No API service available", null)
        }

        return try {
            Log.d("SpamHelper", "Calling API for phone: $originalPhone")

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
                        searchPhoneUseCase(request)
                    } catch (e: CancellationException) {
                        Log.w("SpamHelper", "API request was cancelled: ${e.message}")
                        throw e // Re-throw cancellation to be handled by withTimeoutOrNull
                    } catch (e: Exception) {
                        Log.w("SpamHelper", "API request exception: ${e.message}", e)
                        null
                    }
                }
            }

            // Kiểm tra timeout
            if (apiResult == null) {
                Log.w("SpamHelper", "API call timeout after 2 seconds")
                return TierResult(false, false, "API timeout", null)
            }

            // Xử lý kết quả API
            var result: TierResult? = null
            
            apiResult.onSuccess { response ->
                val phoneInfo = response.content.firstOrNull()
                if (phoneInfo != null) {
                    Log.d("SpamHelper", "Found phone info from API: ${phoneInfo.name}")
                    
                    // Lưu data từ API vào cache database
                    saveApiDataToCache(phoneInfo, originalPhone)
                    
                    val isSpamType: Boolean
                    val needToBlocked: Boolean
                    // Map PhoneNumberInfoDomainEntity sang BlockContact
                    val blockContact = mapPhoneInfoToBlockContact(phoneInfo, originalPhone)
                    when (blockStatus) {
                        "OFF" -> {
                            isSpamType = phoneInfo.classification in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                            needToBlocked = false
                        }

                        "BASIC" -> {
                            isSpamType = phoneInfo.classification in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                            needToBlocked = phoneInfo.classification in setOf(SCAM, ADVERTISING)
                        }

                        "MAXIMUM" -> {
                            isSpamType = phoneInfo.classification in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                            needToBlocked = phoneInfo.classification in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                        }
                        else -> {
                            isSpamType = false
                            needToBlocked = false
                        }
                    }

                    result = TierResult(
                        isBlocked = needToBlocked,
                        isSpam = isSpamType,
                        reason =if(needToBlocked) {"Số điện thoại đáng ngờ"} else {"pass"},
                        blockContact = blockContact
                    )
                } else {
                    Log.d("SpamHelper", "No phone info found in API response")
                    result = TierResult(isBlocked = false, isSpam = false, reason = "Not found in API", blockContact = null)
                }
            }.onError { error ->
                Log.w("SpamHelper", "API call failed: ${error.error?.errorMsg}")
                result = TierResult(isBlocked = false, isSpam = false, reason = "API error", blockContact = null)
            }

            return result ?: TierResult(isBlocked = false, isSpam = false, reason = "API call completed with no result", blockContact = null)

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
     * Map PhoneNumberInfoDomainEntity từ API response sang BlockContact
     */
    private fun mapPhoneInfoToBlockContact(phoneInfo: PhoneNumberInfoDomainEntity, originalPhone: String): BlockContact {
        return BlockContact(
            phone = originalPhone,
            name = phoneInfo.name,
            spamType = getCallTypeString(phoneInfo.classification),
            countryCode = "",
            score = phoneInfo.spam_score,
            type = getPhoneTypeString(phoneInfo.phone_type),
            userId = phoneInfo.user_id,
            avatar = phoneInfo.avatar
        )
    }

    /**
     * TẦNG 0: Kiểm tra cache database trước khi call API
     */
    private suspend fun checkCacheDatabase(phone: String): TierResult? {
        return try {
            val cachedData = context.apiPhoneCacheDB.getByPhone(context.formatPhoneToE164(phone))
            if (cachedData != null) {
                Log.d("SpamHelper", "Found cached data for phone: $phone")
                
                // Kiểm tra nếu dữ liệu đã sang ngày mới thì trả về null
                val currentTime = System.currentTimeMillis()
                val cachedTime = cachedData.created_at
                val currentDay = currentTime / (24 * 60 * 60 * 1000) // Chuyển sang ngày
                val cachedDay = cachedTime / (24 * 60 * 60 * 1000) // Chuyển sang ngày
                
                if (currentDay > cachedDay) {
                    Log.d("SpamHelper", "Cached data is from previous day, returning null for phone: $phone")
                    return null
                }
                
                val blockStatus = context.baseConfig.blockStatusVlo ?: "OFF"
                val isSpamType: Boolean
                val needToBlocked: Boolean
                
                // Map cached data sang BlockContact
                val blockContact = mapCachedDataToBlockContact(cachedData, phone)
                
                when (blockStatus) {
                    "OFF" -> {
                        isSpamType = getCallTypeStringV2(cachedData.classification) in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                        needToBlocked = false
                    }

                    "BASIC" -> {
                        isSpamType = getCallTypeStringV2(cachedData.classification) in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                        needToBlocked = getCallTypeStringV2(cachedData.classification) in setOf(SCAM, ADVERTISING)
                    }

                    "MAXIMUM" -> {
                        isSpamType = getCallTypeStringV2(cachedData.classification) in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                        needToBlocked = getCallTypeStringV2(cachedData.classification) in setOf(WARNING, SPAM, SCAM, ADVERTISING)
                    }
                    else -> {
                        isSpamType = false
                        needToBlocked = false
                    }
                }

                TierResult(
                    isBlocked = needToBlocked,
                    isSpam = isSpamType,
                    reason = if(needToBlocked) {"Số điện thoại đáng ngờ"} else {"pass"},
                    blockContact = blockContact
                )
            } else {
                Log.d("SpamHelper", "No cached data found for phone: $phone")
                null
            }
        } catch (e: Exception) {
            Log.w("SpamHelper", "Error checking cache database: ${e.message}", e)
            null
        }
    }

    /**
     * Map cached data sang BlockContact
     */
    private fun mapCachedDataToBlockContact(cachedData: ApiPhoneCacheEntity, originalPhone: String): BlockContact {
        return BlockContact(
            phone = originalPhone,
            name = cachedData.name,
            spamType = cachedData.classification,
            countryCode = "",
            score = cachedData.spam_score,
            userId = cachedData.user_id,
            type = getPhoneTypeString(cachedData.phone_type),
            avatar = cachedData.avatar
        )
    }

    /**
     * Lưu data từ API response vào cache database
     */
    private suspend fun saveApiDataToCache(
        phoneInfo: PhoneNumberInfoDomainEntity,
        originalPhone: String
    ) {
        try {
            val cacheEntity = ApiPhoneCacheEntity(
                number =  context.formatPhoneToE164(originalPhone),
                classification = phoneInfo.classification,
                name = phoneInfo.name,
                phone_id = phoneInfo.phone_id,
                phone_type = phoneInfo.phone_type,
                type = phoneInfo.type,
                user_id = phoneInfo.user_id,
                spam_score = phoneInfo.spam_score,
                created_at = System.currentTimeMillis(),
                updated_at = System.currentTimeMillis(),
                avatar = phoneInfo.avatar
            )
            
            context.apiPhoneCacheDB.insert(cacheEntity)
            Log.d("SpamHelper", "Saved API data to cache for phone: $originalPhone")
        } catch (e: Exception) {
            Log.w("SpamHelper", "Failed to save API data to cache: ${e.message}", e)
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

    /**
     * Data class để trả về kết quả từ các tầng
     */
    private data class TierResult(
        val isBlocked: Boolean,
        val isSpam: Boolean,
        val reason: String,
        val blockContact: BlockContact?,
    )
}