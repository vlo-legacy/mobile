package com.f19.call.helpers

import android.content.Context
import android.util.Log
import com.f19.call.extensions.toStandardPhoneNumber
import com.f19.call.extensions.profileDB
import com.f19.call.extensions.toStandardPhoneNumberWithPlus
import com.f19.common.utils.PhoneUtil.formatPhoneToE164
import com.f19.domain.usecase.call.impl.GetGivenNameUseCase
import com.f19.domain.usecase.call.impl.GetNotSpamFeedbackUseCase
import com.f19.domain.usecase.call.impl.ViewProfileUseCase
import com.f19.domain.usecase.contact.impl.GetMyPhoneReportUseCase
import com.f19.local.model.ApiPhoneCacheEntity
import com.f19.local.model.ProfileEntity
import com.f19.local.model.toProfileEntity
import com.f19.local.model.toDomainEntity
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import com.f19.local.model.toProfileEntity
import com.f19.local.repository.ProfileLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.ViewProfileDomainEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Calendar

class ViewProfileManager (
    private val context: Context,
    private val viewProfileUseCase: ViewProfileUseCase,
    private val getMyPhoneReportUseCase: GetMyPhoneReportUseCase,
    private val profileLocalRepository: ProfileLocalRepository,
    private val apiPhoneCacheLocalRepository: ApiPhoneCacheLocalRepository,
    private val getNotSpamFeedbackUseCase: GetNotSpamFeedbackUseCase,
){
    
    interface ViewProfileCallback {
        fun onSuccess(response: ViewProfileDomainEntity)
        fun onError(error: String)
    }
    
    fun getProfile(
        phone: String,
        coroutineScope: CoroutineScope,
        callback: ViewProfileCallback
    ) {
        coroutineScope.launch {
            try {
                // Chuẩn hóa số điện thoại để tìm kiếm nhất quán
                val standardPhone = formatPhoneToE164(phone)
                
                // Kiểm tra xem có data trong cache không
                val cachedProfile = profileLocalRepository.getProfileByPhoneNumber(standardPhone)
                
                if (cachedProfile != null) {
                    val now = System.currentTimeMillis()

                    val calNow = Calendar.getInstance().apply { timeInMillis = now }
                    val calUpdated = Calendar.getInstance().apply { timeInMillis = cachedProfile.updatedAt }

                    val isNewDay = calNow.get(Calendar.YEAR) != calUpdated.get(Calendar.YEAR) ||
                            calNow.get(Calendar.DAY_OF_YEAR) != calUpdated.get(Calendar.DAY_OF_YEAR)

                    if (!isNewDay) {
                        Log.d("ViewProfileManager", "Returning cached profile for phone: $standardPhone")
                        callback.onSuccess(cachedProfile.toDomainEntity())
                        return@launch
                    }
                } else {
                    Log.d("ViewProfileManager", "No cached profile found for phone: $standardPhone, fetching from API")
                }
                
                // Gọi API để lấy data mới
                viewProfileUseCase(phone.toStandardPhoneNumberWithPlus(), cachedProfile?.userId!=null)
                    .onSuccess { response ->
                        if(response.name.isNotEmpty()){
                            // Lưu vào cache với số đã chuẩn hóa
                            val cacheEntity = response.toProfileEntity(standardPhone)
                            profileLocalRepository.insertProfile(cacheEntity)
                            val cacheApiSearchEntity = ApiPhoneCacheEntity(
                                number = response.phoneNumber.toStandardPhoneNumber(),
                                classification = response.classification,
                                name = response.name?:"",
                                phone_id = response.id?:"",
                                phone_type = getPhoneTypeStringV2(response.type),
                                type = 0,
                                user_id = response.userId?:"",
                                spam_score = 0.0,
                                created_at = System.currentTimeMillis(),
                                updated_at = System.currentTimeMillis(),
                                avatar = response.avatarUrl?:"",
                            )
                            apiPhoneCacheLocalRepository.insertPhoneCache(cacheApiSearchEntity)
                            Log.d("ViewProfileManager", "Profile cached for phone: $standardPhone")

                            // Cũng gọi API để lấy given name và cập nhật cache
//                            getGivenName(phone, coroutineScope) { givenName ->
//                                if (givenName != null) {
//                                    Log.d("ViewProfileManager", "Given name also fetched and cached for phone: $standardPhone")
//                                }
//                            }

                            // Cập nhật userHaveReported status
                            updateUserHaveReportedStatus(phone, coroutineScope) { userHaveReported ->
                                Log.d("ViewProfileManager", "UserHaveReported status updated for phone: $standardPhone = $userHaveReported")
                            }
                        }
                        
                        callback.onSuccess(response)
                    }
                    .onError { ex ->
                        // Nếu có data cũ trong cache, trả về data cũ
                        if (cachedProfile != null) {
                            Log.w("ViewProfileManager", "API failed, returning cached profile for phone: $phone", ex)
                            callback.onSuccess(cachedProfile.toDomainEntity())
                        } else {
                            Log.e("ViewProfileManager", "Failed to fetch profile for phone: $phone", ex)
                            callback.onError(ex.message ?: "Failed to load profile")
                        }
                    }
            } catch (e: Exception) {
                Log.e("ViewProfileManager", "Exception in getProfile for phone: $phone", e)
                callback.onError(e.message ?: "Failed to load profile")
            }
        }
    }

    fun refreshProfile(
        phone: String,
        coroutineScope: CoroutineScope,
        callback: ViewProfileCallback
    ){
        coroutineScope.launch {
            val standardPhone = phone.toStandardPhoneNumber()
            val cachedProfile = profileLocalRepository.getProfileByPhoneNumber(standardPhone)
            viewProfileUseCase(phone.toStandardPhoneNumberWithPlus(), cachedProfile?.userId!=null)
                .onSuccess { response ->
                    if(response.name.isNotEmpty()){
                        // Lưu vào cache với số đã chuẩn hóa
                        val cacheEntity = response.toProfileEntity(standardPhone)
                        profileLocalRepository.insertProfile(cacheEntity)
                        val cacheApiSearchEntity = ApiPhoneCacheEntity(
                            number = response.phoneNumber.toStandardPhoneNumber(),
                            classification = response.classification,
                            name = response.name?:"",
                            phone_id = response.id?:"",
                            phone_type = getPhoneTypeStringV2(response.type),
                            type = 0,
                            user_id = response.userId?:"",
                            spam_score = 0.0,
                            created_at = System.currentTimeMillis(),
                            updated_at = System.currentTimeMillis(),
                            avatar = response.avatarUrl?:"",
                        )
                        apiPhoneCacheLocalRepository.insertPhoneCache(cacheApiSearchEntity)
                        Log.d("ViewProfileManager", "Profile cached for phone: $standardPhone")

                        // Cũng gọi API để lấy given name và cập nhật cache
//                            getGivenName(phone, coroutineScope) { givenName ->
//                                if (givenName != null) {
//                                    Log.d("ViewProfileManager", "Given name also fetched and cached for phone: $standardPhone")
//                                }
//                            }

                        // Cập nhật userHaveReported status
                        updateUserHaveReportedStatus(phone, coroutineScope) { userHaveReported ->
                            Log.d("ViewProfileManager", "UserHaveReported status updated for phone: $standardPhone = $userHaveReported")
            try {
                val standardPhone = formatPhoneToE164(phone)

                getGivenNameUseCase(phone)
                    .onSuccess { response ->
                        val givenName = response.data
                        if (givenName.isNotEmpty()) {
                            // Update cache with the given name
                            updateProfileName(phone, givenName)
                            Log.d("ViewProfileManager", "Given name fetched and cached for phone: $standardPhone")
                        }
                    }

                    callback.onSuccess(response)
                }
                .onError { ex ->
                    // Nếu có data cũ trong cache, trả về data cũ
                    if (cachedProfile != null) {
                        Log.w("ViewProfileManager", "API failed, returning cached profile for phone: $phone", ex)
                        callback.onSuccess(cachedProfile.toDomainEntity())
                    } else {
                        Log.e("ViewProfileManager", "Failed to fetch profile for phone: $phone", ex)
                        callback.onError(ex.message ?: "Failed to load profile")
                    }
                }
        }
    }

    /**
     * Get given name from API and update cache
     */
//    fun getGivenName(
//        phone: String,
//        coroutineScope: CoroutineScope,
//        callback: (String?) -> Unit
//    ) {
//        coroutineScope.launch {
//            try {
//                val standardPhone = phone.toStandardPhoneNumber()
//
//                getGivenNameUseCase(phone)
//                    .onSuccess { response ->
//                        val givenName = response.data
//                        if (givenName.isNotEmpty()) {
//                            // Update cache with the given name
//                            updateProfileName(phone, givenName)
//                            Log.d("ViewProfileManager", "Given name fetched and cached for phone: $standardPhone")
//                        }
//                        callback(givenName)
//                    }
//                    .onError { ex ->
//                        Log.e("ViewProfileManager", "Failed to fetch given name for phone: $phone", ex)
//                        callback(null)
//                    }
//            } catch (e: Exception) {
//                Log.e("ViewProfileManager", "Exception in getGivenName for phone: $phone", e)
//                callback(null)
//            }
//        }
//    }

    /**
     * Update profile name in cache when setGivenName is successful
     */
    suspend fun updateProfileName(phoneNumber: String, givenName: String) {
        try {
            val standardPhone = formatPhoneToE164(phoneNumber)
            val cachedProfile = profileLocalRepository.getProfileByPhoneNumber(standardPhone)
            
            if (cachedProfile != null) {
                // Update the name and timestamp
                val updatedProfile = cachedProfile.copy(
                    name = givenName,
                    updatedAt = System.currentTimeMillis()
                )
                profileLocalRepository.updateProfile(updatedProfile)
                Log.d("ViewProfileManager", "Updated profile name in cache for phone: $standardPhone")
            } else {
                Log.d("ViewProfileManager", "No cached profile found to update name for phone: $standardPhone")
            }
        } catch (e: Exception) {
            Log.e("ViewProfileManager", "Error updating profile name in cache for phone: $phoneNumber", e)
        }
    }
    
    /**
     * Check if getMyPhoneReportUseCase returns null for a phone number
     * First check cache, if not found then call API
     */
    fun checkMyPhoneReportStatus(
        phone: String,
        coroutineScope: CoroutineScope,
        callback: (Boolean?) -> Unit
    ) {
        coroutineScope.launch {
            try {
                // First check cache
                val cachedStatus = getUserHaveReportedFromCache(phone)
                if (cachedStatus != null) {
                    Log.d("ViewProfileManager", "Found userHaveReported in cache for phone: $phone = $cachedStatus")
                    callback(cachedStatus)
                    return@launch
                }
                
                // If not in cache, call API
                Log.d("ViewProfileManager", "userHaveReported not found in cache for phone: $phone, calling API")
                getNotSpamFeedbackUseCase.invoke(phone)
                    .onSuccess { response ->
                        // If data.content is not null, user has reported
                        val hasReported = response.content?.id?.isNotEmpty() ==true
                        Log.d("ViewProfileManager", "My phone report check for phone: $phone = $hasReported")
                        
                        // Update cache with the result
                        val standardPhone = formatPhoneToE164(phone)
                        profileLocalRepository.updateUserHaveReported(standardPhone, hasReported)
                        Log.d("ViewProfileManager", "Updated cache with userHaveReported for phone: $standardPhone = $hasReported")
                        
                        callback(hasReported)
                    }
                    .onError { ex ->
                        Log.e("ViewProfileManager", "Failed to check my phone report for phone: $phone", ex)
                        callback(false)
                    }
            } catch (e: Exception) {
                Log.e("ViewProfileManager", "Exception in checkMyPhoneReportStatus for phone: $phone", e)
                callback(false)
            }
        }
    }
    
    /**
     * Get userHaveReported status from cache by phone number
     */
    suspend fun getUserHaveReportedFromCache(phone: String): Boolean? {
        return try {
            val standardPhone = formatPhoneToE164(phone)
            val cachedProfile = profileLocalRepository.getProfileByPhoneNumber(standardPhone)
            val userHaveReported = cachedProfile?.userHaveReported
            Log.d("ViewProfileManager", "Retrieved userHaveReported from cache for phone: $standardPhone = $userHaveReported")
            userHaveReported
        } catch (e: Exception) {
            Log.e("ViewProfileManager", "Error getting userHaveReported from cache for phone: $phone", e)
            null
        }
    }

    fun createUserHaveReported(
        phone: String,
        coroutineScope: CoroutineScope,
        callback: (Boolean?) -> Unit = {}
    ){
        val standardPhone = formatPhoneToE164(phone)
        coroutineScope.launch {
            getMyPhoneReportUseCase.execute(phone)
                .onSuccess { response ->
                    // If data is not null, user has reported
                    val userHaveReported = response.data.content != null

                    // Update cache with userHaveReported status
                    profileLocalRepository.updateUserHaveReported(standardPhone, userHaveReported)
                    Log.d("ViewProfileManager", "Updated userHaveReported status for phone: $standardPhone = $userHaveReported")

                    callback(userHaveReported)
                }
                .onError { ex ->
                    Log.e("ViewProfileManager", "Failed to fetch my phone report for phone: $phone", ex)
                    // Set to null if API call fails
                    profileLocalRepository.updateUserHaveReported(standardPhone, null)
                    callback(null)
                }
        }
    }
    
    /**
     * Update userHaveReported status in cache based on getMyPhoneReportUseCase
     */
    fun updateUserHaveReportedStatus(
        phone: String,
        coroutineScope: CoroutineScope,
        callback: (Boolean?) -> Unit = {}
    ) {
        coroutineScope.launch {
            try {
                val standardPhone = formatPhoneToE164(phone)
                
                // Check if profile exists in cache
                val cachedProfile = profileLocalRepository.getProfileByPhoneNumber(standardPhone)
                if (cachedProfile == null) {
                    Log.d("ViewProfileManager", "No cached profile found for phone: $standardPhone, skipping userHaveReported update")
                    callback(null)
                    return@launch
                }
                
                // Call getMyPhoneReportUseCase to check if user has reported
                getNotSpamFeedbackUseCase.invoke(phone)
                    .onSuccess { response ->
                        // If data is not null, user has reported
                        val userHaveReported = response.content?.id?.isNotEmpty() ==true
                        
                        // Update cache with userHaveReported status
                        profileLocalRepository.updateUserHaveReported(standardPhone, userHaveReported)
                        Log.d("ViewProfileManager", "Updated userHaveReported status for phone: $standardPhone = $userHaveReported")
                        
                        callback(userHaveReported)
                    }
                    .onError { ex ->
                        Log.e("ViewProfileManager", "Failed to fetch my phone report for phone: $phone", ex)
                        // Set to null if API call fails
                        profileLocalRepository.updateUserHaveReported(standardPhone, null)
                        callback(null)
                    }
            } catch (e: Exception) {
                Log.e("ViewProfileManager", "Exception in updateUserHaveReportedStatus for phone: $phone", e)
                callback(null)
            }
        }
    }
}